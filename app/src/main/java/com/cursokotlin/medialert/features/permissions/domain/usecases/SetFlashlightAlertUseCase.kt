package com.cursokotlin.medialert.features.permissions.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import javax.inject.Inject

class SetFlashlightAlertUseCase @Inject constructor(
    private val permissions: PermissionsRepository,
) {
    suspend operator fun invoke(enabled: Boolean): AppResult<Unit> =
        permissions.setFlashlightEnabled(enabled)
}