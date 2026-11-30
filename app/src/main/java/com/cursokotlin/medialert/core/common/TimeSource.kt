package com.cursokotlin.medialert.core.common

/** Hora actual en milisegundos. En las pruebas se reemplaza por una hora fija. */
fun interface TimeSource {
    fun nowMillis(): Long
}
