package com.cris.meriagenda.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/*
 * MERI AGENDA
 * Paletas de colores y modos de apariencia
 */

enum class AppTheme(
    val displayName: String,
    val description: String
) {

    LAVENDER(
        "Lavanda",
        "La identidad original de Meri Agenda"
    ),

    SAKURA(
        "Rosa Sakura",
        "Suave, delicado y romántico"
    ),

    SKY_BLUE(
        "Azul cielo",
        "Fresco, tranquilo y armonioso"
    ),

    MINT(
        "Verde menta",
        "Natural, ligero y relajante"
    ),

    PEACH(
        "Durazno",
        "Cálido, alegre y acogedor"
    ),

    NIGHT_VIOLET(
        "Violeta nocturno",
        "Elegante y sofisticado"
    )
}

/*
 * MODOS DE APARIENCIA
 */

enum class AppAppearance(
    val displayName: String
) {

    SYSTEM("Automático"),

    LIGHT("Claro"),

    DARK("Oscuro")
}

/*
 * ESTRUCTURA DE COLORES DE UNA PALETA
 */

private data class ThemeTones(
    val primary: Color,
    val primaryContainer: Color,
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val secondary: Color,
    val tertiary: Color
)

private data class PalettePair(
    val light: ThemeTones,
    val dark: ThemeTones
)

/*
 * FUNCIÓN AUXILIAR PARA DEFINIR COLORES
 */

private fun tones(
    primary: Long,
    primaryContainer: Long,
    background: Long,
    surface: Long,
    onSurface: Long,
    secondary: Long,
    tertiary: Long
): ThemeTones {

    return ThemeTones(
        primary = Color(primary),
        primaryContainer = Color(primaryContainer),
        background = Color(background),
        surface = Color(surface),
        onSurface = Color(onSurface),
        secondary = Color(secondary),
        tertiary = Color(tertiary)
    )
}

/*
 * PALETAS PERSONALIZADAS
 */

private val alternativePalettes = mapOf(

    /*
     * ROSA SAKURA
     */

    AppTheme.SAKURA to PalettePair(

        light = tones(
            primary = 0xFFA34370,
            primaryContainer = 0xFFF8CDE0,
            background = 0xFFFFF5F9,
            surface = 0xFFFFFBFD,
            onSurface = 0xFF402532,
            secondary = 0xFF82536A,
            tertiary = 0xFF845A92
        ),

        dark = tones(
            primary = 0xFFFFB0D3,
            primaryContainer = 0xFF66344F,
            background = 0xFF291C24,
            surface = 0xFF382832,
            onSurface = 0xFFF9E6EF,
            secondary = 0xFFD9B7C8,
            tertiary = 0xFFDCB6EA
        )
    ),

    /*
     * AZUL CIELO
     */

    AppTheme.SKY_BLUE to PalettePair(

        light = tones(
            primary = 0xFF38688E,
            primaryContainer = 0xFFD4E8FC,
            background = 0xFFF5FAFF,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF20364A,
            secondary = 0xFF536D83,
            tertiary = 0xFF526F9E
        ),

        dark = tones(
            primary = 0xFF9DCCF5,
            primaryContainer = 0xFF284C69,
            background = 0xFF19232D,
            surface = 0xFF253341,
            onSurface = 0xFFE1EDF8,
            secondary = 0xFFB7CBDE,
            tertiary = 0xFFB9C9F5
        )
    ),

    /*
     * VERDE MENTA
     */

    AppTheme.MINT to PalettePair(

        light = tones(
            primary = 0xFF367963,
            primaryContainer = 0xFFD1EDDE,
            background = 0xFFF4FCF7,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF233D32,
            secondary = 0xFF557466,
            tertiary = 0xFF486F79
        ),

        dark = tones(
            primary = 0xFF91D7BA,
            primaryContainer = 0xFF285444,
            background = 0xFF192822,
            surface = 0xFF25392F,
            onSurface = 0xFFE0F3E8,
            secondary = 0xFFB8D2C2,
            tertiary = 0xFFA9D1DC
        )
    ),

    /*
     * DURAZNO
     */

    AppTheme.PEACH to PalettePair(

        light = tones(
            primary = 0xFFA75E43,
            primaryContainer = 0xFFFFDAC7,
            background = 0xFFFFF8F2,
            surface = 0xFFFFFDFA,
            onSurface = 0xFF463129,
            secondary = 0xFF805D4C,
            tertiary = 0xFF896329
        ),

        dark = tones(
            primary = 0xFFFFB69A,
            primaryContainer = 0xFF693F31,
            background = 0xFF30221D,
            surface = 0xFF403029,
            onSurface = 0xFFF8E9DF,
            secondary = 0xFFD9BFB0,
            tertiary = 0xFFF2CC8F
        )
    ),

    /*
     * VIOLETA NOCTURNO
     */

    AppTheme.NIGHT_VIOLET to PalettePair(

        light = tones(
            primary = 0xFF51405F,
            primaryContainer = 0xFFE6DBF0,
            background = 0xFFF8F4FC,
            surface = 0xFFFFFBFF,
            onSurface = 0xFF302538,
            secondary = 0xFF70617F,
            tertiary = 0xFF795084
        ),

        dark = tones(
            primary = 0xFFC7A7F5,
            primaryContainer = 0xFF46335F,
            background = 0xFF17131F,
            surface = 0xFF241D30,
            onSurface = 0xFFEEE4FA,
            secondary = 0xFFBDB0CE,
            tertiary = 0xFFE0AFE8
        )
    )
)

