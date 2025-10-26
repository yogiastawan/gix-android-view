package com.gix.view

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

fun triangleArrow(
    sideLength: Float,
    top: Offset,
    rotateAnglePoint: Float = 0f // degree
): Path {
    val height = (sqrt(3f) / 2f) * sideLength
    val halfSide = sideLength / 2f

    val points = listOf(
        Offset(0f, 0f),                  // top
        Offset(-halfSide, height),       // bottom left
        Offset(halfSide, height)         // bottom right
    )


    val rad = Math.toRadians(rotateAnglePoint.toDouble()).toFloat()


    val rotatedPoints = points.map { p ->
        val x = p.x * cos(rad) - p.y * sin(rad)
        val y = p.x * sin(rad) + p.y * cos(rad)
        Offset(top.x + x, top.y + y)
    }

    return Path().apply {
        moveTo(rotatedPoints[0].x, rotatedPoints[0].y)
        lineTo(rotatedPoints[1].x, rotatedPoints[1].y)
        lineTo(rotatedPoints[2].x, rotatedPoints[2].y)
        close()
    }
}
