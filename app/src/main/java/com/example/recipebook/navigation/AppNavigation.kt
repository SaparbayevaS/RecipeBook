
package com.example.recipebook.navigation

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.recipebook.ui.screens.AddRecipeScreen
import com.example.recipebook.ui.screens.CameraCaptureScreen
import com.example.recipebook.ui.screens.FavoritesScreen
import com.example.recipebook.ui.screens.HomeScreen
import com.example.recipebook.ui.screens.RecipeDetailsScreen
import com.example.recipebook.ui.screens.LoginScreen

import com.example.recipebook.ui.viewmodel.HomeViewModel
import com.example.recipebook.presentation.auth.AuthViewModel

import com.google.firebase.analytics.FirebaseAnalytics

import org.koin.compose.viewmodel.koinViewModel
import org.koin.compose.koinInject

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val analytics: FirebaseAnalytics = koinInject()

    val homeViewModel: HomeViewModel = koinViewModel()
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    val authViewModel: AuthViewModel = koinViewModel()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Observe navigation changes
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Firebase Analytics: screen view
    LaunchedEffect(currentRoute) {
        currentRoute?.let { route ->
            val bundle = Bundle().apply {
                putString(
                    FirebaseAnalytics.Param.SCREEN_NAME,
                    route
                )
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

    NavHost(
        navController = navController,
        startDestination = if (authState.isLoggedIn) "home" else "login"
    ) {

        // Login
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

        // Home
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
                    navController.navigate("favorites")
                },

                onAddRecipeClick = {
                    navController.navigate("add")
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

        // Recipe details
        composable(
            route = "details/{recipeId}",
            arguments = listOf(
                navArgument("recipeId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val recipeId = backStackEntry.arguments?.getInt("recipeId")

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

        // Add recipe
        composable("add") { backStackEntry ->

            val photoPath by backStackEntry.savedStateHandle
                .getStateFlow("captured_photo_path", "")
                .collectAsStateWithLifecycle()

            var saveRequested by remember {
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
                        }

                        !uiState.isSavingRecipe -> {
                            backStackEntry.savedStateHandle
                                .set("captured_photo_path", "")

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

                    homeViewModel.addRecipe(
                        name = name,
                        category = category,
                        cookingTime = time,
                        description = description,
                        ingredients = ingredients,
                        instructions = instructions,
                        photoPath = localPhotoPath
                    )

                    saveRequested = true
                }
            )
        }

        // Camera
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

        // Favorites
        composable("favorites") {

            FavoritesScreen(
                favoriteRecipes = uiState.favoriteRecipes,

                onBackClick = {
                    navController.popBackStack()
                },

                onRecipeClick = { recipeId ->
                    navController.navigate("details/$recipeId")
                }
            )
        }
    }
}
