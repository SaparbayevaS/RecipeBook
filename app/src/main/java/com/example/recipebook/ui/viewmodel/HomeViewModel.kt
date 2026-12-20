
package com.example.recipebook.ui.viewmodel

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.domain.model.SushiRecipe
import com.example.recipebook.domain.repository.FirestoreRepository
import com.example.recipebook.domain.repository.SushiRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val repository: SushiRepository,
    private val appContext: Context,
    private val analytics: FirebaseAnalytics,
    private val firestoreRepository: FirestoreRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private var apiRecipes: List<SushiRecipe> = emptyList()
    private var cloudRecipes: List<SushiRecipe> = emptyList()

    private val pendingFavorites = mutableMapOf<String, Boolean>()

    private var firestoreJob: Job? = null

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        if (firebaseAuth.currentUser != null) {
            observeFirestoreRecipes()
        } else {
            firestoreJob?.cancel()
            firestoreJob = null

            cloudRecipes = emptyList()
            pendingFavorites.clear()

            publishRecipes()
        }
    }

    init {
        Log.d("HomeViewModel", "HomeViewModel initialized")

        loadRecipes()
        auth.addAuthStateListener(authListener)
    }

    // Observe user-created recipes from Firestore
    private fun observeFirestoreRecipes() {
        if (firestoreJob?.isActive == true) return

        firestoreJob = viewModelScope.launch {
            firestoreRepository.observeRecipes()
                .catch { exception ->
                    Log.e(
                        "HomeViewModel",
                        "Firestore observation failed",
                        exception
                    )

                    _uiState.update {
                        it.copy(
                            error = exception.message
                                ?: "Failed to load cloud recipes"
                        )
                    }
                }
                .collect { recipes ->

                    cloudRecipes = recipes.map { recipe ->
                        val documentId = recipe.firestoreId

                        if (documentId == null) {
                            recipe
                        } else {
                            val pendingValue = pendingFavorites[documentId]

                            if (pendingValue != null) {
                                if (recipe.isFavorite == pendingValue) {
                                    pendingFavorites.remove(documentId)
                                }

                                recipe.copy(isFavorite = pendingValue)
                            } else {
                                recipe
                            }
                        }
                    }

                    publishRecipes()
                }
        }
    }

    // Load default sushi recipes
    private fun loadRecipes(simulateError: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                if (simulateError) {
                    throw IOException("Test error")
                }

                apiRecipes = withContext(Dispatchers.IO) {
                    repository.getRecipes()
                }

                publishRecipes()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null
                    )
                }

            } catch (exception: Exception) {
                Log.e(
                    "HomeViewModel",
                    "Failed to load recipes",
                    exception
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Something went wrong. Please try again.",
                        isEmpty = false
                    )
                }
            }
        }
    }

    // Combine default and user-created recipes
    private fun publishRecipes() {
        val combinedRecipes = (apiRecipes + cloudRecipes)
            .distinctBy { recipe ->
                recipe.firestoreId ?: "local_${recipe.id}"
            }

        _uiState.update {
            it.copy(allRecipes = combinedRecipes)
        }

        updateRecipes()
    }

    // Search and category filtering
    private fun updateRecipes() {
        _uiState.update { currentState ->

            val filteredRecipes = currentState.allRecipes.filter { recipe ->

                val matchesSearch = recipe.name.contains(
                    currentState.searchQuery,
                    ignoreCase = true
                )

                val matchesCategory =
                    currentState.selectedCategory == "All" ||
                            recipe.category.equals(
                                currentState.selectedCategory,
                                ignoreCase = true
                            )

                matchesSearch && matchesCategory
            }

            currentState.copy(
                recipes = filteredRecipes,
                favoriteRecipes = currentState.allRecipes.filter {
                    it.isFavorite
                },
                isEmpty = filteredRecipes.isEmpty()
            )
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }

        updateRecipes()
    }

    fun onCategorySelected(category: String) {
        _uiState.update {
            it.copy(selectedCategory = category)
        }

        updateRecipes()
    }

    // Toggle favorite
    fun onFavouriteClick(recipeId: Int) {
        val recipe = _uiState.value.allRecipes
            .firstOrNull { it.id == recipeId }
            ?: return

        val updatedRecipe = recipe.copy(
            isFavorite = !recipe.isFavorite
        )

        analytics.logEvent(
            "favorite_toggled",
            Bundle().apply {
                putString("recipe_category", updatedRecipe.category)
                putString(
                    "action",
                    if (updatedRecipe.isFavorite) "added" else "removed"
                )
            }
        )

        if (recipe.firestoreId != null) {
            val documentId = recipe.firestoreId

            pendingFavorites[documentId] = updatedRecipe.isFavorite

            cloudRecipes = cloudRecipes.map {
                if (it.firestoreId == documentId) {
                    updatedRecipe
                } else {
                    it
                }
            }

            publishRecipes()

            viewModelScope.launch {
                try {
                    firestoreRepository.updateRecipe(updatedRecipe)

                    Log.d(
                        "FAVORITE_TEST",
                        "Saved ${updatedRecipe.name}: ${updatedRecipe.isFavorite}"
                    )

                } catch (exception: Exception) {
                    Log.e(
                        "HomeViewModel",
                        "Failed to update cloud favorite",
                        exception
                    )

                    pendingFavorites.remove(documentId)

                    cloudRecipes = cloudRecipes.map {
                        if (it.firestoreId == documentId) {
                            recipe
                        } else {
                            it
                        }
                    }

                    publishRecipes()
                }
            }

        } else {
            apiRecipes = apiRecipes.map {
                if (it.id == recipeId) updatedRecipe else it
            }

            publishRecipes()

            viewModelScope.launch(Dispatchers.IO) {
                repository.saveRecipes(apiRecipes)
            }
        }
    }

    // Add a new recipe to Firestore
    fun addRecipe(
        name: String,
        category: String,
        cookingTime: String,
        description: String,
        ingredients: List<String>,
        instructions: List<String>,
        photoPath: String? = null
    ) {
        if (_uiState.value.isSavingRecipe) return

        val allowedCategories = setOf(
            "Cold Rolls",
            "Baked Rolls",
            "Fried Rolls"
        )

        val parsedCookingTime = cookingTime.toIntOrNull()

        if (
            name.isBlank() ||
            parsedCookingTime == null ||
            parsedCookingTime !in 1..1440 ||
            category !in allowedCategories ||
            ingredients.isEmpty() ||
            ingredients.any { it.isBlank() } ||
            instructions.isEmpty() ||
            instructions.any { it.isBlank() }
        ) {
            _uiState.update {
                it.copy(
                    recipeSaveError = "Please check your recipe details."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isSavingRecipe = true,
                recipeSaveError = null
            )
        }

        viewModelScope.launch {
            var permanentPhotoPath: String? = null

            try {
                permanentPhotoPath = withContext(Dispatchers.IO) {
                    photoPath?.let { sourcePath ->

                        val sourceFile = File(sourcePath)

                        if (!sourceFile.exists() || !sourceFile.isFile) {
                            throw IOException("Selected photo was not found.")
                        }

                        val photoDirectory = File(
                            appContext.filesDir,
                            "recipe_photos"
                        )

                        if (
                            !photoDirectory.exists() &&
                            !photoDirectory.mkdirs()
                        ) {
                            throw IOException("Could not create photo directory.")
                        }

                        val destinationFile = File(
                            photoDirectory,
                            "recipe_${System.currentTimeMillis()}.jpg"
                        )

                        sourceFile.copyTo(
                            target = destinationFile,
                            overwrite = false
                        )

                        destinationFile.absolutePath
                    }
                }

                val newRecipe = SushiRecipe(
                    id = 0,
                    name = name.trim(),
                    category = category,
                    cookingTime = "$parsedCookingTime min",
                    description = description.trim(),
                    ingredients = ingredients.map { it.trim() },
                    instructions = instructions.map { it.trim() },
                    localImagePath = permanentPhotoPath
                )

                val documentId = firestoreRepository.addRecipe(newRecipe)

                val savedRecipe = newRecipe.copy(
                    id = documentId.hashCode(),
                    firestoreId = documentId
                )

                cloudRecipes = cloudRecipes + savedRecipe
                publishRecipes()

                _uiState.update {
                    it.copy(
                        isSavingRecipe = false,
                        recipeSaveError = null
                    )
                }

                analytics.logEvent(
                    "recipe_added",
                    Bundle().apply {
                        putString("recipe_category", category)
                        putBoolean("has_photo", photoPath != null)
                    }
                )

            } catch (exception: Exception) {
                Log.e(
                    "HomeViewModel",
                    "Failed to save recipe",
                    exception
                )

                permanentPhotoPath?.let { path ->
                    withContext(Dispatchers.IO) {
                        File(path).delete()
                    }
                }

                _uiState.update {
                    it.copy(
                        isSavingRecipe = false,
                        recipeSaveError =
                            "Could not save recipe: ${exception.message}"
                    )
                }
            }
        }
    }

    // Delete a cloud recipe
    fun deleteRecipe(recipe: SushiRecipe) {
        viewModelScope.launch {
            try {
                firestoreRepository.deleteRecipe(recipe)

                recipe.localImagePath?.let { path ->
                    withContext(Dispatchers.IO) {
                        File(path).delete()
                    }
                }
            } catch (exception: Exception) {
                Log.e(
                    "HomeViewModel",
                    "Failed to delete recipe",
                    exception
                )
            }
        }
    }

    // Find a recipe by ID
    fun getRecipe(recipeId: Int): SushiRecipe? {
        return _uiState.value.allRecipes.find {
            it.id == recipeId
        }
    }

    // Retry loading recipes
    fun onRetry() {
        loadRecipes()
    }

    // Simulate an error for testing
    fun simulateError() {
        loadRecipes(simulateError = true)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        firestoreJob?.cancel()

        Log.d("HomeViewModel", "HomeViewModel cleared")

        super.onCleared()
    }
}
