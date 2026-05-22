package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberGlobe(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "GlobeAnimation")
    
    // Constant rotation values
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2, height / 2)
            val radius = width / 2.2f

            // 1. Draw solid dark backing glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x2A0052D4),
                        Color(0x0C4364F7),
                        Color(0x00000000)
                    ),
                    center = center,
                    radius = radius * 1.5f
                ),
                radius = radius * 1.5f
            )

            // 2. Outer cyber ring with dashed/stroke pattern
            drawCircle(
                color = Color(0x7F00AAFF),
                radius = radius * 1.08f,
                style = Stroke(width = 1.5f),
                alpha = 0.5f
            )

            // 3. Draw grid lat/long meridians
            val radAngle = Math.toRadians(rotationAngle.toDouble())
            
            // Draw Latitude lines (horizontal ellipses)
            val latLines = listOf(-0.5f, 0f, 0.5f)
            latLines.forEach { offsetFactor ->
                val ellipseHeight = radius * 0.4f
                val ellipseCenterY = center.y + (radius * offsetFactor)
                val ellipseRadiusX = radius * cos(Math.asin(offsetFactor.toDouble())).toFloat()

                drawOval(
                    color = Color(0x3B66A6FF),
                    topLeft = Offset(center.x - ellipseRadiusX, ellipseCenterY - (ellipseHeight * 0.2f)),
                    size = androidx.compose.ui.geometry.Size(ellipseRadiusX * 2, ellipseHeight * 0.4f),
                    style = Stroke(width = 1f)
                )
            }

            // Draw Longitude lines (rotating vertical ellipses)
            val longLinesSteps = 4
            for (i in 0 until longLinesSteps) {
                val stepAngle = radAngle + (i * Math.PI / longLinesSteps)
                val ellipseWidthY = radius * 2f
                val ellipseWidthX = radius * cos(stepAngle).toFloat()

                drawOval(
                    color = Color(0x5000AAFF),
                    topLeft = Offset(center.x - ellipseWidthX, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(ellipseWidthX * 2, radius * 2),
                    style = Stroke(width = 1f),
                    alpha = if (cos(stepAngle) > 0) 0.8f else 0.3f
                )
            }

            // 4. Solid boundary horizon ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF00AAFF),
                        Color(0xFF0052D4),
                        Color(0xFF4364F7),
                        Color(0xFF00AAFF)
                    ),
                    center = center
                ),
                radius = radius,
                style = Stroke(width = 2.5f)
            )

            // 5. Draw digital pulsing node sparks representing internet networks
            val sparks = listOf(
                Offset(center.x - radius * 0.4f, center.y - radius * 0.3f),
                Offset(center.x + radius * 0.5f, center.y + radius * 0.1f),
                Offset(center.x - radius * 0.1f, center.y + radius * 0.5f),
                Offset(center.x + radius * 0.2f, center.y - radius * 0.6f)
            )

            sparks.forEachIndexed { index, spark ->
                val currentPulse = if (index % 2 == 0) pulseScale else (2f - pulseScale)
                drawCircle(
                    color = Color(0xFF00FFA3),
                    radius = 4f * currentPulse,
                    center = spark,
                    alpha = 0.8f
                )
                // Spark outline pulse ring
                drawCircle(
                    color = Color(0x5600FFA3),
                    radius = 12f * currentPulse,
                    center = spark,
                    style = Stroke(width = 1f)
                )
            }
        }
    }
}
