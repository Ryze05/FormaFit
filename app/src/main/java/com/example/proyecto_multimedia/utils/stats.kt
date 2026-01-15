package com.example.proyecto_multimedia.utils

import com.example.proyecto_multimedia.models.Session
import java.time.Duration
import java.time.ZonedDateTime

fun calculateSessionMinutes(session: Session): Long {
    return session.details.sumOf { detail ->
        try {
            val start = ZonedDateTime.parse(detail.startedAt.replace(" ", "T"))
            val end = ZonedDateTime.parse(detail.finishedAt.replace(" ", "T"))
            Duration.between(start, end).toMinutes()
        } catch (e: Exception) {
            0L
        }
    }
}

fun getTotalStats(sessions: List<Session>?): Long {
    return sessions?.sumOf { calculateSessionMinutes(it) } ?: 0L
}