package com.cursokotlin.medialert.core.hardware.alarm.di

import com.cursokotlin.medialert.core.hardware.alarm.data.AlarmRepositoryImpl
import com.cursokotlin.medialert.core.hardware.alarm.domain.repositories.AlarmRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AlarmModule {
    @Binds
    @Singleton
    abstract fun bindAlarmRepository(impl: AlarmRepositoryImpl): AlarmRepository
}