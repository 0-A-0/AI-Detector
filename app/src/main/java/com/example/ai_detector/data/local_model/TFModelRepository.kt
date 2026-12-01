package com.example.ai_detector.data.local_model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.FloatBuffer
import java.util.Collections
import kotlin.math.exp

class TFModelRepository(private val context: Context) {
    private val env = OrtEnvironment.getEnvironment()
    private var session: OrtSession? = null
    private val TAG = "OnnxTester"

    init {
        try {
            Log.d(TAG, "🔄 Загрузка полной ИИ-сессии ONNX Runtime...")
            val modelBytes = context.assets.open("model_b3_896_with_features.onnx").readBytes()
            session = env.createSession(modelBytes)
            Log.d(TAG, "🟢 УСПЕХ: Полная ONNX модель 896x896 успешно загружена!")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Критическая ошибка инициализации ONNX", e)
        }
    }

    //    esuspend fun detectImage(image: ImageBitmap): ImageBitmap? = withContext(Dispatchers.Default) {
//        val ortSession = session ?: return@withContext null
//
//        try {
//            val origWidth = image.width
//            val origHeight = image.height
//            val androidBitmap = image.asAndroidBitmap()
//
//            // 1. ПРЕПРОЦЕССИНГ ИЗ РИДМИ: Ресайз 896x896 BILINEAR
//            val size = 896
//            val rgb = Bitmap.createScaledBitmap(androidBitmap, size, size, true)
//
//            val buf = FloatArray(1 * 3 * size * size)
//            val px = IntArray(size * size)
//            rgb.getPixels(px, 0, size, 0, 0, size, size)
//
//            // Точный алгоритм раскладки плоскостей RGB NCHW из Ридми
//            var i = 0
//            for (p in px) {
//                buf[i] = ((p shr 16 and 0xFF) / 255f) // R plane
//                buf[i + size * size] = ((p shr 8 and 0xFF) / 255f) // G plane
//                buf[i + 2 * size * size] = ((p and 0xFF) / 255f)       // B plane
//                i++
//            }
//
//            // Создаем нативный ONNX Тензор
//            val inputBuffer = FloatBuffer.wrap(buf)
//            val inputTensor = OnnxTensor.createTensor(
//                env,
//                inputBuffer,
//                longArrayOf(1, 3, size.toLong(), size.toLong())
//            )
//
//            Log.d(TAG, "⚡ Запуск инференса...")
//            val inputName = ortSession.inputNames.iterator().next()
//            val results = ortSession.run(Collections.singletonMap(inputName, inputTensor))
//
//            // 2. ПОСТПРОЦЕССИНГ ИЗ РИДМИ (Распаковка четырехмерного массива)
//            val outputValue = results.get(0)
//
//            // Распаковываем строго по спецификации: [0][0] дает нам матрицу FloatArray размеров 896x896
//            val rawOutput = outputValue.value as Array<Array<Array<FloatArray>>>
//            val probMatrix2D = rawOutput[0][0]
//
//            val threshold = 0.725f
//            val maskBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
//            val maskPixels = IntArray(size * size)
//
//            var pixelIdx = 0
//            var maxProb = 0.0f
//            var minProb = 1.0f
//
//            for (y in 0 until size) {
//                for (x in 0 until size) {
//                    // Извлекаем уже готовую вероятность (Сигмоида внутри модели!)
//                    val prob = probMatrix2D[y][x]
//
//                    if (prob > maxProb) maxProb = prob
//                    if (prob < minProb) minProb = prob
//
//                    // Бинаризация: Опенкод просит полупрозрачную красную маску (alpha 40% -> 0x66)
//                    maskPixels[pixelIdx++] = if (prob > threshold) {
//                        0xFFFFFFFF.toInt() // Зона фейка / Крыши (Красный полупрозрачный)
//                    } else {
//                        0x00000000         // Прозрачный фон
//                    }
//                }
//            }
//            maskBitmap.setPixels(maskPixels, 0, size, 0, 0, size, size)
//            results.close()
//
//            Log.d(
//                TAG,
//                "📊 ONNX Вероятности из модели: Мин = $minProb, Макс = $maxProb, Порог = $threshold"
//            )
//
//            // 3. РЕСАЙЗ МАСКИ ОБРАТНО: Строго NEAREST NEIGHBOR (filter = false)
//            val finalMaskBitmap =
//                Bitmap.createScaledBitmap(maskBitmap, origWidth, origHeight, false)
//
//            Log.d(TAG, "🎉 Финальная ONNX маска успешно построена!")
//            finalMaskBitmap.asImageBitmap()
//
//        } catch (e: Exception) {
//            Log.e(TAG, "❌ Ошибка вычислений ONNX Runtime", e)
//            null
//        }
//    }
// Добавляем лямбду для возврата карт признаков: (Имя_Слоя -> Bitmap)
    suspend fun detectImage(
        image: ImageBitmap,
        onFeaturesExtracted: (Map<String, Bitmap>) -> Unit = {}
    ): ImageBitmap? = withContext(Dispatchers.Default) {
        val ortSession = session ?: return@withContext null

        try {
            val origWidth = image.width
            val origHeight = image.height
            val androidBitmap = image.asAndroidBitmap()

            // 1. ПРЕПРОЦЕССИНГ
            val size = 896
            val rgb = Bitmap.createScaledBitmap(androidBitmap, size, size, true)

            val buf = FloatArray(1 * 3 * size * size)
            val px = IntArray(size * size)
            rgb.getPixels(px, 0, size, 0, 0, size, size)

            var i = 0
            for (p in px) {
                buf[i] = ((p shr 16 and 0xFF) / 255f)
                buf[i + size * size] = ((p shr 8 and 0xFF) / 255f)
                buf[i + 2 * size * size] = ((p and 0xFF) / 255f)
                i++
            }

            val inputBuffer = FloatBuffer.wrap(buf)
            val inputTensor = OnnxTensor.createTensor(
                env,
                inputBuffer,
                longArrayOf(1, 3, size.toLong(), size.toLong())
            )

            Log.d(TAG, "⚡ Запуск инференса...")
            val inputName = ortSession.inputNames.iterator().next()
            val results = ortSession.run(Collections.singletonMap(inputName, inputTensor))

// --- ОТЛАДОЧНЫЙ БЛОК: СМОТРИМ ЧТО РЕАЛЬНО ЕСТЬ В МОДЕЛИ ---
            val actualOutputs = ortSession.outputNames
            Log.d("ONNX_DEBUG", "=== ВСЕ ДОСТУПНЫЕ ВЫХОДЫ В МОДЕЛИ: ===")
            actualOutputs.forEach { name ->
                Log.d("ONNX_DEBUG", " Найдено имя выхода: '$name'")
            }
            Log.d("ONNX_DEBUG", "=======================================")

            val featureMaps = mutableMapOf<String, Bitmap>()
            val featureNames = listOf(
                "feature_stem", "feature_stage1", "feature_stage2",
                "feature_stage3", "feature_stage4", "feature_stage5"
            )

            for (name in featureNames) {
                results.get(name).ifPresent { onnxValue ->
                    val tensor = onnxValue as OnnxTensor
                    val info = tensor.info.shape // Форма тензора, например [1, 40, 448, 448]

                    val channels = info[1].toInt()
                    val height = info[2].toInt()
                    val width = info[3].toInt()

                    // Нативно забираем ВСЕ данные слоя в один плоский FloatArray
                    val totalElements = channels * height * width
                    val flatArray = FloatArray(totalElements)
                    tensor.floatBuffer.get(flatArray) // Это происходит на С++ уровне мгновенно!

                    // Передаем плоский массив в оптимизированный обработчик
                    val bitmap = convertFlatFeatureToHeatmap(flatArray, channels, height, width)
                    featureMaps[name] = bitmap
                }
            }

// Отправляем готовую мапу из 6 элементов в UI
            val freshFeatures = featureMaps.toMap()
            onFeaturesExtracted(freshFeatures)

// -----------------------------------------------------

            // Отправляем карты признаков в UI (переключаться на Main Thread не нужно, Compose схавает)
//            onFeaturesExtracted(featureMaps)
            // -----------------------------------------------------

            // 2. ПОСТПРОЦЕССИНГ МАСКИ (Забираем строго по имени исходного выхода)
            // ВНИМАНИЕ: Если имя выхода маски в вашей модели было не "output", замените строку ниже
            val outputValue = results.get("output")
                .orElseThrow { IllegalStateException("Финальный выход не найден!") }

            val rawOutput = outputValue.value as Array<Array<Array<FloatArray>>>
            val probMatrix2D = rawOutput[0][0]

            val threshold = 0.725f
            val maskBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val maskPixels = IntArray(size * size)

            var pixelIdx = 0
            var maxProb = 0.0f
            var minProb = 1.0f

            for (y in 0 until size) {
                for (x in 0 until size) {
                    val prob = probMatrix2D[y][x]
                    if (prob > maxProb) maxProb = prob
                    if (prob < minProb) minProb = prob

                    maskPixels[pixelIdx++] = if (prob > threshold) {
                        0xFFFFFFFF.toInt()
                    } else {
                        0x00000000
                    }
                }
            }
            maskBitmap.setPixels(maskPixels, 0, size, 0, 0, size, size)
            results.close()

            Log.d(
                TAG,
                "📊 ONNX Вероятности из модели: Мин = $minProb, Макс = $maxProb, Порог = $threshold"
            )

            // 3. РЕСАЙЗ МАСКИ ОБРАТНО
            val finalMaskBitmap =
                Bitmap.createScaledBitmap(maskBitmap, origWidth, origHeight, false)

            Log.d(TAG, "🎉 Финальная ONNX маска успешно построена!")
            finalMaskBitmap.asImageBitmap()

        } catch (e: Exception) {
            Log.e(TAG, "❌ Ошибка вычислений ONNX Runtime", e)
            null
        }
    }

