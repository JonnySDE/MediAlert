package com.cursokotlin.medialert.features.doctor.domain.entities

data class LinkCode(
    val code: String,
    val expiresAt: String,
    val validSeconds: Int,
)