
package com.example.recipebook

import android.app.Application
import com.example.recipebook.di.appModule
import com.example.recipebook.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RecipeBookApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@RecipeBookApp)

            modules(
                networkModule,
                appModule
            )
        }
    }
}
