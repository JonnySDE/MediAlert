package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class VerifyDoctorPasswordUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<Unit> =
        repository.verifyDoctorPassword(email.trim(), password)
}