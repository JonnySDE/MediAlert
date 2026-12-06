package com.cursokotlin.medialert.features.treatment.di

import android.content.Context
import androidx.room.Room
import com.cursokotlin.medialert.features.treatment.data.datasources.local.TreatmentDatabase
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.DoseDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PendingDoseEventDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PrescriptionDao
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.api.TreatmentApi
import com.cursokotlin.medialert.features.treatment.data.repositories.TreatmentRepositoryImpl
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.treatment.data.sync.TreatmentSessionCleaner
import dagger.Binds
import dagger.multibindings.IntoSet
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TreatmentBindsModule {
    @Binds
    @Singleton
    abstract fun bindTreatmentRepository(impl: TreatmentRepositoryImpl): TreatmentRepository

    @Binds
    @IntoSet
    abstract fun bindTreatmentCleaner(impl: TreatmentSessionCleaner): SessionCleaner
}

@Module
@InstallIn(SingletonComponent::class)
object TreatmentProvidesModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TreatmentDatabase =
        Room.databaseBuilder(context, TreatmentDatabase::class.java, TreatmentDatabase.NAME)
            // Es una copia de lo que hay en la API: si cambia la estructura se borra y se vuelve a sincronizar
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun providePrescriptionDao(database: TreatmentDatabase): PrescriptionDao = database.prescriptionDao()

    @Provides
    fun providePendingDoseEventDao(database: TreatmentDatabase): PendingDoseEventDao = database.pendingDoseEventDao()

    @Provides
    fun provideDoseDao(database: TreatmentDatabase): DoseDao = database.doseDao()

    @Provides
    @Singleton
    fun provideTreatmentApi(retrofit: Retrofit): TreatmentApi = retrofit.create(TreatmentApi::class.java)
}
