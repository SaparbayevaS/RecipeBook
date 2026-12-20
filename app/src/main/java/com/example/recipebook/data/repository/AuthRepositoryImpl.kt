
package com.example.recipebook.data.repository

import android.util.Log
import com.example.recipebook.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val messaging: FirebaseMessaging,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun signUp(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            require(email.isNotBlank()) {
                "Email cannot be empty."
            }

            require(password.isNotBlank()) {
                "Password cannot be empty."
            }

            auth.createUserWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            saveFcmToken()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            require(email.isNotBlank()) {
                "Email cannot be empty."
            }

            require(password.isNotBlank()) {
                "Password cannot be empty."
            }

            auth.signInWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            saveFcmToken()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Save FCM token to Firestore
    private suspend fun saveFcmToken() {
        try {
            val userId = auth.currentUser?.uid ?: return
            val token = messaging.token.await()

            firestore.collection("users")
                .document(userId)
                .set(
                    mapOf("fcmToken" to token),
                    SetOptions.merge()
                )
                .await()

            Log.d("FCM", "Token saved successfully")

        } catch (e: Exception) {
            Log.e(
                "FCM",
                "Failed to save token",
                e
            )
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    override fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}
