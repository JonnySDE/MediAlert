package com.cursokotlin.medialert.features.permissions.di

import com.cursokotlin.medialert.features.permissions.data.datasource.remote.api.PreferencesApi
import com.cursokotlin.medialert.features.permissions.data.repositories.PermissionsRepositoryImpl
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PermissionsBindsModule {
    @Binds
    @Singleton
    abstract fun bindPermissionsRepository(impl: PermissionsRepositoryImpl): PermissionsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object PermissionsProvidesModule {
    @Provides
    @Singleton
    fun providePreferencesApi(retrofit: Retrofit): PreferencesApi =
        retrofit.create(PreferencesApi::class.java)
}