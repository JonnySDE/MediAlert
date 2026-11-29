package com.cursokotlin.medialert.core.hardware.alarm.data

import com.cursokotlin.medialert.core.hardware.alarm.domain.repositories.AlarmRepository
import javax.inject.Inject

class AlarmRepositoryImpl @Inject constructor(
    private val dataSource: AlarmDataSource,
) : AlarmRepository {
    override fun canScheduleExactAlarms(): Boolean = dataSource.canScheduleExactAlarms()
}