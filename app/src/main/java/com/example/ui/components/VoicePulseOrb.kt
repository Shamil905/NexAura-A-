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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.VoicePulseGlow

@Composable
fun VoicePulseOrb(
    isListening: Boolean,
    isSpeaking: Boolean,
    rmsDb: Float = 0f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val basePulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "basePulse"
    )

    val scaleFactor = when {
        isListening -> 1f + (rmsDb.coerceIn(0f, 10f) / 10f) * 0.4f
        isSpeaking -> basePulse * 1.1f
        else -> basePulse
    }

    val primaryColor = when {
        isListening -> VoicePulseGlow
        isSpeaking -> VioletSecondary
        else -> CyanPrimary
    }

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (size.minDimension / 2f) * scaleFactor

            // Outer subtle aura ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                    center = centerOffset,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = centerOffset
            )

            // Inner vibrant orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor, VioletSecondary.copy(alpha = 0.8f), Color(0xFF0F172A)),
                    center = centerOffset,
                    radius = maxRadius * 0.7f
                ),
                radius = maxRadius * 0.7f,
                center = centerOffset
            )

            // Core glow highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = maxRadius * 0.25f,
                center = centerOffset
            )
        }
    }
}
