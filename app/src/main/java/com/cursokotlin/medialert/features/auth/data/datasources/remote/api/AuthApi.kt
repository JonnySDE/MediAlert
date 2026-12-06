package com.cursokotlin.medialert.features.auth.data.datasources.remote.api

import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.LoginRequestDto
import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.LoginResponseDto
import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): LoginResponseDto
}