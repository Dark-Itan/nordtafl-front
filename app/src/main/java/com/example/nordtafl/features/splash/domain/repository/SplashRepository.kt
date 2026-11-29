package com.example.nordtafl.features.splash.domain.repository

interface SplashRepository {
    suspend fun validateSession(): Boolean
}