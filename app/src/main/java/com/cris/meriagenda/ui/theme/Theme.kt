package com.cris.meriagenda.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/*
 * MERI AGENDA
 * Sistema de temas de la aplicación
 */

/*
 * LAVANDA - TEMA CLARO ORIGINAL
 */

private val LightColorScheme = lightColorScheme(

    primary = MeriLightPrimary,
    onPrimary = MeriLightOnPrimary,

    secondary = MeriLightSecondary,
    onSecondary = MeriLightOnSecondary,

    tertiary = MeriLightTertiary,
    onTertiary = MeriLightOnTertiary,

    background = MeriLightBackground,
    onBackground = MeriLightOnBackground,

    surface = MeriLightSurface,
    onSurface = MeriLightOnSurface,

    surfaceVariant = MeriLightSurfaceVariant,
    onSurfaceVariant = MeriLightOnSurfaceVariant,

    primaryContainer = MeriLightPrimaryContainer,
    onPrimaryContainer = MeriLightOnPrimaryContainer,

    secondaryContainer = MeriLightSecondaryContainer,
    onSecondaryContainer = MeriLightOnSecondaryContainer,

    tertiaryContainer = MeriLightTertiaryContainer,
    onTertiaryContainer = MeriLightOnTertiaryContainer,

    outline = MeriLightOutline,

    error = MeriLightError,
    onError = MeriLightOnError
)

/*
 * LAVANDA - TEMA OSCURO ORIGINAL
 */

private val DarkColorScheme = darkColorScheme(

    primary = MeriDarkPrimary,
    onPrimary = MeriDarkOnPrimary,

    secondary = MeriDarkSecondary,
    onSecondary = MeriDarkOnSecondary,

    tertiary = MeriDarkTertiary,
    onTertiary = MeriDarkOnTertiary,

    background = MeriDarkBackground,
    onBackground = MeriDarkOnBackground,

    surface = MeriDarkSurface,
    onSurface = MeriDarkOnSurface,

    surfaceVariant = MeriDarkSurfaceVariant,
    onSurfaceVariant = MeriDarkOnSurfaceVariant,

    primaryContainer = MeriDarkPrimaryContainer,
    onPrimaryContainer = MeriDarkOnPrimaryContainer,

    secondaryContainer = MeriDarkSecondaryContainer,
    onSecondaryContainer = MeriDarkOnSecondaryContainer,

    tertiaryContainer = MeriDarkTertiaryContainer,
    onTertiaryContainer = MeriDarkOnTertiaryContainer,

    outline = MeriDarkOutline,

    error = MeriDarkError,
    onError = MeriDarkOnError
)

/*
 * OBTENER LA PALETA SELECCIONADA
 */

fun getAppColorScheme(
    appTheme: AppTheme,
    darkTheme: Boolean
): ColorScheme {

    return when (appTheme) {

        AppTheme.LAVENDER -> {

            if (darkTheme) {

                DarkColorScheme

            } else {

                LightColorScheme
            }
        }

        else -> {

            alternativeColorScheme(
                appTheme = appTheme,
                darkTheme = darkTheme
            )
        }
    }
}

/*
 * TEMA ORIGINAL
 *
 * Conservamos esta función para mantener
 * la compatibilidad con el código existente.
 */

@Composable
fun MeriAgendaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = when {

        /*
         * COLORES DINÁMICOS DE ANDROID
         */

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {

                dynamicDarkColorScheme(context)

            } else {

                dynamicLightColorScheme(context)
            }
        }

        /*
         * PALETA LAVANDA ORIGINAL
         */

        else -> {

            getAppColorScheme(
                appTheme = AppTheme.LAVENDER,
                darkTheme = darkTheme
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/*
 * NUEVO TEMA PERSONALIZABLE
 *
 * Permite seleccionar la paleta y el modo
 * de apariencia de manera independiente.
 */

@Composable
fun MeriAgendaTheme(
    appTheme: AppTheme,
    appearance: AppAppearance = AppAppearance.SYSTEM,
    content: @Composable () -> Unit
) {

    val systemDarkTheme = isSystemInDarkTheme()

    val darkTheme = when (appearance) {

        AppAppearance.SYSTEM -> systemDarkTheme

        AppAppearance.LIGHT -> false

        AppAppearance.DARK -> true
    }

    val colorScheme = getAppColorScheme(
        appTheme = appTheme,
        darkTheme = darkTheme
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}