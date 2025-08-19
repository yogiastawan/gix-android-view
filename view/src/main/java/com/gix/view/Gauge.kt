package com.gix.view

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin


@Composable
fun Gauge(
    modifier: Modifier,
    label: String,
    unit: String,
    value: Float = 0f,
    minValue: Float = 0f,
    maxValue: Float = 100f,
    color: Color = GixDefault.colors().colorPrimary,
    colorTrack: Color = GixDefault.colors().colorHolder,
    colorBackground: Color = GixDefault.colors().colorContainer,
    digitNumber: Byte = 1,
    backgroundShape: Shape = GixDefault.backgroundShape
) {
    val density = LocalDensity.current

    var sizePx by remember { mutableFloatStateOf(0f) }

    var heighTotal by remember { mutableFloatStateOf(0f) }

    val currentValue = remember(value, minValue, maxValue) {
        if (value > maxValue) {
            maxValue
        } else if (value < minValue) {
            minValue
        } else {
            value
        }
    }

    val thick = remember(sizePx) {
        val sizeDp = with(density) { sizePx.toDp() }
        sizeDp * 9 / 300
    }

    val sideLength = remember(sizePx) {
        val sizePx = with(density) {
            val dp = sizePx.toDp() * 3 / 20
            dp.toPx()
        }
        sizePx
    }

    val sizeDraw = remember(sizePx) {
        val size = with(density) { sizePx - thick.toPx() }
        size
    }

    val centerTrackFromCenter = remember(thick, sizeDraw) {
        val far = with(density) { (sizeDraw + thick.toPx()) / 2 }
        far
    }

    val arrowPointAngleTarget = remember(value, minValue, maxValue) {
        val arrowPointAngled =
            ((45f * maxValue) + (225f * currentValue) - (360f * minValue)) / (maxValue - minValue)
        Math.toRadians((arrowPointAngled).toDouble()).toFloat()
    }

    val arrowRotateAngleTarget = remember(value, minValue, maxValue) {
        ((225f * maxValue) + (225f * currentValue) - (450f * minValue)) / (maxValue - minValue)
    }

    val trackBarAngleTarget = remember(value, minValue, maxValue) {
        225 * (currentValue - minValue) / (maxValue - minValue)
    }

    val arrowPointAngle by animateFloatAsState(
        targetValue = arrowPointAngleTarget,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "arrowPointAngle"
    )

    val arrowRotateAngle by animateFloatAsState(
        targetValue = arrowRotateAngleTarget,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "arrowRotateAngle"
    )

    val trackBarAngle by animateFloatAsState(
        targetValue = trackBarAngleTarget,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "trackBarAngle"
    )

    val labelTextMeasurer = rememberTextMeasurer()
    val unitTextMeasurer = rememberTextMeasurer()
    val valueTextMeasure = rememberTextMeasurer()

    Layout(
        modifier = Modifier
            .background(
                colorBackground, shape
                = backgroundShape
            )
            .then(modifier),
        content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        onDrawBehind {
                            drawArc(
                                color = colorTrack,
                                startAngle = 135f,
                                sweepAngle = 225f,
                                topLeft = Offset(
                                    thick.toPx() / 2,
                                    thick.toPx() / 2
                                ),
                                size = Size(sizeDraw, sizeDraw),
                                style = Stroke(
                                    width = thick.toPx(),
                                    cap = StrokeCap.Round
                                ),
                                useCenter = false
                            )

                            // draw text unit
                            val textUnitLayoutResult = unitTextMeasurer.measure(
                                text = AnnotatedString(unit),
                                style = TextStyle(
                                    color = color,
                                    fontSize = 36.sp * sizePx / 300.dp.toPx(),
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            drawText(
                                textUnitLayoutResult,
                                topLeft = Offset
                                    (
                                    (sizePx - textUnitLayoutResult.size.width)
                                            / 2, 150 * sizePx / 300.dp.toPx()
                                )
                            )

                            //draw text label
                            val textLabelLayoutResult =
                                labelTextMeasurer.measure(
                                    text = AnnotatedString(label),
                                    style = TextStyle(
                                        color = color,
                                        fontSize = 48.sp * sizePx / 300.dp
                                            .toPx(),
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                            drawText(
                                textLabelLayoutResult,
                                topLeft = Offset(
                                    (sizePx - textLabelLayoutResult.size.width) / 2,
                                    (sizePx / 2) - textLabelLayoutResult.size
                                        .height
                                )
                            )
                        }
                    }

                    // change often
                    .drawBehind {
                        drawArc(
                            color = color,
                            startAngle = 135f,
                            sweepAngle = trackBarAngle,
                            topLeft = Offset(
                                thick.toPx() / 2,
                                thick.toPx() / 2
                            ),
                            size = Size(sizeDraw, sizeDraw),
                            style = Stroke(
                                thick.toPx(),
                                cap = StrokeCap.Round
                            ),
                            useCenter = false
                        )
                        drawPath(
                            triangleArrow(
                                sideLength = sideLength,
                                top = Offset(
                                    centerTrackFromCenter - (centerTrackFromCenter * sin(
                                        arrowPointAngle
                                    )),
                                    centerTrackFromCenter + (centerTrackFromCenter * cos(
                                        arrowPointAngle
                                    ))
                                ),
                                rotateAnglePoint = arrowRotateAngle
                            ), color
                        )

                        // text value draw text

                        val textValueLayoutResult = valueTextMeasure.measure(
                            text = AnnotatedString(
                                String.format(
                                    "%.${digitNumber}f".format
                                        (currentValue)
                                )
                            ),
                            style = TextStyle(
                                color = color,
                                fontWeight = FontWeight.Bold,
                                fontSize = 84.sp * sizePx / 300.dp.toPx()
                            )
                        )

                        drawText(
                            textValueLayoutResult, topLeft = Offset(
                                sizePx - textValueLayoutResult.size.width,
                                heighTotal - textValueLayoutResult.firstBaseline
                            )
                        )


                    },
                content = {
                })
        }
    ) { measurables, constraints ->

        val fallbackPx = 120.dp.roundToPx()

        val maxWidth =
            if (constraints.hasBoundedWidth) constraints.maxWidth else fallbackPx
        val maxHeight =
            if (constraints.hasBoundedHeight) constraints.maxHeight else fallbackPx

        val side = min(maxWidth, maxHeight).coerceAtLeast(0)

        sizePx = side.toFloat()

        val height =
            (side / 2) + ((side / 2) * cos(Math.toRadians(45.0))).toFloat()
        heighTotal = height

        val box =
            measurables.first().measure(
                Constraints.fixed(
                    side,
                    5 + height.toInt()
                )
            )
        layout(
            box.width,
            box.height
        ) {
            box.place(0, 0)
        }
    }
}

@Preview(
    showBackground = true,
    apiLevel = 35,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light"
)
@Composable
fun PreviewDark() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(3.dp)
            .background(
                GixDefault.colors()
                    .colorContainer
            )
    ) {
        var value by remember { mutableFloatStateOf(0f) }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Temp",
                unit = "C",
                value = value
            )

            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Load",
                unit = "%",
                value = value,
                digitNumber = 0
            )

            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Level",
                unit = "feet",
                value = value,
                digitNumber = 2
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Button(onClick = {
                value += 1f
            }) {
                Text("+")
            }

            Button(onClick = {
                value -= 10f
            }) {
                Text("-")
            }
        }

    }


}

@Preview(
    showBackground = true,
    apiLevel = 35,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark"
)
@Composable
fun PreviewLight() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(3.dp)
            .background(
                GixDefault.colors()
                    .colorContainer
            )
    ) {
        var value by remember { mutableFloatStateOf(0f) }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Temp",
                unit = "C",
                value = value
            )

            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Load",
                unit = "%",
                value = value,
                digitNumber = 0
            )

            Gauge(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Level",
                unit = "feet",
                value = value,
                digitNumber = 2
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Button(onClick = {
                value += 1f
            }) {
                Text("+")
            }

            Button(onClick = {
                value -= 10f
            }) {
                Text("-")
            }
        }

    }


}


