
package com.example.recipebook.di

import android.content.Context

import com.example.recipebook.data.repository.AuthRepositoryImpl
import com.example.recipebook.data.repository.SushiRepositoryImpl
import com.example.recipebook.data.repository.FirestoreRepositoryImpl

import com.example.recipebook.domain.repository.AuthRepository
import com.example.recipebook.domain.repository.SushiRepository
import com.example.recipebook.domain.repository.FirestoreRepository

import com.example.recipebook.presentation.auth.AuthViewModel
import com.example.recipebook.ui.viewmodel.HomeViewModel

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // Firebase
    single<FirebaseAuth> {
        FirebaseAuth.getInstance()
    }

    single<FirebaseFirestore> {
        FirebaseFirestore.getInstance()
    }

    single<FirebaseAnalytics> {
        FirebaseAnalytics.getInstance(get())
    }

    single<FirebaseMessaging> {
        FirebaseMessaging.getInstance()
    }

    // Repositories
    single<AuthRepository> {
        AuthRepositoryImpl(
            auth = get(),
            messaging = get(),
            firestore = get()
        )
    }

    single<SushiRepository> {
        SushiRepositoryImpl(
            get<Context>(),
            get()
        )
    }

    single<FirestoreRepository> {
        FirestoreRepositoryImpl(
            firestore = get(),
            auth = get()
        )
    }

    // ViewModels
    viewModel {
        AuthViewModel(get())
    }

    viewModel {
        HomeViewModel(
            repository = get(),
            appContext = get(),
            analytics = get(),
            firestoreRepository = get(),
            auth = get()
        )
    }
}
