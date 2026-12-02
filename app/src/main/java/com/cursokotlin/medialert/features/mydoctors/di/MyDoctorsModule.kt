package com.cursokotlin.medialert.features.mydoctors.di

import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.api.MyDoctorsApi
import com.cursokotlin.medialert.features.mydoctors.data.repositories.MyDoctorsRepositoryImpl
import com.cursokotlin.medialert.features.mydoctors.domain.repositories.MyDoctorsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MyDoctorsBindsModule {
    @Binds
    @Singleton
    abstract fun bindMyDoctorsRepository(impl: MyDoctorsRepositoryImpl): MyDoctorsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object MyDoctorsProvidesModule {
    @Provides
    @Singleton
    fun provideMyDoctorsApi(retrofit: Retrofit): MyDoctorsApi = retrofit.create(MyDoctorsApi::class.java)
}
