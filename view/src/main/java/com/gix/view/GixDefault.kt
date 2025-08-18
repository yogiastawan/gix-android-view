package com.gix.view

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

data class Colors(
    val colorPrimary: Color,
    val colorHolder: Color,
    val colorSecondary: Color,
    val colorContainer: Color
)

val darkColor = Colors(
    colorPrimary = Color(0x00, 0x9a, 0xae),
    colorHolder = Color(0x2a, 0x38, 0x35),
    colorSecondary = Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x20, 0x20, 0x20)
)

val lightColor = Colors(
    colorPrimary = Color(0x00, 0x7a, 0x8a),
    colorHolder = Color(0xba, 0xc9, 0xc2),
    colorSecondary = Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0xf0, 0xf0, 0xf0)
)

object GixDefault {

    val backgroundShape: Shape=RoundedCornerShape(8)

    @Composable
    fun colors(): Colors {
        return if (isSystemInDarkTheme()) darkColor else lightColor
    }
}
