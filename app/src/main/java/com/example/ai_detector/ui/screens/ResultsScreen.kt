package com.example.ai_detector.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun InteractiveImage(
    image: ImageBitmap,
    mask: ImageBitmap,
    exit: () -> Unit,
    modifier: Modifier = Modifier.Companion
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 7f) // Ограничение зума
        offset += offsetChange
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .transformable(state = state)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { exit() }
                )
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            }
    ) {
        Image(
            bitmap = image,
            contentDescription = null,
        )
        Image(
            bitmap = mask,
            contentDescription = null,
            modifier = Modifier
                .graphicsLayer {
                    blendMode = BlendMode.Screen
                    compositingStrategy = CompositingStrategy.Offscreen
                    alpha = 0.7f
                }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(image: ImageBitmap, mask: ImageBitmap, featureImages: Map<String, Bitmap>) {
    val infiniteTransition = rememberInfiniteTransition()
    var isInteractiveImage by remember { mutableStateOf(false) }
    val alpha = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(
            repeatMode = RepeatMode.Reverse,
            animation = tween(700, easing = LinearEasing)
        )
    )
    var index by remember { mutableStateOf(0) }
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        val featureSize = featureImages.size
        while(index != featureSize -1){
            delay(700)
            index += 1
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(scrollState)
    ) {
        Text(
            "Результат",
            modifier = Modifier.padding(20.dp)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Image(
                modifier = Modifier
                    .fillMaxSize(),
                bitmap = image,
                contentDescription = null,
            )
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        blendMode = BlendMode.Overlay
                        compositingStrategy = CompositingStrategy.Offscreen
                        this.alpha = alpha.value
                    }
                    .clickable {
                        isInteractiveImage = true
                    },
                bitmap = mask,
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
        }
        Text("Карта внимания", modifier = Modifier.padding(20.dp))
            featureImages.values.elementAtOrNull(index)?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
            }
        Slider(
            onValueChange = {
                index = it.roundToInt()
            },
            valueRange = 0f..5f,
            steps = 4,
            value = index.toFloat(),
            modifier = Modifier.fillMaxWidth(0.7f).padding(10.dp),
        )
    }
    AnimatedVisibility(
        visible = isInteractiveImage,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
        modifier = Modifier.fillMaxSize()
    ) {
        InteractiveImage(
            image = image,
            mask = mask,
            exit = { isInteractiveImage = false }
        )
    }
}