
package com.example.recipebook.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = repository.isUserLoggedIn()
        )
    )

    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Registration
    fun signUp(email: String, password: String) {
        authenticate {
            repository.signUp(email, password)
        }
    }

    // Login
    fun signIn(email: String, password: String) {
        authenticate {
            repository.signIn(email, password)
        }
    }

    // Shared authentication logic
    private fun authenticate(
        action: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {

            _uiState.value = AuthUiState(
                isLoading = true
            )

            val result = try {
                action()
            } catch (exception: Exception) {
                Result.failure(exception)
            }

            _uiState.value = if (result.isSuccess) {

                AuthUiState(
                    isLoggedIn = true
                )

            } else {

                AuthUiState(
                    errorMessage = result.exceptionOrNull()
                        ?.toUserMessage()
                        ?: "Something went wrong. Please try again."
                )
            }
        }
    }

    // Convert Firebase errors into user-friendly messages
    private fun Throwable.toUserMessage(): String {
        return when (this) {

            is FirebaseAuthWeakPasswordException ->
                "Password must contain at least 6 characters."

            is FirebaseAuthUserCollisionException ->
                "This email is already registered."

            is FirebaseAuthInvalidCredentialsException ->
                "Invalid email or password. Please check your details."

            is FirebaseNetworkException ->
                "No internet connection. Please try again."

            else ->
                "Something went wrong. Please try again."
        }
    }

    // Logout
    fun signOut() {
        repository.signOut()

        _uiState.value = AuthUiState()
    }
}
