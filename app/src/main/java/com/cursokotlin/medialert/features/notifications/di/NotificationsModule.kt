package com.cursokotlin.medialert.features.notifications.di

import com.cursokotlin.medialert.features.notifications.data.datasources.remote.api.DeviceApi
import com.cursokotlin.medialert.features.notifications.data.repositories.DeviceRepositoryImpl
import com.cursokotlin.medialert.features.notifications.domain.repositories.DeviceRepository
import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.notifications.data.repositories.DeviceSessionCleaner
import dagger.Binds
import dagger.multibindings.IntoSet
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsBindsModule {
    @Binds
    @Singleton
    abstract fun bindDeviceRepository(impl: DeviceRepositoryImpl): DeviceRepository

    @Binds
    @IntoSet
    abstract fun bindDeviceCleaner(impl: DeviceSessionCleaner): SessionCleaner
}

@Module
@InstallIn(SingletonComponent::class)
object NotificationsProvidesModule {
    @Provides
    @Singleton
    fun provideDeviceApi(retrofit: Retrofit): DeviceApi = retrofit.create(DeviceApi::class.java)
}
