package com.cursokotlin.medialert.core.hardware.vibration.di

import com.cursokotlin.medialert.core.hardware.vibration.data.VibrationRepositoryImpl
import com.cursokotlin.medialert.core.hardware.vibration.domain.repositories.VibrationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VibrationModule {
    @Binds
    @Singleton
    abstract fun bindVibrationRepository(impl: VibrationRepositoryImpl): VibrationRepository
}
