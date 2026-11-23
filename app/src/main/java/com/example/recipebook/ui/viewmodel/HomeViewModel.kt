package com.example.recipebook.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.data.repository.SushiRepositoryImpl
import com.example.recipebook.domain.model.SushiRecipe
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SushiRepositoryImpl(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        Log.d("HomeViewModel", "HomeViewModel initialized")
        loadRecipes()
    }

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

                val recipes = withContext(Dispatchers.IO) {
                    repository.getRecipes()
                }

                _uiState.update {
                    it.copy(
                        allRecipes = recipes,
                        isLoading = false,
                        error = null
                    )
                }

                updateRecipes()
            } catch (exception: Exception) {
                Log.e(
                    "HomeViewModel",
                    "Failed to load recipes",
                    exception
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Something went wrong. Please check your internet connection and try again.",
                        isEmpty = false
                    )
                }
            }
        }
    }

    private fun updateRecipes() {
        _uiState.update { currentState ->
            val filteredRecipes = currentState.allRecipes.filter { recipe ->
                val matchesSearch = recipe.name.contains(
                    currentState.searchQuery,
                    ignoreCase = true
                )

                val matchesCategory =
                    currentState.selectedCategory == "All" ||
                        recipe.category == currentState.selectedCategory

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

    fun onFavouriteClick(recipeId: Int) {
        val updatedRecipes = _uiState.value.allRecipes.map { recipe ->
            if (recipe.id == recipeId) {
                recipe.copy(isFavorite = !recipe.isFavorite)
            } else {
                recipe
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRecipes(updatedRecipes)
        }

        _uiState.update {
            it.copy(allRecipes = updatedRecipes)
        }

        updateRecipes()
    }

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

        _uiState.update {
            it.copy(
                isSavingRecipe = true,
                recipeSaveError = null
            )
        }

        viewModelScope.launch {
            try {
                val newRecipe = withContext(Dispatchers.IO) {
                    val permanentPhotoPath = photoPath?.let { sourcePath ->
                        val sourceFile = File(sourcePath)

                        if (!sourceFile.exists() || !sourceFile.isFile) {
                            throw IOException("Selected photo was not found.")
                        }

                        val photoDirectory = File(
                            getApplication<Application>().filesDir,
                            "recipe_photos"
                        )

                        if (!photoDirectory.exists() &&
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

                    val currentRecipes = _uiState.value.allRecipes

                    SushiRecipe(
                        id = (currentRecipes.maxOfOrNull { it.id } ?: 0) + 1,
                        name = name,
                        category = category,
                        cookingTime = cookingTime,
                        description = description,
                        ingredients = ingredients,
                        instructions = instructions,
                        localImagePath = permanentPhotoPath
                    )
                }

                val updatedRecipes = _uiState.value.allRecipes + newRecipe

                withContext(Dispatchers.IO) {
                    repository.saveRecipes(updatedRecipes)
                }

                _uiState.update {
                    it.copy(
                        allRecipes = updatedRecipes,
                        isSavingRecipe = false,
                        recipeSaveError = null
                    )
                }

                updateRecipes()
            } catch (exception: Exception) {
                Log.e(
                    "HomeViewModel",
                    "Failed to save recipe",
                    exception
                )

                _uiState.update {
                    it.copy(
                        isSavingRecipe = false,
                        recipeSaveError = "Could not save recipe: ${exception.message}"
                    )
                }
            }
        }
    }

    fun getRecipe(recipeId: Int): SushiRecipe? {
        return _uiState.value.allRecipes.find {
            it.id == recipeId
        }
    }

    fun onRetry() {
        loadRecipes()
    }

    fun simulateError() {
        loadRecipes(simulateError = true)
    }

    override fun onCleared() {
        Log.d("HomeViewModel", "HomeViewModel cleared")
        super.onCleared()
    }
}
