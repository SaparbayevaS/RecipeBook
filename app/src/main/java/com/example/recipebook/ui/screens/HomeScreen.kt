
package com.example.recipebook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.recipebook.domain.model.SushiRecipe
import com.example.recipebook.ui.theme.*
import com.example.recipebook.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onFavouriteClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onTestError: () -> Unit,
    onRecipeClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onAddRecipeClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val categories = listOf(
        "All",
        "Cold Rolls",
        "Baked Rolls",
        "Fried Rolls"
    )

    val colors = MaterialTheme.colorScheme
    val showSignOutDialog = remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SushiBook",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your little sushi kitchen",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            showSignOutDialog.value = true
                        }
                    ) {
                        Text(
                            text = "Sign out",
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            // Welcome section
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Discover something\ndelicious.",
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.onBackground
                    )

                    Text(
                        text = "Fresh ideas for your next sushi creation.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Search
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search sushi, ingredients...")
                    },
                    leadingIcon = {
                        Text("⌕", fontSize = 25.sp)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = BorderColor,
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.primary
                    )
                )
            }

            // Japanese Café banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PeachAccent
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Text(
                                text = "JAPANESE CAFÉ",
                                color = SoftBrown,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )

                            Text(
                                text = "Made for\nsushi lovers",
                                color = DeepGreen,
                                fontSize = 25.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Roll, bake, fry and enjoy",
                                color = SoftBrown,
                                fontSize = 11.sp
                            )
                        }

                        Text("🍣", fontSize = 68.sp)
                    }
                }
            }

            // Categories
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Text(
                        text = "Explore categories",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onBackground
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(categories) { category ->
                            val selected =
                                uiState.selectedCategory == category

                            Surface(
                                modifier = Modifier.clickable {
                                    onCategorySelected(category)
                                },
                                shape = RoundedCornerShape(50.dp),
                                color = if (selected) {
                                    colors.primary
                                } else {
                                    colors.surface
                                },
                                border = if (selected) null else {
                                    androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        BorderColor
                                    )
                                }
                            ) {
                                Text(
                                    text = category,
                                    modifier = Modifier.padding(
                                        horizontal = 17.dp,
                                        vertical = 11.dp
                                    ),
                                    color = if (selected) {
                                        colors.onPrimary
                                    } else {
                                        colors.onSurface
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Recipes heading
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (uiState.selectedCategory == "All") {
                            "Our sushi recipes"
                        } else {
                            uiState.selectedCategory
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onBackground
                    )

                    Text(
                        text = "${uiState.recipes.size} delicious ideas for you",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Recipe content
            when {
                uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colors.primary
                            )
                        }
                    }
                }

                uiState.error != null -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Something went wrong",
                                color = colors.error,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = uiState.error,
                                color = colors.onSurfaceVariant
                            )

                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Try again")
                            }
                        }
                    }
                }

                uiState.isEmpty || uiState.recipes.isEmpty() -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 35.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🍱", fontSize = 44.sp)

                            Text(
                                text = "No recipes found",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface
                            )

                            Text(
                                text = "Try another search or category.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = uiState.recipes,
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

            item {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    // Sign out confirmation
    if (showSignOutDialog.value) {
        AlertDialog(
            onDismissRequest = {
                showSignOutDialog.value = false
            },
            title = {
                Text(
                    text = "Sign out?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to sign out of your account?",
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog.value = false
                        onSignOutClick()
                    }
                ) {
                    Text(
                        text = "Sign out",
                        color = colors.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog.value = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = colors.surface
        )
    }
}

@Composable
fun SushiRecipeCard(
    recipe: SushiRecipe,
    onClick: () -> Unit,
    onFavouriteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (
                recipe.localImagePath != null ||
                recipe.imageUrl != null
            ) {
                AsyncImage(
                    model = recipe.localImagePath ?: recipe.imageUrl,
                    contentDescription = recipe.name,
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(LightGreen)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🍣", fontSize = 40.sp)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = recipe.category.uppercase(),
                    color = MatchaGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Text(
                    text = recipe.name,
                    color = colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = recipe.description,
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "◷ ${recipe.cookingTime}",
                    color = colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(onClick = onFavouriteClick) {
                Text(
                    text = if (recipe.isFavorite) "♥" else "♡",
                    color = if (recipe.isFavorite) {
                        SushiRed
                    } else {
                        colors.onSurfaceVariant
                    },
                    fontSize = 25.sp
                )
            }
        }
    }
}
