package com.example.proyecto_multimedia.utils

import com.example.proyecto_multimedia.models.ExerciseState
import kotlin.math.abs
import kotlin.math.atan2

class ExerciseCounter {

    //Calculate angle
    private fun calculateAngle(first: Keypoint, middle: Keypoint, last: Keypoint): Double {
        val angle1 = atan2((last.y - middle.y).toDouble(), (last.x - middle.x).toDouble())
        val angle2 = atan2((first.y - middle.y).toDouble(), (first.x - middle.x).toDouble())

        var angle = Math.toDegrees(angle1 - angle2)
        angle = abs(angle)

        if (angle > 180) {
            angle = 360.0 - angle
        }

        return angle
    }

    //SQUAT
    private var squatState = ExerciseState.UP
    private var squatCount = 0

    fun processSquat(keypoints: List<Keypoint>): Pair<Int, String> {
        val hip = keypoints.find { it.id == 11 }
        val knee = keypoints.find { it.id == 13 }

        if (hip == null || knee == null) {
            return Pair(squatCount, "Your hip isn't detected, move away")
        }

        val verticalDist = knee.y - hip.y

        return when (squatState) {
            ExerciseState.UP -> {
                if (verticalDist < 0.08f) {
                    squatState = ExerciseState.DOWN
                    Pair(squatCount, "¡Go up!")
                } else {
                    Pair(squatCount, "Lower your hips further")
                }
            }
            ExerciseState.DOWN -> {
                if (verticalDist > 0.18f) {
                    squatState = ExerciseState.UP
                    squatCount++
                    Pair(squatCount, "¡Perfect!")
                } else {
                    Pair(squatCount, "Stretch your legs")
                }
            }
        }
    }

    //PUSHUP
    private var pushUpState = ExerciseState.UP
    private var pushUpCount = 0
    private val PUSHUP_DOWN_THRESHOLD = 120.0
    private val PUSHUP_UP_THRESHOLD = 150.0

    fun processPushUp(keypoints: List<Keypoint>): Pair<Int, String> {
        if (keypoints.isEmpty()) return Pair(pushUpCount, "No person detected")

        val shoulder = keypoints.find { it.id == 5 }
        val elbow = keypoints.find { it.id == 7 }
        val wrist = keypoints.find { it.id == 9 }

        if (shoulder == null || elbow == null || wrist == null) {
            return Pair(pushUpCount, "Show your left arm in profile.")
        }

        val angle = calculateAngle(shoulder, elbow, wrist)

        return when (pushUpState) {
            ExerciseState.UP -> {
                if (angle < PUSHUP_DOWN_THRESHOLD) {
                    pushUpState = ExerciseState.DOWN
                    Pair(pushUpCount, "¡Go up!")
                } else {
                    Pair(pushUpCount, "Lower it further (${angle.toInt()}°)")
                }
            }
            ExerciseState.DOWN -> {
                if (angle > PUSHUP_UP_THRESHOLD) {
                    pushUpState = ExerciseState.UP
                    pushUpCount++
                    Pair(pushUpCount, "¡Perfect!")
                } else {
                    Pair(pushUpCount, "Extend your arm (${angle.toInt()}°)")
                }
            }
        }
    }

    // SITUP
    private var sitUpState = ExerciseState.UP
    private var sitUpCount = 0
    private var framesLost = 0
    private val MAX_FRAMES_LOST = 50
    private var lastValidAngle: Double = 120.0

    private val SITUP_COUNT_THRESHOLD = 85.0

    private val SITUP_RESET_THRESHOLD = 115.0

    fun processSitUp(keypoints: List<Keypoint>): Pair<Int, String> {
        val shoulder = keypoints.find { it.id == 5 } ?: keypoints.find { it.id == 6 }
        val hip = keypoints.find { it.id == 11 } ?: keypoints.find { it.id == 12 }
        val knee = keypoints.find { it.id == 13 } ?: keypoints.find { it.id == 14 }

        if (shoulder == null || hip == null || knee == null) {
            framesLost++
            if (framesLost < MAX_FRAMES_LOST) {
                return checkSitUpLogic(lastValidAngle)
            } else {
                return Pair(sitUpCount, "Body not detected")
            }
        }

        framesLost = 0
        val currentAngle = calculateAngle(shoulder, hip, knee)
        lastValidAngle = currentAngle

        return checkSitUpLogic(currentAngle)
    }

    private fun checkSitUpLogic(angle: Double): Pair<Int, String> {
        return when (sitUpState) {
            ExerciseState.UP -> {
                if (angle < SITUP_COUNT_THRESHOLD) {
                    sitUpState = ExerciseState.DOWN
                    Pair(sitUpCount, "¡Go down slowly!")
                } else {
                    Pair(sitUpCount, "¡Go up more! (${angle.toInt()}°)")
                }
            }
            ExerciseState.DOWN -> {
                if (angle > SITUP_RESET_THRESHOLD) {
                    sitUpState = ExerciseState.UP
                    sitUpCount++
                    Pair(sitUpCount, "¡Perfect!")
                } else {
                    Pair(sitUpCount, "Lie down (${angle.toInt()}°)")
                }
            }
        }
    }
}