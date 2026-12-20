
package com.example.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.recipebook.data.SushiData
import com.example.recipebook.domain.model.SushiRecipe
import com.example.recipebook.ui.theme.RecipeBookTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favoriteRecipes: List<SushiRecipe>,
    onBackClick: () -> Unit = {},
    onRecipeClick: (Int) -> Unit = {},
    onFavouriteClick: (Int) -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "‹",
                            fontSize = 34.sp,
                            color = colors.onBackground
                        )
                    }
                },
                title = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Your Collection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onBackground
                        )

                        Text(
                            text = "Recipes you love",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background
                )
            )
        }
    ) { innerPadding ->

        if (favoriteRecipes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "♡",
                    style = MaterialTheme.typography.displayLarge,
                    color = colors.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Nothing here yet",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your favorite sushi recipes will appear here. Tap the heart on any recipe to save it to your collection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Made with love ♡",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "${favoriteRecipes.size} saved recipes",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(
                    items = favoriteRecipes,
                    key = { recipe ->
                        recipe.firestoreId ?: "local_${recipe.id}"
                    }
                ) { recipe ->
                    SushiRecipeCard(
                        recipe = recipe,
                        onClick = {
                            onRecipeClick(recipe.id)
                        },
                        onFavouriteClick = {
                            onFavouriteClick(recipe.id)
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesScreenPreview() {
    RecipeBookTheme {
        FavoritesScreen(
            favoriteRecipes = SushiData.recipes
                .take(1)
                .map { it.copy(isFavorite = true) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesScreenDarkPreview() {
    RecipeBookTheme(darkTheme = true) {
        FavoritesScreen(
            favoriteRecipes = SushiData.recipes
                .take(1)
                .map { it.copy(isFavorite = true) }
        )
    }
}
