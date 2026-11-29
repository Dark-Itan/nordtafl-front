package com.example.nordtafl.features.auth.domain.model

data class UserSession(
    val userId: String,
    val nombre: String,
    val correo: String,
    val rol: String,
    val accessToken: String,
    val refreshToken: String
)