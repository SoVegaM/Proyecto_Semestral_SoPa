package com.example.app_gruposopa.data.remote

import com.example.app_gruposopa.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Una sola instancia de Retrofit para toda la app.
// La dirección viene de build.gradle.kts (API_URL), así se cambia en un solo lugar
object RetrofitInstance {

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
