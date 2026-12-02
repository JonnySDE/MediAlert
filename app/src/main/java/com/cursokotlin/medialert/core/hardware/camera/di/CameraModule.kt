package com.cursokotlin.medialert.core.hardware.camera.di

import com.cursokotlin.medialert.core.hardware.camera.data.QrScannerRepositoryImpl
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScannerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {
    @Binds
    @Singleton
    abstract fun bindQrScannerRepository(impl: QrScannerRepositoryImpl): QrScannerRepository
}
