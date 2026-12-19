package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String
)

@Serializable
data class UserDto(
    val id: Long,
    val nama: String,
    val username: String,
    val no_hp: String? = null,
    val alamat: String? = null,
    val role: String
)

@Serializable
data class AuthData(
    val tokenType: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val refreshExpiresIn: Int,
    val user: UserDto
)
