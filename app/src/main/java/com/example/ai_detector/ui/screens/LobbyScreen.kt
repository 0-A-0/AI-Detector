package com.example.ai_detector.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun LobbyScreen(onLoadImage: (Uri) -> Unit) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { uri ->
            onLoadImage(uri)
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            "    Приложение специализировано для поиска ии-генераций на фотографиях. Ручной фотошоп будет проигнорирован, а рисунки и изображения, полностью сгенерированные ии, могут привести к неожиданным результатам. ",
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
        Button(
            modifier = Modifier.padding(100.dp),
            onClick = {
                launcher.launch(
                    arrayOf("image/*")
                )
            },
        ) {
            Text(
                "Загрузить изображение",
                textAlign = TextAlign.Center
            )
        }

    }
}