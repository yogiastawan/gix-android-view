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
import kotlin.math.max
import kotlin.math.min

@Composable
fun CircularStepBar(
    modifier: Modifier,
    label: String,
    unit: String,
    value: Float = 0f,
    minValue: Float = 0f,
    maxValue: Float = 100f,
    stepNumber: Int = 20,
    stepSpace: Float = 1.5f,
    color: Color = GixDefault.colors().colorPrimary,
    colorTrack: Color = GixDefault.colors().colorHolder,
    colorBackground: Color = GixDefault.colors().colorContainer,
    digitNumber: Byte = 1,
    backgroundShape: Shape = GixDefault.backgroundShape
) {

    val density = LocalDensity.current

    var sizePx by remember { mutableFloatStateOf(0f) }
    val sizeDP = remember(sizePx) {
        val a = with(density) { sizePx.toDp() }
        a.value
    }

    val thickOuter = remember(sizeDP) { 3 * sizeDP / 100 }

    val outer = 9 * sizeDP / 100

    val deltaAngle = remember(stepNumber) {
        val st = if (stepNumber > 120) {
            120
        } else stepNumber
        360f / st
    }

    val stepSp = remember(stepSpace) {
        stepSpace * 2
    }

    val sweepAngle = remember(deltaAngle, stepSp) {
        max(0f, deltaAngle - stepSp)
    }


    val thickStep = remember(sizePx) {
        3 * sizeDP / 10
    }

    val innerStep = remember(sizePx) {
        outer + (thickStep / 2)
    }

    val sizeStepDraw = remember(sizePx) {
        sizePx - (2 * innerStep)
    }

    val labelTextMeasure = rememberTextMeasurer()
    val unitTextMeasure = rememberTextMeasurer()
    val valueTextMeasurer = rememberTextMeasurer()

    val currentValue = remember(value, minValue, maxValue) {
        val cv = if (value < minValue) {
            minValue
        } else if (value > maxValue) {
            maxValue
        } else {
            value
        }
        cv
    }


    val progressTarget = remember(currentValue) {
        (currentValue - minValue) / (maxValue - minValue)
    }

    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "degreeValue"
    )

    Layout(
        modifier = Modifier
            .background(
                color = colorBackground,
                shape = backgroundShape
            )
            .then(modifier),
        content = {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        onDrawBehind {

                            val labelResultText = labelTextMeasure.measure(
                                text = label,
                                style = TextStyle(
                                    fontSize = 4.sp * sizeDP / 50,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            val unitResultText = unitTextMeasure.measure(
                                text = unit,
                                style = TextStyle(
                                    fontSize = 4.sp * sizeDP / 50,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            drawCircle(
                                color = color, radius =
                                    (sizePx - thickOuter) / 2,
                                style = Stroke(thickOuter)
                            )

                            repeat(stepNumber) { i ->
                                drawArc(
                                    color = colorTrack,
                                    startAngle = stepSp - 90f + (i * deltaAngle),
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    topLeft = Offset(innerStep, innerStep),
                                    size = Size(sizeStepDraw, sizeStepDraw),
                                    style = Stroke(
                                        width = thickStep
                                    )
                                )
                            }

                            drawText(
                                labelResultText,
                                color = color,
                                topLeft = Offset(
                                    (sizePx - labelResultText.size.width) / 2,
                                    (170 * sizeDP / 300)
                                )
                            )

                            drawText(
                                unitResultText,
                                color = color,
                                topLeft = Offset(
                                    (sizePx - unitResultText.size.width) / 2,
                                    sizePx - (170 * sizeDP / 300) - unitResultText
                                        .size.height
                                )
                            )
                        }
                    }
                    .drawBehind {

                        val valueResultText = valueTextMeasurer.measure(
                            text = AnnotatedString(
                                "%.${digitNumber}f".format
                                    (currentValue)
                            ),
                            style = TextStyle(
                                fontSize = 72.sp * sizeDP / 300,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        var startAngle = -90f + stepSp

                        val filledSteps = (progress * stepNumber).toInt()
                        val remainder = (progress * stepNumber) - filledSteps

                        repeat(filledSteps) {
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                topLeft = Offset(innerStep, innerStep),
                                size = Size(sizeStepDraw, sizeStepDraw),
                                style = Stroke(width = thickStep)
                            )
                            startAngle += deltaAngle
                        }

                        if (remainder > 0f && filledSteps < stepNumber) {
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle * remainder,
                                useCenter = false,
                                topLeft = Offset(innerStep, innerStep),
                                size = Size(sizeStepDraw, sizeStepDraw),
                                style = Stroke(width = thickStep)
                            )
                        }

                        drawText(
                            valueResultText,
                            color = color,
                            topLeft = Offset(
                                (sizePx - valueResultText.size.width) / 2,
                                (sizePx - valueResultText.size.height) / 2

                            )
                        )

                    }) {}
        }) { measurables,
             constraints ->
        val fallbackPx = 120.dp.roundToPx()

        val maxWidth =
            if (constraints.hasBoundedWidth) constraints.maxWidth else fallbackPx
        val maxHeight =
            if (constraints.hasBoundedHeight) constraints.maxHeight else fallbackPx

        val side = min(maxWidth, maxHeight).coerceAtLeast(0)

        sizePx = side.toFloat()

        val box =
            measurables.first().measure(
                Constraints.fixed(
                    side,
                    side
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
fun CircularStepBarLightPreview() {
    var value by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .background(
                color = GixDefault.colors
                    ().colorContainer
            )
            .padding(8.dp), horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Humidity",
                unit = "%",
                value = value,
                color = GixDefault.colors(GreenAmbientColor).colorPrimary,
                colorTrack = GixDefault.colors(GreenAmbientColor).colorHolder,
                colorBackground = GixDefault.colors(GreenAmbientColor).colorContainer
            )

            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Load",
                unit = "%",
                value = value,
                digitNumber = 0,
                stepNumber = 50,
                stepSpace = 1f
            )

            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Level",
                unit = "cm",
                value = value,
                stepNumber = 8,
                color = GixDefault.colors(LemonAmbientColor).colorPrimary,
                colorTrack = GixDefault.colors(LemonAmbientColor).colorHolder,
                colorBackground = GixDefault.colors(LemonAmbientColor).colorContainer
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = {
                value += 1
            }) { Text("+") }
            Button(onClick = {
                value -= 1
            }) { Text("-") }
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
fun CircularStepBarDarkPreview() {
    var value by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .background(
                color = GixDefault.colors
                    ().colorContainer
            )
            .padding(8.dp), horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Humidity",
                unit = "%",
                value = value,
                color = GixDefault.colors(GreenAmbientColor).colorPrimary,
                colorTrack = GixDefault.colors(GreenAmbientColor).colorHolder,
                colorBackground = GixDefault.colors(GreenAmbientColor).colorContainer
            )

            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Load",
                unit = "%",
                value = value,
                digitNumber = 0,
                stepNumber = 50,
                stepSpace = 1f
            )

            CircularStepBar(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                label = "Level",
                unit = "cm",
                value = value,
                stepNumber = 8,
                color = GixDefault.colors(LemonAmbientColor).colorPrimary,
                colorTrack = GixDefault.colors(LemonAmbientColor).colorHolder,
                colorBackground = GixDefault.colors(LemonAmbientColor).colorContainer
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = {
                value += 1
            }) { Text("+") }
            Button(onClick = {
                value -= 1
            }) { Text("-") }
        }
    }
}