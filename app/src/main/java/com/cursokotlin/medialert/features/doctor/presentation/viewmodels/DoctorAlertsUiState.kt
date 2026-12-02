package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert

enum class AlertFilterTab {
    UNREAD,
    ALL,
}

enum class AlertTimeGroup(val label: String) {
    TODAY("HOY"),
    THIS_WEEK("ESTA SEMANA"),
    OLDER("ANTERIORES"),
}

data class DoctorAlertsUiState(
    val alerts: List<DoctorAlert> = emptyList(),
    val selectedTab: AlertFilterTab = AlertFilterTab.UNREAD,
    val isLoading: Boolean = true,
    val markingAlertId: String? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val sessionExpired: Boolean = false,
) {
    val unreadCount: Int
        get() = alerts.count { it.isUnread }

    val visibleAlerts: List<DoctorAlert>
        get() = when (selectedTab) {
            AlertFilterTab.UNREAD -> alerts.filter { it.isUnread }
            AlertFilterTab.ALL -> alerts
        }
}