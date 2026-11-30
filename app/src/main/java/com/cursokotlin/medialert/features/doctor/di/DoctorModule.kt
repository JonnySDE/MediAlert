package com.cursokotlin.medialert.features.doctor.di

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.api.DoctorApi
import com.cursokotlin.medialert.features.doctor.data.repositories.DoctorRepositoryImpl
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DoctorModule {

    @Binds
    @Singleton
    abstract fun bindDoctorRepository(impl: DoctorRepositoryImpl): DoctorRepository

    companion object {
        @Provides
        @Singleton
        fun provideDoctorApi(retrofit: Retrofit): DoctorApi =
            retrofit.create(DoctorApi::class.java)
    }
}