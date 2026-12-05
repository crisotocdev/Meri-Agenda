package com.cris.meriagenda.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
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
 * TEMA CLARO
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
 * TEMA OSCURO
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
 * TEMA PRINCIPAL DE MERI AGENDA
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
         * Desactivados por defecto.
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
         * TEMA OSCURO PERSONALIZADO
         */

        darkTheme -> DarkColorScheme

        /*
         * TEMA CLARO PERSONALIZADO
         */

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}