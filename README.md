# 🍣 SushiBook

SushiBook is an Android application built with Kotlin and Jetpack Compose. It allows users to explore Japanese recipes, view recipe details, save favorites, and add their own recipes.

The application has a Japanese-inspired design with soft pink, white, and red colors.

## Features

- **Browse Recipes** — load Japanese recipes from TheMealDB API.
- **Search** — find recipes by name.
- **Filter by Category** — All, Chicken, Seafood, Side, Pork, and Vegetarian.
- **Recipe Details** — view ingredients, instructions, descriptions, and images.
- **Add Recipes** — create custom recipes.
- **Favorites** — save and view favorite recipes.
- **Local Storage** — save recipes and favorites using SharedPreferences.
- **Dark Mode** — support for light and dark themes.
- **Error Handling** — display errors and allow users to retry loading.
- **User Authentication** — register, log in, and log out using Firebase Authentication.

## Screens

1. Login Screen
2. Home Screen
3. Recipe Details Screen
4. Add Recipe Screen
5. Favorites Screen

## SIS5 — API Integration

The application uses [TheMealDB API](https://www.themealdb.com/api.php).

Base URL:

`https://www.themealdb.com/api/json/v1/1/`

Endpoints:

- `filter.php?a=Japanese` — retrieves Japanese meals.
- `lookup.php?i={id}` — retrieves full recipe information.

Retrofit handles HTTP requests, OkHttp manages HTTP client configuration, and Gson converts JSON responses into DTO objects.

## SIS6 — Dependency Injection with Koin

The application uses **Koin** for dependency injection.

Koin manages dependencies between different application layers and provides objects when they are needed.

### Koin Modules

- **NetworkModule** — provides OkHttpClient, Retrofit, and MealApiService as singletons.
- **AppModule** — provides repositories, Firebase dependencies, and ViewModels.

### Constructor Injection

- `SushiRepositoryImpl` receives `MealApiService` through its constructor.
- `HomeViewModel` receives the `SushiRepository` interface through its constructor.
- `AuthViewModel` receives the `AuthRepository` interface through its constructor.

### Koin Initialization

Koin is initialized in the custom `RecipeBookApp` Application class using `startKoin`.

ViewModels are retrieved in Jetpack Compose screens using `koinViewModel()`.

## SIS7 — Firebase Integration

The application uses Firebase services.

### Firebase Authentication

Firebase Authentication provides user authentication functionality:

- User registration with email and password.
- User login.
- User logout.
- Authentication state checking.
- User-friendly error handling.

### Cloud Firestore

Cloud Firestore is configured as the application's cloud database for future data storage functionality.

### Firebase Analytics

Firebase Analytics is registered as an application dependency for analytics functionality.

## Architecture

The application uses **MVVM (Model-View-ViewModel)** architecture with separate Domain, Data, and Presentation layers.

### Domain Layer

- `SushiRecipe` — application recipe model.
- `SushiRepository` — repository interface.
- `AuthRepository` — authentication repository interface.

### Data Layer

- `MealApiService` — defines API endpoints.
- `MealDto` — API response models.
- `NetworkModule` — configures OkHttp and Retrofit using Koin.
- `SushiRepositoryImpl` — loads API data and converts DTOs into domain models.
- `AuthRepositoryImpl` — implements Firebase authentication.
- `RecipeStorage` — saves recipes locally using SharedPreferences and JSON.

### Presentation Layer

- `HomeViewModel` — manages recipe loading and user actions.
- `AuthViewModel` — manages authentication and authentication state.
- `HomeUiState` — represents the home screen UI state.
- `AuthUiState` — represents the authentication UI state.
- Jetpack Compose screens display application state and send user actions to ViewModels.

### Dependency Injection Layer

- `NetworkModule` — provides network dependencies.
- `AppModule` — provides repositories, Firebase services, and ViewModels.
- `RecipeBookApp` — initializes Koin when the application starts.

### Data Flow

1. The user performs an action on the screen.
2. The screen calls a ViewModel callback.
3. The ViewModel requests data from a repository.
4. The repository communicates with TheMealDB API or Firebase.
5. API DTOs are converted into domain models when necessary.
6. The ViewModel updates the UI state.
7. Jetpack Compose displays the updated state.

## UI States

- **Loading** — data is being loaded.
- **Content** — recipes are displayed.
- **Empty** — no recipes match the search or category.
- **Error** — an error message is displayed with a retry action.

## Technologies

- Kotlin
- Android SDK
- Jetpack Compose
- Material 3
- Navigation Compose
- MVVM Architecture
- ViewModel
- Kotlin Coroutines
- StateFlow
- Koin
- Retrofit
- OkHttp
- Gson
- TheMealDB API
- Firebase Authentication
- Cloud Firestore
- Firebase Analytics
- SharedPreferences
- JSON

## How to Run

1. Clone the repository:

   `git clone https://github.com/SaparbayevaS/RecipeBook.git`

2. Open the project in Android Studio.
3. Make sure `google-services.json` is placed inside the `app/` directory.
4. Wait for Gradle Sync.
5. Start an Android emulator or connect an Android device.
6. Run the application.

An internet connection is required to load recipes and use Firebase Authentication.

## Minimum Requirements

- Android 7.0 (API 24) or higher.
- Android Studio with Kotlin and Jetpack Compose support.
- Internet connection.

## Author

Created as a student project for the SIS course.

GitHub: https://github.com/SaparbayevaS/RecipeBook