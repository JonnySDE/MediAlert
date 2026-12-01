package com.cursokotlin.medialert.features.reminder.di

import com.cursokotlin.medialert.features.reminder.data.alarm.AlarmReminderScheduler
import com.cursokotlin.medialert.features.reminder.domain.repositories.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReminderModule {
    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler
}
