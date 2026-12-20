
package com.example.recipebook.data

import android.content.Context
import com.example.recipebook.domain.model.SushiRecipe
import org.json.JSONArray
import org.json.JSONObject

object RecipeStorage {

    private const val PREFS_NAME = "sushi_book_preferences"
    private const val RECIPES_KEY = "recipes"

    fun save(context: Context, recipes: List<SushiRecipe>) {
        val jsonArray = JSONArray()

        recipes.forEach { recipe ->
            val jsonObject = JSONObject().apply {
                put("id", recipe.id)
                put("name", recipe.name)
                put("category", recipe.category)
                put("cookingTime", recipe.cookingTime)
                put("description", recipe.description)
                put("ingredients", JSONArray(recipe.ingredients))
                put("instructions", JSONArray(recipe.instructions))
                put("isFavorite", recipe.isFavorite)
                put("imageUrl", recipe.imageUrl)
                put("localImagePath", recipe.localImagePath)
            }

            jsonArray.put(jsonObject)
        }

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(RECIPES_KEY, jsonArray.toString())
            .apply()
    }

    fun load(context: Context): List<SushiRecipe> {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val savedData = preferences.getString(RECIPES_KEY, null)
            ?: return SushiData.recipes

        return try {
            val jsonArray = JSONArray(savedData)

            List(jsonArray.length()) { index ->
                val jsonObject = jsonArray.getJSONObject(index)

                SushiRecipe(
                    id = jsonObject.getInt("id"),
                    name = jsonObject.optString("name", ""),
                    category = jsonObject.optString("category", "Japanese"),
                    cookingTime = jsonObject.optString("cookingTime", "Not specified"),
                    description = jsonObject.optString("description", ""),
                    ingredients = jsonObject
                        .optJSONArray("ingredients")
                        .toStringList(),
                    instructions = jsonObject
                        .optJSONArray("instructions")
                        .toStringList(),
                    isFavorite = jsonObject.optBoolean("isFavorite", false),
                    imageUrl = jsonObject.optString("imageUrl")
                        .takeUnless { it.isBlank() || it == "null" },
                    localImagePath = jsonObject.optString("localImagePath")
                        .takeUnless { it.isBlank() || it == "null" }
                )
            }
        } catch (exception: Exception) {
            SushiData.recipes
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()

        return List(length()) { index ->
            optString(index, "")
        }.filter { it.isNotBlank() }
    }
}
