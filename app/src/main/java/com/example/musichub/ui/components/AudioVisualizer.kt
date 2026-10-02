package com.example.musichub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.musichub.ui.theme.AccentCyan
import com.example.musichub.ui.theme.AccentPink
import com.example.musichub.ui.theme.PrimaryViolet

@Composable
fun AudioVisualizer(
    amplitudes: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    isPlaying: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = if (amplitudes.isEmpty()) List(16) { 0.2f } else amplitudes

        bars.forEachIndexed { index, amp ->
            val animatedHeightFraction by animateFloatAsState(
                targetValue = if (isPlaying) amp.coerceIn(0.12f, 1.0f) else 0.15f,
                animationSpec = tween(durationMillis = 90),
                label = "visualizer_bar_$index"
            )

            val barBrush = Brush.verticalGradient(
                colors = listOf(
                    AccentPink,
                    PrimaryViolet,
                    AccentCyan
                )
            )

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(fraction = animatedHeightFraction)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barBrush)
            )
        }
    }
}
