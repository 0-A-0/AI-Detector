package com.example.ai_detector

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai_detector.data.local_model.TFModelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(
    val tfModel: TFModelRepository
) : ViewModel() {
    private val _resultDetector = MutableStateFlow(ResultDetector())
    val resultDetector = _resultDetector.asStateFlow()

    var job: Job? = null

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])!!
                val tfModel = TFModelRepository(context)
                MainViewModel(tfModel = tfModel)
            }
        }
    }

    fun detectImage(context: Context, uri: Uri) {
        if(job?.isActive == true) return
        job = viewModelScope.launch {
            val image = loadInputImage(context, uri)
            _resultDetector.update {
                it.copy(
                    image = image,
                    isLoading = true,
                    mask = null
                )
            }
            val mask = tfModel.detectImage(image){featureImages ->
                _resultDetector.update { it.copy(featureImages = featureImages) }
            }
            _resultDetector.update {
                it.copy(mask = mask, isLoading = false)
            }
        }
    }

    fun loadInputImage(context: Context, uri: Uri): ImageBitmap {
        val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Современный способ для Android 9.0+
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                // Оптимизируем выделение памяти для тяжелых картинок
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            // Старый способ для обратной совместимости
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }

        // ИСПРАВЛЕНИЕ: Конвертируем полученный Bitmap напрямую в ImageBitmap
        return bitmap.asImageBitmap()
    }

    fun resetData(){
        _resultDetector.update { ResultDetector() }
    }

}