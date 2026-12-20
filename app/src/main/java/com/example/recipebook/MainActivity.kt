
package com.example.recipebook

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.recipebook.navigation.AppNavigation
import com.example.recipebook.ui.theme.RecipeBookTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            Log.d(
                "FCM",
                "Notification permission granted: $isGranted"
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "onCreate")

        enableEdgeToEdge()

        requestNotificationPermission()
        getAndSaveFcmToken()

        setContent {
            RecipeBookTheme {
                AppNavigation()
            }
        }
    }

    // Get FCM token and save it to Firestore
    private fun getAndSaveFcmToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val token = task.result

                    Log.d("FCM", "Token received successfully")

                    val userId = FirebaseAuth.getInstance()
                        .currentUser?.uid

                    if (userId != null) {
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(userId)
                            .set(
                                mapOf("fcmToken" to token),
                                SetOptions.merge()
                            )
                            .addOnSuccessListener {
                                Log.d(
                                    "FCM",
                                    "Token saved to Firestore"
                                )
                            }
                            .addOnFailureListener { exception ->
                                Log.e(
                                    "FCM",
                                    "Failed to save token",
                                    exception
                                )
                            }
                    } else {
                        Log.d(
                            "FCM",
                            "User is not logged in"
                        )
                    }

                } else {
                    Log.e(
                        "FCM",
                        "Failed to get FCM token",
                        task.exception
                    )
                }
            }
    }

    // Request notification permission for Android 13+
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permission = Manifest.permission.POST_NOTIFICATIONS

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("MainActivity", "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("MainActivity", "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("MainActivity", "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("MainActivity", "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("MainActivity", "onDestroy")
    }
}
