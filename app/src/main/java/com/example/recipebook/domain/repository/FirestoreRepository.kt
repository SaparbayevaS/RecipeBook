
package com.example.recipebook.domain.repository

import com.example.recipebook.domain.model.SushiRecipe
import kotlinx.coroutines.flow.Flow

interface FirestoreRepository {

    // Получение списка рецептов в реальном времени
    fun observeRecipes(): Flow<List<SushiRecipe>>

    // Добавление рецепта
    suspend fun addRecipe(recipe: SushiRecipe): String

    // Обновление рецепта
    suspend fun updateRecipe(recipe: SushiRecipe)

    // Удаление рецепта
    suspend fun deleteRecipe(recipe: SushiRecipe)
}
