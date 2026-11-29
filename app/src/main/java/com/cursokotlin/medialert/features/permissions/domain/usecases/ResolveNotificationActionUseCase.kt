package com.cursokotlin.medialert.features.permissions.domain.usecases

import com.cursokotlin.medialert.features.permissions.domain.entities.NotificationAction
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import javax.inject.Inject

/** Decide si toca mostrar el diálogo del sistema o mandar al usuario a Ajustes. */
class ResolveNotificationActionUseCase @Inject constructor(
    private val permissions: PermissionsRepository,
) {
    suspend operator fun invoke(shouldShowRationale: Boolean): NotificationAction {
        // Antes de Android 13 no hay diálogo: si están apagadas, solo se activan en Ajustes
        if (!permissions.requiresRuntimeNotificationPermission()) return NotificationAction.OPEN_SETTINGS

        // Ya se pidió y Android no vuelve a preguntar = rechazo permanente
        if (permissions.wasNotificationPermissionRequested() && !shouldShowRationale) {
            return NotificationAction.OPEN_SETTINGS
        }
        permissions.markNotificationPermissionRequested()
        return NotificationAction.REQUEST_PERMISSION
    }
}