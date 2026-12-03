package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import com.cris.meriagenda.widgets.TodayWidget
import com.cris.meriagenda.widgets.WidgetTheme
import com.cris.meriagenda.widgets.WidgetThemePreferences
import kotlinx.coroutines.launch

@Composable
fun WidgetThemeSelector() {

    val context =
        LocalContext.current.applicationContext

    val coroutineScope =
        rememberCoroutineScope()

    val themeFlow = remember(context) {

        WidgetThemePreferences.observeTheme(context)
    }

    val selectedTheme by themeFlow.collectAsState(
        initial = WidgetThemePreferences.getTheme(context)
    )

    val selectTheme: (WidgetTheme) -> Unit = { theme ->

        WidgetThemePreferences.setTheme(
            context,
            theme
        )

        coroutineScope.launch {

            TodayWidget().updateAll(context)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Personalizar widget",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = "Elige los colores de tu agenda.",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            WidgetTheme.entries.forEach { theme ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectTheme(theme)
                        }
                        .padding(vertical = 4.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = selectedTheme == theme,

                        onClick = {
                            selectTheme(theme)
                        }
                    )

                    Text(
                        text = theme.displayName,

                        modifier = Modifier.weight(1f),

                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(5.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    theme.backgroundColor,
                                    CircleShape
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    theme.selectedTabColor,
                                    CircleShape
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    theme.primaryColor,
                                    CircleShape
                                )
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Vista previa",
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        selectedTheme.backgroundColor,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {

                Column {

                    Text(
                        text = "Meri Agenda",
                        fontWeight = FontWeight.Bold,
                        color = selectedTheme.primaryColor,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                selectedTheme.selectedTabColor,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    ) {

                        Text(
                            text = "Hoy  ·  Próximas",
                            color = selectedTheme.primaryColor
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "□ Preparar sesión",
                        color = selectedTheme.urgentColor,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "   Colegio · 17:00",
                        color = selectedTheme.secondaryColor,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "□ Avanzar trabajo universitario",
                        color = selectedTheme.importantColor,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "   Universidad · 20:00",
                        color = selectedTheme.secondaryColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}