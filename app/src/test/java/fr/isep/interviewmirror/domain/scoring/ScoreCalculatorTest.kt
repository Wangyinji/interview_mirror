package fr.isep.interviewmirror.domain.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScoreCalculatorTest {

    @Test
    fun `words per minute is zero when duration is zero`() {
        assertEquals(0.0, ScoreCalculator.wordsPerMinute(100, 0.0), 0.0)
    }

    @Test
    fun `words per minute is computed from duration`() {
        assertEquals(130.0, ScoreCalculator.wordsPerMinute(65, 30.0), 0.001)
    }

    @Test
    fun `pace inside the ideal range gets full marks`() {
        assertEquals(100, ScoreCalculator.paceScore(120.0))
        assertEquals(100, ScoreCalculator.paceScore(150.0))
    }

    @Test
    fun `pace loses 2 points per word per minute outside the range`() {
        assertEquals(80, ScoreCalculator.paceScore(160.0))
        assertEquals(80, ScoreCalculator.paceScore(110.0))
    }

    @Test
    fun `pace score never goes below zero`() {
        assertEquals(0, ScoreCalculator.paceScore(400.0))
        assertEquals(0, ScoreCalculator.paceScore(0.0))
    }

    @Test
    fun `no filler words gets full marks`() {
        assertEquals(100, ScoreCalculator.fillerScore(0, 60.0))
    }

    @Test
    fun `each filler per minute costs 15 points`() {
        assertEquals(70, ScoreCalculator.fillerScore(4, 120.0)) // 2 per minute
    }

    @Test
    fun `missing camera ratio gives a null score`() {
        assertNull(ScoreCalculator.ratioScore(null))
        assertEquals(85, ScoreCalculator.ratioScore(0.85))
    }

    @Test
    fun `total uses the default weights`() {
        val scores = DimensionScores(pace = 100, fillers = 100, eyeContact = 100, expression = 100, content = 50)
        // 0.7 * 100 + 0.3 * 50 = 85
        assertEquals(85, ScoreCalculator.total(scores))
    }

    @Test
    fun `total ignores dimensions that were not measured`() {
        val scores = DimensionScores(pace = 80, fillers = 60, eyeContact = null, expression = null, content = null)
        assertEquals(70, ScoreCalculator.total(scores))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `weights that do not add up to 1 are rejected`() {
        ScoreWeights(pace = 0.5, fillers = 0.5, eyeContact = 0.5, expression = 0.0, content = 0.0)
    }
}
