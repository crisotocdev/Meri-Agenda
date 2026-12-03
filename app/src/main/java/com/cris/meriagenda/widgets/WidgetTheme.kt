package com.cris.meriagenda.widgets

import androidx.compose.ui.graphics.Color

enum class WidgetTheme(
    val displayName: String,
    val backgroundColor: Color,
    val primaryColor: Color,
    val secondaryColor: Color,
    val selectedTabColor: Color,
    val unselectedTabColor: Color,
    val importantColor: Color,
    val urgentColor: Color
) {

    LAVENDER(
        displayName = "Lavanda",
        backgroundColor = Color(0xFFF3EAFB),
        primaryColor = Color(0xFF654C91),
        secondaryColor = Color(0xFF625B71),
        selectedTabColor = Color(0xFFDCCCF2),
        unselectedTabColor = Color(0xFFEAE1F4),
        importantColor = Color(0xFF8D4680),
        urgentColor = Color(0xFFB3261E)
    ),

    PINK(
        displayName = "Rosado pastel",
        backgroundColor = Color(0xFFFCE7EF),
        primaryColor = Color(0xFF913F65),
        secondaryColor = Color(0xFF785063),
        selectedTabColor = Color(0xFFF6C7DA),
        unselectedTabColor = Color(0xFFF8DCE7),
        importantColor = Color(0xFF933B85),
        urgentColor = Color(0xFFB3261E)
    ),

    BLUE(
        displayName = "Celeste pastel",
        backgroundColor = Color(0xFFE4F1FC),
        primaryColor = Color(0xFF315D83),
        secondaryColor = Color(0xFF48657D),
        selectedTabColor = Color(0xFFC5DFF5),
        unselectedTabColor = Color(0xFFD6E8F8),
        importantColor = Color(0xFF75468F),
        urgentColor = Color(0xFFB3261E)
    ),

    DARK(
        displayName = "Modo oscuro",
        backgroundColor = Color(0xFF302A39),
        primaryColor = Color(0xFFE4D3F6),
        secondaryColor = Color(0xFFC6BBD5),
        selectedTabColor = Color(0xFF51435F),
        unselectedTabColor = Color(0xFF40364C),
        importantColor = Color(0xFFF0A9DC),
        urgentColor = Color(0xFFFFA8A3)
    )
}