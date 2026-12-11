package com.example.projectfinalfarmramiro.data.remote

import com.example.projectfinalfarmramiro.BuildConfig
import com.example.projectfinalfarmramiro.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val BASE_URL: String = BuildConfig.BASE_URL

    fun createApi(tokenManager: TokenManager): GranjaApiService {
        val logging = HttpLoggingInterceptor().apply {
            // Nunca imprimir el token en Logcat
            redactHeader("Authorization")
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GranjaApiService::class.java)
    }
}