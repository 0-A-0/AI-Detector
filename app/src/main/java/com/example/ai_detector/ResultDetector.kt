package com.example.ai_detector

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap

data class ResultDetector(
    val image: ImageBitmap? = null,
    val mask : ImageBitmap? = null,
    val isLoading: Boolean = false,
    val featureImages: Map<String, Bitmap> = emptyMap()
)
