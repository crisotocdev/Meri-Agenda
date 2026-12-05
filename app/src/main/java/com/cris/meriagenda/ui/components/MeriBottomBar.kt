package com.cris.meriagenda.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.R

/*
 * DESTINOS DE NAVEGACIÓN
 */

private data class NavigationDestination(
    val route: String,
    val label: String,
    val icon: Int
)

private val navigationDestinations = listOf(

    NavigationDestination(
        route = "today",
        label = "Hoy",
        icon = R.drawable.ic_nav_home
    ),

    NavigationDestination(
        route = "tasks",
        label = "Tareas",
        icon = R.drawable.ic_nav_tasks
    ),

    NavigationDestination(
        route = "calendar",
        label = "Calendario",
        icon = R.drawable.ic_nav_calendar
    ),

    NavigationDestination(
        route = "settings",
        label = "Ajustes",
        icon = R.drawable.ic_nav_settings
    )
)

/*
 * BARRA DE NAVEGACIÓN DE MERI AGENDA
 */

@Composable
fun MeriBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    NavigationBar(
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        tonalElevation = 0.dp
    ) {

        navigationDestinations.forEach { destination ->

            val isSelected =
                currentRoute == destination.route

            NavigationBarItem(

                selected = isSelected,

                onClick = {

                    if (!isSelected) {

                        onNavigate(destination.route)
                    }
                },

                icon = {

                    Icon(
                        painter = painterResource(
                            id = destination.icon
                        ),

                        contentDescription = null,

                        modifier = Modifier.size(24.dp)
                    )
                },

                label = {

                    Text(
                        text = destination.label,

                        style =
                            MaterialTheme.typography.labelSmall,

                        fontWeight = if (isSelected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },

                        maxLines = 1
                    )
                },

                alwaysShowLabel = true,

                colors = NavigationBarItemDefaults.colors(

                    selectedIconColor =
                        colors.primary,

                    selectedTextColor =
                        colors.primary,

                    indicatorColor =
                        colors.primaryContainer,

                    unselectedIconColor =
                        colors.onSurfaceVariant,

                    unselectedTextColor =
                        colors.onSurfaceVariant
                )
            )
        }
    }
}