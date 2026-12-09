package fr.isep.interviewmirror.domain.scoring

import kotlin.math.roundToInt

// Raw values measured for one answer (null = not measured)
data class AnswerMetrics(
    val wordCount: Int,
    val durationSeconds: Double,
    val fillerCount: Int,
    val facingCameraRatio: Double? = null,
    val smileRatio: Double? = null,
    val contentScore: Int? = null
)

// Scores from 0 to 100
data class DimensionScores(
    val pace: Int,
    val fillers: Int,
    val eyeContact: Int?,
    val expression: Int?,
    val content: Int?
)

data class ScoreWeights(
    val pace: Double = 0.175,
    val fillers: Double = 0.175,
    val eyeContact: Double = 0.175,
    val expression: Double = 0.175,
    val content: Double = 0.30
) {
    init {
        val sum = pace + fillers + eyeContact + expression + content
        require(sum > 0.999 && sum < 1.001) { "Weights must add up to 1" }
    }
}

object ScoreCalculator {

    const val IDEAL_WPM_MIN = 120.0
    const val IDEAL_WPM_MAX = 150.0

    fun wordsPerMinute(wordCount: Int, durationSeconds: Double): Double {
        if (durationSeconds <= 0.0) return 0.0
        return wordCount * 60.0 / durationSeconds
    }

    // 100 between 120 and 150 words per minute, minus 2 points per word outside
    fun paceScore(wpm: Double): Int {
        if (wpm <= 0.0) return 0
        var distance = 0.0
        if (wpm < IDEAL_WPM_MIN) distance = IDEAL_WPM_MIN - wpm
        if (wpm > IDEAL_WPM_MAX) distance = wpm - IDEAL_WPM_MAX
        return limit((100 - distance * 2).roundToInt())
    }

    // 100 with no filler word, minus 15 points per filler word per minute
    fun fillerScore(fillerCount: Int, durationSeconds: Double): Int {
        if (durationSeconds <= 0.0) return 0
        val perMinute = fillerCount * 60.0 / durationSeconds
        return limit((100 - perMinute * 15).roundToInt())
    }

    // 0.85 -> 85
    fun ratioScore(ratio: Double?): Int? {
        if (ratio == null) return null
        return limit((ratio * 100).roundToInt())
    }

    fun score(metrics: AnswerMetrics): DimensionScores {
        val wpm = wordsPerMinute(metrics.wordCount, metrics.durationSeconds)
        return DimensionScores(
            pace = paceScore(wpm),
            fillers = fillerScore(metrics.fillerCount, metrics.durationSeconds),
            eyeContact = ratioScore(metrics.facingCameraRatio),
            expression = ratioScore(metrics.smileRatio),
            content = metrics.contentScore?.let { limit(it) }
        )
    }

    // Weighted average. Dimensions that are null are skipped.
    fun total(scores: DimensionScores, weights: ScoreWeights = ScoreWeights()): Int {
        var sum = scores.pace * weights.pace + scores.fillers * weights.fillers
        var weightSum = weights.pace + weights.fillers

        if (scores.eyeContact != null) {
            sum += scores.eyeContact * weights.eyeContact
            weightSum += weights.eyeContact
        }
        if (scores.expression != null) {
            sum += scores.expression * weights.expression
            weightSum += weights.expression
        }
        if (scores.content != null) {
            sum += scores.content * weights.content
            weightSum += weights.content
        }

        if (weightSum == 0.0) return 0
        return (sum / weightSum).roundToInt()
    }

    private fun limit(value: Int): Int {
        if (value < 0) return 0
        if (value > 100) return 100
        return value
    }
}
