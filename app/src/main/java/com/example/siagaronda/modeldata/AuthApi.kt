package com.example.siagaronda.modeldata

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.AuthData
import com.example.siagaronda.modeldata.LoginRequest
import com.example.siagaronda.modeldata.LogoutRequest
import com.example.siagaronda.modeldata.RefreshRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Response<ApiResponse<AuthData>>
}
