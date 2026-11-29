package com.cursokotlin.medialert.core.hardware.alarm.domain.repositories

interface AlarmRepository {
    /** Android 12+: el usuario debe permitir "Alarmas y recordatorios". Antes siempre es posible. */
    fun canScheduleExactAlarms(): Boolean
}