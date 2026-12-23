package com.charkadam.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.charkadam.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashBackground = Color(0xFF070B14)
private val NeonOrange = Color(0xFFF97316)
private val NeonAmber = Color(0xFFFACC15)
private val NeonCyan = Color(0xFF06B6D4)
private val NeonSky = Color(0xFF38BDF8)

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Long = 1500L
) {
    val logoScale = remember { Animatable(0.86f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        delay(durationMillis)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SplashBackground)
    ) {
        // Curved neon corner glows drawn cleanly on Canvas
        SplashNeonBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1.1f))

            // Center circular neon logo
            Image(
                painter = painterResource(id = R.drawable.char_kadam_logo),
                contentDescription = "Char Kadam Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(216.dp)
                    .scale(logoScale.value)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Title wordmark: "CHAR" (orange -> amber) + "KADAM" (cyan -> sky), bold italic
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHAR",
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(NeonOrange, NeonAmber)
                        ),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.5.sp
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "KADAM",
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(NeonCyan, NeonSky)
                        ),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle with thin horizontal divider lines on both sides
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.55f)
                )
                Text(
                    text = "4 Steps Daily",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 19.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.6.sp
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Four horizontal dots transitioning from orange/gold to cyan
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dotColors = listOf(
                    NeonAmber,
                    Color(0xFF0E7490),
                    Color(0xFF0B4F71),
                    NeonCyan
                )
                dotColors.forEach { dotColor ->
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Bottom tagline
            Text(
                text = "Small Steps. Big Progress.",
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 18.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                letterSpacing = 0.4.sp
            )

            Spacer(modifier = Modifier.weight(0.6f))
        }
    }
}

@Composable
private fun SplashNeonBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Top-left ambient orange radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonOrange.copy(alpha = 0.30f),
                    NeonOrange.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(x = w * 0.05f, y = h * 0.04f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(x = w * 0.05f, y = h * 0.04f)
        )

        // Top-left curved neon orange sweep ribbon
        val topLeftWave = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.56f, 0f)
            cubicTo(
                w * 0.36f, h * 0.06f,
                w * 0.14f, h * 0.11f,
                0f, h * 0.16f
            )
            close()
        }
        drawPath(
            path = topLeftWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonOrange.copy(alpha = 0.42f),
                    Color(0xFF1E3A5F).copy(alpha = 0.28f),
                    Color.Transparent
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.55f, h * 0.16f)
            )
        )
        val topLeftEdge = Path().apply {
            moveTo(0f, h * 0.155f)
            cubicTo(
                w * 0.16f, h * 0.09f,
                w * 0.34f, h * 0.045f,
                w * 0.46f, 0f
            )
        }
        drawPath(
            path = topLeftEdge,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonAmber.copy(alpha = 0.85f),
                    NeonOrange.copy(alpha = 0.65f),
                    NeonCyan.copy(alpha = 0.25f)
                ),
                start = Offset(0f, h * 0.155f),
                end = Offset(w * 0.46f, 0f)
            ),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        // Bottom-left ambient orange radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonOrange.copy(alpha = 0.28f),
                    NeonOrange.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(x = w * 0.04f, y = h * 0.96f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(x = w * 0.04f, y = h * 0.96f)
        )

        // Bottom-right ambient cyan radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.34f),
                    NeonSky.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(x = w * 0.96f, y = h * 0.96f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(x = w * 0.96f, y = h * 0.96f)
        )

        // Bottom-left curved orange ribbon
        val bottomLeftWave = Path().apply {
            moveTo(0f, h * 0.90f)
            cubicTo(
                w * 0.20f, h * 0.93f,
                w * 0.40f, h * 0.97f,
                w * 0.54f, h
            )
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = bottomLeftWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonOrange.copy(alpha = 0.45f),
                    NeonAmber.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                start = Offset(0f, h * 0.90f),
                end = Offset(w * 0.54f, h)
            )
        )

        // Bottom-right curved electric cyan ribbon
        val bottomRightWave = Path().apply {
            moveTo(w * 0.34f, h)
            cubicTo(
                w * 0.62f, h * 0.94f,
                w * 0.84f, h * 0.89f,
                w, h * 0.82f
            )
            lineTo(w, h)
            close()
        }
        drawPath(
            path = bottomRightWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0E7490).copy(alpha = 0.25f),
                    NeonCyan.copy(alpha = 0.48f),
                    NeonSky.copy(alpha = 0.35f)
                ),
                start = Offset(w * 0.34f, h),
                end = Offset(w, h * 0.82f)
            )
        )
        val bottomRightEdge = Path().apply {
            moveTo(w * 0.0f, h * 0.91f)
            cubicTo(
                w * 0.36f, h * 0.99f,
                w * 0.72f, h * 0.94f,
                w, h * 0.825f
            )
        }
        drawPath(
            path = bottomRightEdge,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonOrange.copy(alpha = 0.78f),
                    NeonCyan.copy(alpha = 0.45f),
                    NeonSky.copy(alpha = 0.90f)
                ),
                start = Offset(0f, h * 0.91f),
                end = Offset(w, h * 0.825f)
            ),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }
}
