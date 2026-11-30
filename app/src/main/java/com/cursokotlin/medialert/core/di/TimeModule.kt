package com.cursokotlin.medialert.core.di

import com.cursokotlin.medialert.core.common.TimeSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object TimeModule {
    @Provides
    fun provideTimeSource(): TimeSource = TimeSource { System.currentTimeMillis() }
}
