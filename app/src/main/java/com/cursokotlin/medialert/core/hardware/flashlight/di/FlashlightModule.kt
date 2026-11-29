package com.cursokotlin.medialert.core.hardware.flashlight.di

import com.cursokotlin.medialert.core.hardware.flashlight.data.FlashlightRepositoryImpl
import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FlashlightModule {
    @Binds
    @Singleton
    abstract fun bindFlashlightRepository(impl: FlashlightRepositoryImpl): FlashlightRepository
}