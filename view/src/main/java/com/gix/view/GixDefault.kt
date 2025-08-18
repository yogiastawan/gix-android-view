package com.gix.view

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class Colors(
    val colorPrimary: Color,
    val colorHolder: Color,
    val colorSecondary: Color,
    val colorContainer: Color
)

val darkColor = Colors(
    colorPrimary = Color(0x00, 0xa8, 0xae),
    colorHolder = Color(0x2a, 0x38, 0x35),
    colorSecondary = Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x20, 0x20, 0x20)
)

val lightColor = Colors(
    colorPrimary = Color(0x2a, 0x38, 0x35),
    colorHolder = Color(0x2a, 0x38, 0x35),
    colorSecondary = Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x2a, 0x38, 0x35)
)

object GixDefault {
    @Composable
    fun colors(): Colors {
        return if (isSystemInDarkTheme()) darkColor else lightColor
    }
}
