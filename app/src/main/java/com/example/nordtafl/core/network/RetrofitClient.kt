package com.example.nordtafl.core.network

import android.content.Context
import com.example.nordtafl.core.security.TokenManager
import com.example.nordtafl.features.auth.data.remote.AuthApiService
import com.example.nordtafl.features.game.data.remote.GameApiService
import com.example.nordtafl.features.history.data.remote.HistoryApiService
import com.example.nordtafl.features.profile.data.remote.ProfileApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.example.nordtafl.features.ranking.data.remote.RankingApiService
object RetrofitClient {

    private const val BASE_URL = "https://nordtafl-backend-production.up.railway.app/"

    private lateinit var tokenManager: TokenManager

    fun init(context: Context) {
        tokenManager = TokenManager(context)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // 1. Crear authApiService SIN Authenticator
    private val authRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClient.Builder().addInterceptor(logging).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApiService: AuthApiService by lazy {
        authRetrofit.create(AuthApiService::class.java)
    }

    // 2. Crear el Authenticator con authApiService
    private val tokenAuthenticator: TokenAuthenticator by lazy {
        TokenAuthenticator(tokenManager, authApiService)
    }

    // 3. Cliente principal CON Authenticator
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val profileApiService: ProfileApiService by lazy {
        retrofit.create(ProfileApiService::class.java)
    }

    val gameApiService: GameApiService by lazy {
        retrofit.create(GameApiService::class.java)
    }
    val rankingApiService: RankingApiService by lazy {
        retrofit.create(RankingApiService::class.java)
    }

    val historyApiService: HistoryApiService by lazy {
        retrofit.create(HistoryApiService::class.java)
    }
}