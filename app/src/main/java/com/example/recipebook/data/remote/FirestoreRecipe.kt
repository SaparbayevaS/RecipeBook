package com.example.recipebook.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class FirestoreRecipe(
    @DocumentId
    val id: String = "",

    val name: String = "",
    val category: String = "",
    val cookingTime: String = "",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val imageUrl: String? = null,

    @ServerTimestamp
    val createdAt: Timestamp? = null
)
