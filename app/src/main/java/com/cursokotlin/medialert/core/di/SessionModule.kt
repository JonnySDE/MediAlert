package com.cursokotlin.medialert.core.di

import com.cursokotlin.medialert.core.session.DataStoreSessionStorage
import com.cursokotlin.medialert.core.session.SessionStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    @Singleton
    abstract fun bindSessionStorage(impl: DataStoreSessionStorage): SessionStorage
}