package com.example.ai_detector.ui.screens

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.translate

@Composable
fun LoadingScreen(image: ImageBitmap) {
    val infiniteTransition = rememberInfiniteTransition()
    val redlineProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(
            repeatMode = RepeatMode.Restart,
            animation = tween(3000, easing = LinearEasing)
        )
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Image(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .drawWithCache {
                    val width = size.width
                    val height = size.height * 0.2f
                    val scanner = Brush.linearGradient(
                        0f to Color.Transparent,
//                                0.2f to Color.Transparent,
                        0.8f to Color.Red,
                        0.9f to Color.Transparent,
                        1f to Color.Transparent,
                        start = Offset(width / 2f, 0f),
                        end = Offset(width / 2f, height)
                    )
                    onDrawWithContent {
                        drawContent()
                        translate(0f, -height + (height + size.height) * redlineProgress.value) {
                            drawRect(
                                brush = scanner,
                                size = Size(width, height),
                            )
                        }
                    }
                },
            bitmap = image,
            contentDescription = null,
            colorFilter = ColorFilter.tint(
                Color.Black.copy(0.7f),
                BlendMode.SrcAtop
            )
        )
    }
}