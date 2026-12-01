
package com.example.recipebook.di

import com.example.recipebook.data.remote.MealApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.koin.dsl.module

private const val BASE_URL =
    "https://www.themealdb.com/api/json/v1/1/"

val networkModule = module {

    // 1. Create OkHttpClient
    single {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
            .build()
    }

    // 2. Create Retrofit
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 3. Create API service
    single<MealApiService> {
        get<Retrofit>().create(MealApiService::class.java)
    }
}
