package com.cursokotlin.medialert.features.treatment.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.InkMuted

enum class PatientTab(val label: String, @DrawableRes val icon: Int) {
    TODAY("Hoy", R.drawable.ic_alarm_clock),
    PRESCRIPTIONS("Recetas", R.drawable.ic_prescription),
    DOCTORS("Médicos", R.drawable.ic_stethoscope),
    HISTORY("Historial", R.drawable.ic_history),
}

/** Barra de abajo del paciente, con el mismo estilo que la del médico. */
@Composable
fun PatientBottomBar(
    selected: PatientTab,
    onTabClick: (PatientTab) -> Unit,
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp,
    ) {
        PatientTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { if (tab != selected) onTabClick(tab) },
                icon = {
                    Icon(
                        painter = painterResource(tab.icon),
                        contentDescription = tab.label,
                        modifier = Modifier.size(22.dp),
                    )
                },
                label = { Text(tab.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Blue600,
                    selectedTextColor = Blue600,
                    indicatorColor = BlueSoft,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted,
                ),
            )
        }
    }
}
