package com.cursokotlin.medialert.core.session

/**
 * Borra lo que una feature guardó del usuario al cerrar sesión. Cada feature registra el suyo con
 * @Binds @IntoSet y LogoutUseCase los ejecuta todos, sin conocerlos uno por uno.
 */
interface SessionCleaner {
    /** Orden de ejecución, de menor a mayor: las alarmas se quitan antes de borrar las tomas. */
    val order: Int

    suspend fun clear()
}
