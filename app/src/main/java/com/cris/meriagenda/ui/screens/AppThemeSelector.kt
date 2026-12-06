package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.cris.meriagenda.ui.theme.AppTheme
import com.cris.meriagenda.ui.theme.AppAppearance
import com.cris.meriagenda.ui.theme.AppThemePreferences
import com.cris.meriagenda.ui.theme.getAppColorScheme

@Composable
fun AppThemeSelector() {

    val context = LocalContext.current.applicationContext

    val colors = MaterialTheme.colorScheme

    val settingsFlow = remember(context) {
        AppThemePreferences.observe(context)
    }

    val initialSettings = remember(context) {
        AppThemePreferences.read(context)
    }

    val settings by settingsFlow.collectAsState(
        initial = initialSettings
    )

    val systemDark = isSystemInDarkTheme()

    val isDark = when (settings.appearance) {

        AppAppearance.SYSTEM -> systemDark

        AppAppearance.LIGHT -> false

        AppAppearance.DARK -> true
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            1.dp,
            colors.outline.copy(alpha = 0.25f)
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            /*
             * ENCABEZADO
             */

            Text(
                text = "Apariencia de la aplicación",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Personaliza los colores de Meri Agenda.",

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.onSurfaceVariant
            )

            /*
             * MODO DE APARIENCIA
             */

            Text(
                text = "Modo de apariencia",

                style =
                    MaterialTheme.typography.titleMedium
            )

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                AppAppearance.entries.forEach { appearance ->

                    FilterChip(

                        selected =
                            settings.appearance == appearance,

                        onClick = {

                            AppThemePreferences.setAppearance(
                                context,
                                appearance
                            )
                        },

                        label = {

                            Text(appearance.displayName)
                        }
                    )
                }
            }

            HorizontalDivider()

            /*
             * SELECTOR DE PALETAS
             */

            Text(
                text = "Paleta de colores",

                style =
                    MaterialTheme.typography.titleMedium
            )

            Column(
                modifier = Modifier.selectableGroup(),

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                AppTheme.entries.forEach { theme ->

                    AppThemeOption(

                        theme = theme,

                        isDark = isDark,

                        selected =
                            settings.theme == theme,

                        onClick = {

                            AppThemePreferences.setTheme(
                                context,
                                theme
                            )
                        }
                    )
                }
            }

            HorizontalDivider()

            /*
             * RESTAURAR CONFIGURACIÓN
             */

            OutlinedButton(

                onClick = {

                    AppThemePreferences.reset(context)
                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp)

            ) {

                Text("Restaurar apariencia original")
            }

            Text(

                text = "Los cambios se aplican inmediatamente " +
                        "y no modifican la apariencia del widget.",

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.onSurfaceVariant
            )
        }
    }
}

/*
 * OPCIÓN INDIVIDUAL DE CADA PALETA
 */

@Composable
private fun AppThemeOption(
    theme: AppTheme,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val preview = remember(theme, isDark) {

        getAppColorScheme(
            appTheme = theme,
            darkTheme = isDark
        )
    }

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = if (selected) {

                colors.primaryContainer

            } else {

                colors.surface
            },

            contentColor = if (selected) {

                colors.onPrimaryContainer

            } else {

                colors.onSurface
            }
        ),

        border = BorderStroke(

            width = if (selected) 2.dp else 1.dp,

            color = if (selected) {

                colors.primary

            } else {

                colors.outline.copy(alpha = 0.25f)
            }
        )

    ) {

        Row(

            modifier = Modifier.padding(8.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            RadioButton(

                selected = selected,

                onClick = null
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = theme.displayName,

                    style =
                        MaterialTheme.typography.titleSmall,

                    fontWeight = if (selected) {

                        FontWeight.Bold

                    } else {

                        FontWeight.Medium
                    }
                )

                Text(

                    text = theme.description,

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                ThemeColorDot(preview.primary)

                ThemeColorDot(preview.primaryContainer)

                ThemeColorDot(preview.background)
            }
        }
    }
}

/*
 * MUESTRA DE COLOR
 */

@Composable
private fun ThemeColorDot(
    color: Color
) {

    Box(

        modifier = Modifier
            .size(18.dp)
            .background(
                color = color,
                shape = CircleShape
            )
    )
}