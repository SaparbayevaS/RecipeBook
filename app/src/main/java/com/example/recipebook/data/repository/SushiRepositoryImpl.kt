
package com.example.recipebook.data.repository

import android.content.Context
import com.example.recipebook.data.RecipeStorage
import com.example.recipebook.data.SushiData
import com.example.recipebook.domain.model.SushiRecipe
import com.example.recipebook.domain.repository.SushiRepository

class SushiRepositoryImpl(
    context: Context,
    private val api: com.example.recipebook.data.remote.MealApiService
) : SushiRepository {

    private val appContext = context.applicationContext

    override suspend fun getRecipes(): List<SushiRecipe> {
        val savedRecipes = RecipeStorage
            .load(appContext)
            .associateBy { it.id }

        return SushiData.recipes.map { defaultRecipe ->
            val savedRecipe = savedRecipes[defaultRecipe.id]

            defaultRecipe.copy(
                isFavorite = savedRecipe?.isFavorite ?: false
            )
        }
    }

    override fun saveRecipes(recipes: List<SushiRecipe>) {
        RecipeStorage.save(appContext, recipes)
    }
}
