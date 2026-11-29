package com.cursokotlin.medialert.features.permissions.data.datasource.remote.api

import com.cursokotlin.medialert.features.permissions.data.datasource.remote.models.PreferencesRequestDto
import retrofit2.http.Body
import retrofit2.http.PATCH

interface PreferencesApi {
    @PATCH("users/me/preferences")
    suspend fun updatePreferences(@Body body: PreferencesRequestDto)
}