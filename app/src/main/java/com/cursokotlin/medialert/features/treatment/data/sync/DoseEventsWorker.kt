package com.cursokotlin.medialert.features.treatment.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Android lo ejecuta cuando hay internet, aunque la app esté cerrada. */
@HiltWorker
class DoseEventsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val uploader: DoseEventsUploader,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = when (val result = uploader.upload()) {
        is AppResult.Success -> Result.success()
        // Sin red o error del servidor: se vuelve a intentar más tarde con el mismo id de evento
        is AppResult.Failure -> if (result.error == AppError.Network || result.error is AppError.Server) Result.retry() else Result.failure()
    }
}

/** Programa el envío de las respuestas pendientes en cuanto haya conexión. */
@Singleton
class DoseEventsScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun schedule() {
        val request = OneTimeWorkRequestBuilder<DoseEventsWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        // Si ya hay un envío pendiente, este se forma detrás para no perder respuestas
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "enviar_respuestas_tomas"
    }
}
