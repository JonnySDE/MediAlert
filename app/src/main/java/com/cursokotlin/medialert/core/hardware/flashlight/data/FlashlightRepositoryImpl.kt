package com.cursokotlin.medialert.core.hardware.flashlight.data


import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import javax.inject.Inject

class FlashlightRepositoryImpl @Inject constructor(
    private val dataSource: FlashlightDataSource,
) : FlashlightRepository {
    override val isAvailable: Boolean get() = dataSource.isAvailable
    override suspend fun blink(durationMs: Long): Boolean = dataSource.blink(durationMs)
}