package com.example.util

import kotlin.math.max
import kotlin.math.roundToInt

enum class Sm2Quality(
    val score: Int,
    val labelUrdu: String,
    val labelEnglish: String
) {
    AGAIN(1, "دوبارہ", "Again"),
    HARD(3, "مشکل", "Hard"),
    GOOD(4, "اچھا", "Good"),
    EASY(5, "بہت خوب", "Easy")
}

data class Sm2State(
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val dueEpochDay: Long = 0L
)

/**
 * Pure, deterministic SuperMemo-2 (SM-2) spaced repetition scheduler.
 */
object Sm2Scheduler {

    private const val MIN_EASE = 1.3f

    fun scheduleNext(
        current: Sm2State,
        quality: Sm2Quality,
        todayEpochDay: Long
    ): Sm2State {
        val q = quality.score
        val newEase = max(
            MIN_EASE,
            current.easeFactor + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        )

        val (nextReps, nextInterval) = if (q < 3) {
            0 to 1
        } else {
            val reps = current.repetitions + 1
            val rawInterval = when (reps) {
                1 -> if (quality == Sm2Quality.EASY) 3 else 1
                2 -> if (quality == Sm2Quality.EASY) 8 else 6
                else -> (current.intervalDays * newEase).roundToInt().coerceAtLeast(1)
            }
            val adjustedInterval = when (quality) {
                Sm2Quality.HARD -> max(1, (rawInterval * 0.8f).roundToInt())
                Sm2Quality.EASY -> max(rawInterval + 1, (rawInterval * 1.25f).roundToInt())
                else -> rawInterval
            }
            reps to adjustedInterval
        }

        return Sm2State(
            repetitions = nextReps,
            intervalDays = nextInterval,
            easeFactor = newEase,
            dueEpochDay = todayEpochDay + nextInterval.toLong()
        )
    }

    fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long =
        nowMillis / 86_400_000L
}
