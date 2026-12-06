package com.cris.meriagenda.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cris.meriagenda.notifications.NotificationHelper
import com.cris.meriagenda.ui.theme.MeriSuccess
import com.cris.meriagenda.ui.theme.MeriDarkSuccess
import com.cris.meriagenda.ui.theme.MeriWarning
import com.cris.meriagenda.ui.theme.MeriDarkWarning

/*
 * MERI AGENDA
 * Pantalla de configuración y personalización
 */

@Composable
fun SettingsScreen() {

    val context = LocalContext.current

    val colors = MaterialTheme.colorScheme

    /*
     * PERMISO DE NOTIFICACIONES
     */

    fun checkNotificationPermission(): Boolean {

        val runtimePermissionGranted =

            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU
            ) {

                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

            } else {

                true
            }

        return runtimePermissionGranted &&
                NotificationManagerCompat
                    .from(context)
                    .areNotificationsEnabled()
    }

    var hasNotificationPermission by remember {

        mutableStateOf(
            checkNotificationPermission()
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) {

            hasNotificationPermission =
                checkNotificationPermission()
        }

    /*
     * ABRIR CONFIGURACIÓN DE NOTIFICACIONES DE ANDROID
     */

    val notificationSettingsLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.StartActivityForResult()
        ) {

            hasNotificationPermission =
                checkNotificationPermission()
        }

    fun openNotificationSettings() {

        val intent = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {

            Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).apply {

                putExtra(
                    Settings.EXTRA_APP_PACKAGE,
                    context.packageName
                )
            }

        } else {

            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            ).apply {

                data = Uri.parse(
                    "package:${context.packageName}"
                )
            }
        }

        notificationSettingsLauncher.launch(intent)
    }

    /*
     * PERMISO DE ALARMAS EXACTAS
     */

    fun checkExactAlarmPermission(): Boolean {

        if (
            Build.VERSION.SDK_INT <
            Build.VERSION_CODES.S
        ) {

            return true
        }

        val alarmManager =
            context.getSystemService(
                AlarmManager::class.java
            )

        return alarmManager
            .canScheduleExactAlarms()
    }

    var hasExactAlarmPermission by remember {

        mutableStateOf(
            checkExactAlarmPermission()
        )
    }

    val exactAlarmLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.StartActivityForResult()
        ) {

            hasExactAlarmPermission =
                checkExactAlarmPermission()
        }

    /*
     * INTERFAZ PRINCIPAL
     */

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(
                rememberScrollState()
            )
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        /*
         * ENCABEZADO
         */

        Column(

            verticalArrangement =
                Arrangement.spacedBy(4.dp)

        ) {

            Text(

                text = "Ajustes",

                style =
                    MaterialTheme.typography.headlineLarge,

                color = colors.onBackground
            )

            Text(

                text = "Haz que Meri Agenda sea tuya.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color = colors.onSurfaceVariant
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        /*
         * PERSONALIZACIÓN
         */

        SettingsSectionTitle(
            title = "Personalización",

            description =
                "Elige los colores y la apariencia que más te gusten."
        )

        /*
         * APARIENCIA DE TODA LA APLICACIÓN
         */

        AppThemeSelector()

        /*
         * APARIENCIA INDEPENDIENTE DEL WIDGET
         */

        SettingsSectionCard(

            title = "Apariencia del widget",

            description =
                "Personaliza tu agenda de la pantalla de inicio " +
                        "sin modificar los colores de la aplicación."

        ) {

            WidgetThemeSelector()
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        HorizontalDivider(

            color =
                colors.outline.copy(alpha = 0.2f)
        )

        /*
         * NOTIFICACIONES Y PERMISOS
         */

        SettingsSectionTitle(

            title = "Notificaciones y permisos",

            description =
                "Configura los avisos de tus tareas y compromisos."
        )

        /*
         * TARJETA DE NOTIFICACIONES
         */

        SettingsSectionCard(

            title = "Notificaciones",

            description =
                "Recibe avisos de tus tareas del colegio " +
                        "y la universidad."

        ) {

            SettingsPermissionStatus(

                enabled = hasNotificationPermission,

                enabledText =
                    "Notificaciones activadas",

                disabledText =
                    "Notificaciones desactivadas"
            )

            if (!hasNotificationPermission) {

                Button(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    onClick = {

                        if (
                            Build.VERSION.SDK_INT >=
                            Build.VERSION_CODES.TIRAMISU &&

                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {

                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )

                        } else {

                            openNotificationSettings()
                        }
                    }

                ) {

                    Text("Activar notificaciones")
                }

                OutlinedButton(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    onClick = {

                        openNotificationSettings()
                    }

                ) {

                    Text("Abrir ajustes de Android")
                }

            } else {

                OutlinedButton(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    onClick = {

                        NotificationHelper
                            .showTestNotification(context)
                    }

                ) {

                    Text("Probar notificación")
                }
            }
        }

        /*
         * TARJETA DE ALARMAS EXACTAS
         */

        SettingsSectionCard(

            title = "Alarmas y recordatorios",

            description =
                "Permite que Meri Agenda te avise a la hora " +
                        "exacta de cada tarea."

        ) {

            SettingsPermissionStatus(

                enabled = hasExactAlarmPermission,

                enabledText =
                    "Recordatorios exactos activados",

                disabledText =
                    "Falta permitir alarmas exactas"
            )

            if (!hasExactAlarmPermission) {

                Button(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    onClick = {

                        if (
                            Build.VERSION.SDK_INT >=
                            Build.VERSION_CODES.S
                        ) {

                            val intent = Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                            ).apply {

                                data = Uri.parse(
                                    "package:${context.packageName}"
                                )
                            }

                            exactAlarmLauncher.launch(intent)
                        }
                    }

                ) {

                    Text(
                        "Permitir alarmas y recordatorios"
                    )
                }

            } else {

                Text(

                    text =
                        "Meri Agenda tiene permiso para programar " +
                                "recordatorios a una hora específica.",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = colors.onSurfaceVariant
                )
            }
        }

        /*
         * IDENTIDAD DE MERI AGENDA
         */

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        HorizontalDivider(

            color =
                colors.outline.copy(alpha = 0.2f)
        )

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(6.dp)

        ) {

            Text(

                text = "🌷",

                style =
                    MaterialTheme.typography.displaySmall
            )

            Text(

                text = "Meri Agenda",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                color = colors.primary
            )

            Text(

                text = "Cada pequeño avance cuenta.",

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.onSurfaceVariant,

                textAlign = TextAlign.Center
            )

            Text(

                text = "Hecha con amor para Meri ♡",

                style =
                    MaterialTheme.typography.labelMedium,

                color = colors.primary,

                textAlign = TextAlign.Center
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )
    }
}

