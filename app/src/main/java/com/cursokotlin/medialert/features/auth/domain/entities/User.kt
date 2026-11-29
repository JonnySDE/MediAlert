package com.cursokotlin.medialert.features.auth.domain.entities

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: Role,
)