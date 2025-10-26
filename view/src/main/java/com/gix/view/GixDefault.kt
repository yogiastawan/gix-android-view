package com.gix.view

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

data class Colors(
    val colorPrimary: Color,
    val colorHolder: Color,
    val colorContainer: Color
)

val blueDarkColor = Colors(
    colorPrimary = Color(0x00, 0x9a, 0xae),
    colorHolder = Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x20, 0x20, 0x20)
)

val blueLightColor = Colors(
    colorPrimary = Color(0x00,0x7a,0x8a),
    colorHolder = Color(0xcb, 0xd7, 0xd3),
    colorContainer = Color(0xf0, 0xf0, 0xf0)
)

val greenDarkColor= Colors(
    colorPrimary = Color(0x0f,0xa0,0x97),
    colorHolder =      Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x20, 0x20, 0x20)
)

val greenLightColor= Colors(
    colorPrimary = Color(0x0a,0x84,0x7c),
    colorHolder = Color(0xcb, 0xd7, 0xd3),
    colorContainer = Color(0xf0, 0xf0, 0xf0)
)

val lemonDarkColor=Colors(
    colorPrimary = Color(0x0f,0xa0,0x61),
    colorHolder =      Color(0x2a, 0x38, 0x35),
    colorContainer = Color(0x20, 0x20, 0x20)
)

val lemonLightColor=Colors(
    colorPrimary = Color(0x0e,0x8b,0x84),
    colorHolder = Color(0xcb, 0xd7, 0xd3),
    colorContainer = Color(0xf0, 0xf0, 0xf0)
)

data class AmbientColor(val light: Colors, val dark: Colors)

val BlueAmbientColor = AmbientColor(blueLightColor, blueDarkColor)
val GreenAmbientColor = AmbientColor(greenLightColor, greenDarkColor)
val LemonAmbientColor = AmbientColor(lemonLightColor, lemonDarkColor)

object GixDefault {

    val backgroundShape: Shape = RoundedCornerShape(8)

    @Composable
    fun colors(): Colors {
        return if (isSystemInDarkTheme()) BlueAmbientColor.dark else
            BlueAmbientColor.light
    }

    @Composable
    fun colors(ambient: AmbientColor): Colors {
       return if (isSystemInDarkTheme()) ambient
                .dark else
            ambient.light
    }
}