/*
 * ENCABEZADO REUTILIZABLE DE SECCIÓN
 */

@Composable
private fun SettingsSectionTitle(
    title: String,
    description: String
) {

    val colors = MaterialTheme.colorScheme

    Column(

        verticalArrangement =
            Arrangement.spacedBy(4.dp)

    ) {

        Text(

            text = title,

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight = FontWeight.SemiBold,

            color = colors.onBackground
        )

        Text(

            text = description,

            style =
                MaterialTheme.typography.bodySmall,

            color = colors.onSurfaceVariant
        )
    }
}

/*
 * TARJETA REUTILIZABLE DE CONFIGURACIÓN
 */

@Composable
private fun SettingsSectionCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(

            containerColor = colors.surface,

            contentColor = colors.onSurface
        ),

        border = BorderStroke(

            width = 1.dp,

            color = colors.outline.copy(alpha = 0.25f)
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Text(

                text = title,

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.SemiBold
            )

            Text(

                text = description,

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.onSurfaceVariant
            )

            HorizontalDivider(

                color =
                    colors.outline.copy(alpha = 0.15f)
            )

            content()
        }
    }
}

/*
 * INDICADOR DE ESTADO DE LOS PERMISOS
 */

@Composable
private fun SettingsPermissionStatus(
    enabled: Boolean,
    enabledText: String,
    disabledText: String
) {

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    val successColor = if (isDark) {

        MeriDarkSuccess

    } else {

        MeriSuccess
    }

    val warningColor = if (isDark) {

        MeriDarkWarning

    } else {

        MeriWarning
    }

    val statusColor = if (enabled) {

        successColor

    } else {

        warningColor
    }

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(10.dp)

    ) {

        Text(

            text = if (enabled) {
                "✓"
            } else {
                "⚠"
            },

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight = FontWeight.Bold,

            color = statusColor
        )

        Text(

            text = if (enabled) {
                enabledText
            } else {
                disabledText
            },

            style =
                MaterialTheme.typography.labelLarge,

            color = statusColor,

            modifier = Modifier.weight(1f)
        )
    }
}