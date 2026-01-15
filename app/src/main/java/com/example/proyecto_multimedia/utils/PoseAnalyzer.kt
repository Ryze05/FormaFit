package com.example.proyecto_multimedia.utils

import android.content.Context
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

data class Keypoint(val id: Int, val x: Int, val y: Int, val score: Float)

class PoseAnalyzer(private val context: Context, private val listener: (List<Keypoint>) -> Unit) : ImageAnalysis.Analyzer {

    private val modelFileName = "moveNet1.tflite"
    private val inputSize = 192 // Para MoveNet Lightning
    private lateinit var interpreter: Interpreter
    private val outputArray = Array(1) { Array(1) { Array(17) { FloatArray(3) } } }

    init {
        try {
            val modelBuffer = loadModelFile(context, modelFileName)
            val options = Interpreter.Options()

            try {
                options.addDelegate(GpuDelegate())
            } catch (e: Throwable) {
                options.numThreads = 4
                Log.w("PoseAnalyzer", "GPU no disponible, usando CPU. Error: ${e.message}")
            }

            interpreter = Interpreter(modelBuffer, options)
        } catch (e: IOException) {
            Log.e("PoseAnalyzer", "Error al cargar el modelo TFLite: $e")
        }
    }

    private fun loadModelFile(context: Context, modelName: String): ByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength

        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            startOffset,
            declaredLength
        )
    }

    override fun analyze(imageProxy: ImageProxy) {
        if (!::interpreter.isInitialized) {
            imageProxy.close()
            return
        }

        val bitmap = imageProxy.toBitmap() ?: run {
            imageProxy.close()
            return
        }

        val tensorImage = TensorImage(DataType.UINT8)
        tensorImage.load(bitmap)

        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
            .build()

        val processedImage = imageProcessor.process(tensorImage)

        interpreter.run(processedImage.buffer, outputArray)

        val results = postProcessResults(outputArray[0][0], bitmap.width, bitmap.height)

        listener(results)
        imageProxy.close()
    }

    private fun postProcessResults(keypoints: Array<FloatArray>, imageWidth: Int, imageHeight: Int): List<Keypoint> {
        val detectedKeypoints = mutableListOf<Keypoint>()
        val confidenceThreshold = 0.25f

        val viewWidth = imageHeight
        val viewHeight = imageWidth

        for (i in keypoints.indices) {
            val normalizedY = keypoints[i][0]
            val normalizedX = keypoints[i][1]
            val score = keypoints[i][2]

            if (score > confidenceThreshold) {

                val tempX = (normalizedY * viewWidth).toInt()
                val tempY = (normalizedX * viewHeight).toInt()

                val finalX = tempY
                val finalY = viewHeight - tempX

                detectedKeypoints.add(Keypoint(i, finalX, finalY, score))
            }
        }
        return detectedKeypoints
    }
}