    private fun convertFeatureToHeatmap(channelsData: Array<Array<FloatArray>>): Bitmap {
        val channels = channelsData.size
        val height = channelsData.size
        val width = channelsData.size

        val heatmapPixels = IntArray(width * height)
        val processedMap = FloatArray(width * height)

        var minVal = Float.MAX_VALUE
        var maxVal = Float.MIN_VALUE

        // 1. Быстрое усреднение каналов (только простая арифметика)
        var idx = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0f
                for (c in 0 until channels) {
                    sum += channelsData[c][y][x]
                }
                val avg = sum / channels

                processedMap[idx] = avg
                if (avg < minVal) minVal = avg
                if (avg > maxVal) maxVal = avg
                idx++
            }
        }

        val valRange = if (maxVal - minVal == 0f) 1f else maxVal - minVal

        // 2. Раскраска в JET (БЕЗ Math.sqrt, используем легкую формулу)
        for (i in processedMap.indices) {
            val rawNorm = (processedMap[i] - minVal) / valRange

            // Быстрое нелинейное усиление средних значений БЕЗ тяжелых функций:
            // Формула (2 * x - x^2) математически очень близка к квадратному корню,
            // но выполняется процессором мгновенно
            val norm = rawNorm * (2f - rawNorm)

            val r = (clamp(if (norm >= 0.375f) (norm - 0.375f) * 4f else 0f) * 255).toInt()
            val g = (clamp(if (norm >= 0.125f && norm < 0.625f) (norm - 0.125f) * 4f else if (norm >= 0.625f) 1f - (norm - 0.625f) * 4f else 0f) * 255).toInt()
            val b = (clamp(if (norm < 0.375f) 1f else if (norm >= 0.375f && norm < 0.625f) 1f - (norm - 0.375f) * 4f else 0f) * 255).toInt()

            heatmapPixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }

        val featureBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        featureBitmap.setPixels(heatmapPixels, 0, width, 0, 0, width, height)

        return featureBitmap
    }

    private fun clamp(value: Float): Float = if (value < 0f) 0f else if (value > 1f) 1f else value

    private fun convertFlatFeatureToHeatmap(
        flatData: FloatArray,
        channels: Int,
        height: Int,
        width: Int
    ): Bitmap {
        val heatmapPixels = IntArray(width * height)
        val planeSize = height * width
        val processedMap = FloatArray(planeSize)

        var minVal = Float.MAX_VALUE
        var maxVal = Float.MIN_VALUE

        // 1. Извлекаем МАКСИМАЛЬНУЮ активацию среди каналов для каждого пикселя.
        // Это позволяет вытащить именно те детекторы, которые среагировали на фейк,
        // игнорируя каналы, отвечающие за обычную геометрию (небо, асфальт).
        for (i in 0 until planeSize) {
            var maxChannelVal = Float.MIN_VALUE
            for (c in 0 until channels) {
                val v = flatData[c * planeSize + i]
                if (v > maxChannelVal) {
                    maxChannelVal = v
                }
            }
            processedMap[i] = maxChannelVal

            if (maxChannelVal < minVal) minVal = maxChannelVal
            if (maxChannelVal > maxVal) maxVal = maxChannelVal
        }

        val valRange = if (maxVal - minVal == 0f) 1f else maxVal - minVal

        // 2. Раскраска в JET с контрастным шумоподавлением
        for (i in 0 until planeSize) {
            val rawNorm = (processedMap[i] - minVal) / valRange

            // КРИТИЧЕСКИЙ ШАГ: Применяем контрастную S-образную кривую (Smoothstep).
            // Она принудительно гасит слабые активации (уводит их в глубокий синий цвет)
            // и резко усиливает пиковые активации (выводит их в чистый красный).
            // Это уберет красную "кашу" со слоев stage1-stage3 и локализует зону справа на stage5.
            val norm = rawNorm * rawNorm * (3f - 2f * rawNorm)

            val r = (((if (norm >= 0.375f) (norm - 0.375f) * 4f else 0f).coerceAtMost(1f)) * 255).toInt()
            val g = (((if (norm >= 0.125f && norm < 0.625f) (norm - 0.125f) * 4f else if (norm >= 0.625f) 1f - (norm - 0.625f) * 4f else 0f).coerceAtMost(1f)) * 255).toInt()
            val b = (((if (norm < 0.375f) 1f else if (norm >= 0.375f && norm < 0.625f) 1f - (norm - 0.375f) * 4f else 0f).coerceAtMost(1f)) * 255).toInt()

            heatmapPixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }

        val featureBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        featureBitmap.setPixels(heatmapPixels, 0, width, 0, 0, width, height)

        return featureBitmap
    }

}