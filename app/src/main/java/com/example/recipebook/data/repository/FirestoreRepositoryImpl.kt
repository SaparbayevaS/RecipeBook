
package com.example.recipebook.data.repository

import com.example.recipebook.data.remote.FirestoreRecipe
import com.example.recipebook.domain.model.SushiRecipe
import com.example.recipebook.domain.repository.FirestoreRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : FirestoreRepository {

    private fun recipesCollection() =
        firestore.collection("users")
            .document(
                auth.currentUser?.uid
                    ?: throw IllegalStateException("User is not logged in")
            )
            .collection("recipes")

    // Observe recipes in real time
    override fun observeRecipes(): Flow<List<SushiRecipe>> {
        return recipesCollection()
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { document ->
                    document.toObject(FirestoreRecipe::class.java)
                        ?.toSushiRecipe(document.id)
                }
            }
    }

    // Add a new recipe
    override suspend fun addRecipe(recipe: SushiRecipe): String {
        val firestoreRecipe = recipe.toFirestoreRecipe()

        return recipesCollection()
            .add(firestoreRecipe)
            .await()
            .id
    }

    // Update an existing recipe
    override suspend fun updateRecipe(recipe: SushiRecipe) {
        val documentId = recipe.firestoreId
            ?: throw IllegalArgumentException("Recipe has no Firestore ID")

        recipesCollection()
            .document(documentId)
            .set(recipe.toFirestoreRecipe())
            .await()
    }

    // Delete a recipe
    override suspend fun deleteRecipe(recipe: SushiRecipe) {
        val documentId = recipe.firestoreId
            ?: throw IllegalArgumentException("Recipe has no Firestore ID")

        recipesCollection()
            .document(documentId)
            .delete()
            .await()
    }

    // Convert Firestore data to SushiRecipe
    private fun FirestoreRecipe.toSushiRecipe(documentId: String) =
        SushiRecipe(
            id = documentId.hashCode(),
            name = name,
            category = category,
            cookingTime = cookingTime,
            description = description,
            ingredients = ingredients,
            instructions = instructions,
            isFavorite = isFavorite,
            imageUrl = imageUrl,
            firestoreId = documentId
        )

    // Convert SushiRecipe to Firestore data
    private fun SushiRecipe.toFirestoreRecipe() =
        FirestoreRecipe(
            name = name,
            category = category,
            cookingTime = cookingTime,
            description = description,
            ingredients = ingredients,
            instructions = instructions,
            isFavorite = isFavorite,
            imageUrl = imageUrl
        )
}
