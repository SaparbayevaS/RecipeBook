
package com.example.recipebook.navigation

import android.os.Bundle
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipebook.presentation.auth.AuthViewModel
import com.example.recipebook.ui.screens.AddRecipeScreen
import com.example.recipebook.ui.screens.CameraCaptureScreen
import com.example.recipebook.ui.screens.FavoritesScreen
import com.example.recipebook.ui.screens.HomeScreen
import com.example.recipebook.ui.screens.LoginScreen
import com.example.recipebook.ui.screens.RecipeDetailsScreen
import com.example.recipebook.ui.viewmodel.HomeViewModel
import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val analytics: FirebaseAnalytics = koinInject()

    val homeViewModel: HomeViewModel = koinViewModel()
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    val authViewModel: AuthViewModel = koinViewModel()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainRoutes = listOf("home", "favorites", "add")
    val showBottomBar = currentRoute in mainRoutes

    val colors = MaterialTheme.colorScheme

    fun navigateToMainRoute(route: String) {
        navController.navigate(route) {
            popUpTo("home") {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(currentRoute) {
        currentRoute?.let { route ->
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, route)
                putString(
                    FirebaseAnalytics.Param.SCREEN_CLASS,
                    "AppNavigation"
                )
            }

            analytics.logEvent(
                FirebaseAnalytics.Event.SCREEN_VIEW,
                bundle
            )
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = colors.surface,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navigateToMainRoute("home")
                        },
                        icon = {
                            Text("⌂", fontSize = 23.sp)
                        },
                        label = {
                            Text("Home")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                            indicatorColor = colors.secondary.copy(alpha = 0.2f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "favorites",
                        onClick = {
                            navigateToMainRoute("favorites")
                        },
                        icon = {
                            Text("♡", fontSize = 25.sp)
                        },
                        label = {
                            Text("Favorites")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                            indicatorColor = colors.secondary.copy(alpha = 0.2f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "add",
                        onClick = {
                            navigateToMainRoute("add")
                        },
                        icon = {
                            Text("＋", fontSize = 25.sp)
                        },
                        label = {
                            Text("Add recipe")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant,
                            indicatorColor = colors.secondary.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = if (authState.isLoggedIn) "home" else "login",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("login") {

                LaunchedEffect(authState.isLoggedIn) {
                    if (authState.isLoggedIn) {
                        navController.navigate("home") {
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    }
                }

                LoginScreen(
                    uiState = authState,
                    onSignIn = authViewModel::signIn,
                    onSignUp = authViewModel::signUp
                )
            }

            composable("home") {

                HomeScreen(
                    uiState = uiState,
                    onSearchChange = homeViewModel::onSearchChange,
                    onCategorySelected = homeViewModel::onCategorySelected,
                    onFavouriteClick = homeViewModel::onFavouriteClick,
                    onRetry = homeViewModel::onRetry,
                    onTestError = homeViewModel::simulateError,

                    onRecipeClick = { recipeId ->
                        navController.navigate("details/$recipeId")
                    },

                    onFavoritesClick = {
                        navigateToMainRoute("favorites")
                    },

                    onAddRecipeClick = {
                        navigateToMainRoute("add")
                    },

                    onSignOutClick = {
                        authViewModel.signOut()

                        navController.navigate("login") {
                            popUpTo("home") {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(
                route = "details/{recipeId}",
                arguments = listOf(
                    navArgument("recipeId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val recipeId = backStackEntry.arguments
                    ?.getInt("recipeId")

                val recipe = recipeId?.let {
                    homeViewModel.getRecipe(it)
                }

                if (recipe != null) {
                    RecipeDetailsScreen(
                        recipe = recipe,

                        onBackClick = {
                            navController.popBackStack()
                        },

                        onFavoriteClick = {
                            homeViewModel.onFavouriteClick(recipe.id)
                        },

                        onDeleteClick = {
                            homeViewModel.deleteRecipe(recipe)
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable("add") { backStackEntry ->

                val photoPath by backStackEntry.savedStateHandle
                    .getStateFlow("captured_photo_path", "")
                    .collectAsStateWithLifecycle()

                var saveRequested by remember {
                    mutableStateOf(false)
                }

                var saveStarted by remember {
                    mutableStateOf(false)
                }

                LaunchedEffect(
                    saveRequested,
                    uiState.isSavingRecipe,
                    uiState.recipeSaveError
                ) {
                    if (saveRequested) {
                        when {
                            uiState.recipeSaveError != null -> {
                                saveRequested = false
                                saveStarted = false
                            }

                            uiState.isSavingRecipe -> {
                                saveStarted = true
                            }

                            saveStarted -> {
                                backStackEntry.savedStateHandle
                                    .set("captured_photo_path", "")

                                saveRequested = false
                                saveStarted = false

                                navController.popBackStack()
                            }
                        }
                    }
                }

                AddRecipeScreen(
                    photoPath = photoPath.takeIf {
                        it.isNotBlank()
                    },

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onCameraClick = {
                        navController.navigate("camera")
                    },

                    onSaveClick = {
                            name,
                            category,
                            time,
                            description,
                            ingredients,
                            instructions,
                            localPhotoPath ->

                        saveStarted = false
                        saveRequested = true

                        homeViewModel.addRecipe(
                            name = name,
                            category = category,
                            cookingTime = time,
                            description = description,
                            ingredients = ingredients,
                            instructions = instructions,
                            photoPath = localPhotoPath
                        )
                    }
                )
            }

            composable("camera") {

                CameraCaptureScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },

                    onPhotoCaptured = { capturedPath ->

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("captured_photo_path", capturedPath)

                        navController.popBackStack()
                    }
                )
            }

            composable("favorites") {

                FavoritesScreen(
                    favoriteRecipes = uiState.favoriteRecipes,

                    onBackClick = {
                        navigateToMainRoute("home")
                    },

                    onRecipeClick = { recipeId ->
                        navController.navigate("details/$recipeId")
                    },

                    onFavouriteClick = { recipeId ->
                        homeViewModel.onFavouriteClick(recipeId)
                    }
                )
            }
        }
    }
}