/*
 * CONSTRUIR EL ESQUEMA MATERIAL 3
 */

internal fun alternativeColorScheme(
    appTheme: AppTheme,
    darkTheme: Boolean
): ColorScheme {

    val palette = alternativePalettes.getValue(appTheme)

    val current = if (darkTheme) {
        palette.dark
    } else {
        palette.light
    }

    val opposite = if (darkTheme) {
        palette.light
    } else {
        palette.dark
    }

    val baseScheme = if (darkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }

    val onAccent = if (darkTheme) {
        current.background
    } else {
        Color.White
    }

    val secondaryContainer = lerp(
        current.surface,
        current.secondary,
        0.18f
    )

    val tertiaryContainer = lerp(
        current.surface,
        current.tertiary,
        0.20f
    )

    return baseScheme.copy(

        primary = current.primary,

        onPrimary = onAccent,

        primaryContainer = current.primaryContainer,

        onPrimaryContainer = current.onSurface,

        secondary = current.secondary,

        onSecondary = onAccent,

        secondaryContainer = secondaryContainer,

        onSecondaryContainer = current.onSurface,

        tertiary = current.tertiary,

        onTertiary = onAccent,

        tertiaryContainer = tertiaryContainer,

        onTertiaryContainer = current.onSurface,

        background = current.background,

        onBackground = current.onSurface,

        surface = current.surface,

        onSurface = current.onSurface,

        surfaceVariant = lerp(
            current.surface,
            current.secondary,
            0.14f
        ),

        onSurfaceVariant = current.secondary,

        surfaceTint = current.primary,

        outline = current.secondary,

        outlineVariant = lerp(
            current.surface,
            current.secondary,
            0.35f
        ),

        inverseSurface = current.onSurface,

        inverseOnSurface = current.background,

        inversePrimary = opposite.primary,

        surfaceDim = if (darkTheme) {

            current.background

        } else {

            lerp(
                current.surface,
                current.onSurface,
                0.13f
            )
        },

        surfaceBright = if (darkTheme) {

            lerp(
                current.surface,
                current.onSurface,
                0.12f
            )

        } else {

            current.surface
        },

        surfaceContainerLowest =
            current.background,

        surfaceContainerLow =
            lerp(
                current.surface,
                current.onSurface,
                0.03f
            ),

        surfaceContainer =
            lerp(
                current.surface,
                current.onSurface,
                0.06f
            ),

        surfaceContainerHigh =
            lerp(
                current.surface,
                current.onSurface,
                0.09f
            ),

        surfaceContainerHighest =
            lerp(
                current.surface,
                current.onSurface,
                0.12f
            ),

        error = if (darkTheme) {
            MeriDarkError
        } else {
            MeriLightError
        },

        onError = if (darkTheme) {
            MeriDarkOnError
        } else {
            MeriLightOnError
        }
    )
}