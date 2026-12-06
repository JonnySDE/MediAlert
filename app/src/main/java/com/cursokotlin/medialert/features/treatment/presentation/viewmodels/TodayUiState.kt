package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import com.cursokotlin.medialert.features.treatment.presentation.models.DoseItemUi
import com.cursokotlin.medialert.features.treatment.presentation.models.NextDoseUi

data class TodayUiState(
    /** Primer nombre para el saludo "Hola, Ana". Vacío si no se guardó. */
    val userName: String = "",
    val dateLabel: String = "",
    val doses: List<DoseItemUi> = emptyList(),
    val nextDose: NextDoseUi? = null,
    val takenCount: Int = 0,
    val totalCount: Int = 0,
    /** true mientras se pide a la API la información más reciente. */
    val isSyncing: Boolean = true,
    val syncError: String? = null,
    /** Código que se muestra en el estado de error, por ejemplo SIN_CONEXION. */
    val syncErrorCode: String? = null,
    val isOffline: Boolean = false,
    /** Mensaje corto para el Snackbar, por ejemplo si no se pudo responder una toma. */
    val message: String? = null,
    val sessionExpired: Boolean = false,
) {
    /** Primera carga: todavía no hay nada guardado que mostrar. */
    val showLoading: Boolean get() = isSyncing && doses.isEmpty()

    /** Falló la sincronización y no hay datos guardados. */
    val showError: Boolean get() = !isSyncing && syncError != null && doses.isEmpty()

    /** Se sincronizó bien, pero hoy no hay tomas. */
    val showEmpty: Boolean get() = !isSyncing && syncError == null && doses.isEmpty()

    /** Falló la sincronización, pero se muestran las tomas guardadas en el celular. */
    val showOfflineBanner: Boolean get() = syncError != null && doses.isNotEmpty()
}
