package com.cursokotlin.medialert.features.permissions.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import javax.inject.Inject

/** Cómo avisa el celular al sonar una toma: vibración y linterna. Se muestran en Mi perfil. */
data class AlertPreferences(val vibration: Boolean, val flashlight: Boolean)

class GetAlertPreferencesUseCase @Inject constructor(
    private val permissions: PermissionsRepository,
) {
    suspend operator fun invoke() = AlertPreferences(
        vibration = permissions.isVibrationEnabled(),
        flashlight = permissions.isFlashlightEnabled(),
    )
}

/** Se guarda primero en el celular; si falla la sincronización con la cuenta, la preferencia se conserva. */
class SetVibrationAlertUseCase @Inject constructor(
    private val permissions: PermissionsRepository,
) {
    suspend operator fun invoke(enabled: Boolean): AppResult<Unit> = permissions.setVibrationEnabled(enabled)
}
