package com.example.proyecto_multimedia.ui.screens.exercises

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.proyecto_multimedia.ui.components.PoseOverlayView
import com.example.proyecto_multimedia.models.ExerciseType
import com.example.proyecto_multimedia.repository.SessionReoository
import com.example.proyecto_multimedia.utils.ExerciseCounter
import com.example.proyecto_multimedia.utils.Keypoint
import com.example.proyecto_multimedia.utils.PoseAnalyzer
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import androidx.compose.ui.zIndex
import com.example.proyecto_multimedia.models.SessionDetailInsert
import com.example.proyecto_multimedia.repository.WorkoutRepository
import java.time.Instant

private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()

@Composable
fun TrackingScreen(
    modifier: Modifier = Modifier,
    exerciseType: ExerciseType,
    exerciseId: Int,
    profileId: Int,
    navController: NavController,
    workoutId: Int? = null,
    currentOrderIndex: Int = 0,
    reps: Int = 0
) {
    val scope = rememberCoroutineScope()
    val sessionRepository = remember { SessionReoository() }
    val workoutRepository = remember { WorkoutRepository() }

    val startTime = remember { Instant.now().toString() }

    var isSaving by remember { mutableStateOf(false) }


    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var detectedKeypoints by remember { mutableStateOf(emptyList<Keypoint>()) }

    var repCount by remember { mutableIntStateOf(0) }

    var feedbackMessage by remember { mutableStateOf("Ready") }

    val exerciseCounter = remember { ExerciseCounter() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        Box(
            modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Black, Color(0xff323424)),
                        start = Offset.Zero,
                        end = Offset.Infinite
                    )
                )
        ) {
            /*Button(
                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.width(240.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEB900),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Conceder Permiso de Cámara")
            }*/
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Black, Color(0xff323424)),
                        start = Offset.Zero,
                        end = Offset.Infinite
                    )
                )
        ) {
            CameraPreview(
                lifecycleOwner = lifecycleOwner,
                context = context,
                onKeypointsDetected = { keypoints ->
                    detectedKeypoints = keypoints

                    val (count, message) = when (exerciseType) {
                        ExerciseType.SQUATS -> exerciseCounter.processSquat(keypoints)
                        ExerciseType.PUSHUP -> exerciseCounter.processPushUp(keypoints)
                        ExerciseType.SITUP  -> exerciseCounter.processSitUp(keypoints)
                    }

                    repCount = count
                    if (message.isNotEmpty()) {
                        feedbackMessage = message
                    }
                }
            )

            PoseOverlay(
                keypoints = detectedKeypoints,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 16.dp, vertical = 25.dp)
                    .background(Color(0xFF242222).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = "Exercise: ${exerciseType.name}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                if (reps > 0) {
                    Text(
                        text = "Repetitions: $repCount/$reps",
                        color = Color(0xFFFEB900),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                } else {
                    Text(
                        text = "Repetitions: $repCount",
                        color = Color(0xFFFEB900),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }

                Text(
                    text = "Use your left profile",
                    color = Color(0xFFFEB900),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                if (exerciseType == ExerciseType.SITUP) {
                    Text(
                        text = "Tilt the phone to the left.",
                        color = Color(0xFFFEB900),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = feedbackMessage,
                    color = Color.Yellow,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    if (!isSaving) {
                        isSaving = true
                        scope.launch {
                            try {
                                val endTime = Instant.now().toString()
                                val sessionId = sessionRepository.getOrCreateTodaySession(profileId)

                                val detail = SessionDetailInsert(
                                    sessionId = sessionId,
                                    exerciseId = exerciseId,
                                    reps = repCount,
                                    startedAt = startTime,
                                    finishedAt = endTime,
                                    workoutId = workoutId
                                )

                                sessionRepository.insertSessionDetail(detail)

                                if (workoutId != null) {
                                    val nextExercise = workoutRepository.getNextExerciseInWorkout(workoutId, currentOrderIndex)

                                    if (nextExercise != null) {
                                        navController.navigate("TrackingScreen/${nextExercise.exerciseId}/$profileId/$workoutId/${nextExercise.orderIndex}/${nextExercise.reps}") {
                                            popUpTo("TrackingScreen/{exerciseId}/{profileId}/{workoutId}/{orderIndex}") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("WorkoutsList")
                                    }
                                } else {
                                    navController.popBackStack()
                                }

                            } catch (e: Exception) {
                                Log.e("Tracking", "Error al guardar sesión: ${e.message}")
                                isSaving = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 120.dp)
                    .zIndex(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEB900),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = !isSaving
            ) {
                Text(
                    text = if (isSaving) "Saving..." else "Finish exercise",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private suspend fun Context.getCameraProvider(): ProcessCameraProvider =
    suspendCoroutine { continuation ->
        ProcessCameraProvider.getInstance(this).also { future ->
            future.addListener({
                continuation.resume(future.get())
            }, ContextCompat.getMainExecutor(this))
        }
    }

@Composable
fun CameraPreview(
    lifecycleOwner: LifecycleOwner,
    context: Context,
    onKeypointsDetected: (List<Keypoint>) -> Unit
) {
    val previewView = remember {
        PreviewView(context).apply {

            implementationMode = PreviewView.ImplementationMode.COMPATIBLE

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(lifecycleOwner) {
        val cameraProvider =
            context.getCameraProvider()

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val imageAnalyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also {
                val analyzer = PoseAnalyzer(context, onKeypointsDetected)
                it.setAnalyzer(cameraExecutor, analyzer)
            }

        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalyzer
            )
        } catch (e: Exception) {
            Log.e("CameraX", "Error al iniciar la cámara", e)
        }
    }

    AndroidView(factory = { previewView })

}

@Composable
fun PoseOverlay(keypoints: List<Keypoint>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val overlayView = remember {
        PoseOverlayView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    AndroidView(
        factory = { overlayView },
        modifier = modifier,
        update = { view ->
            view.setKeypoints(keypoints)
        }
    )
}