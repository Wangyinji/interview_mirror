package fr.isep.interviewmirror.data.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class AiParsingTest {

    @Test
    fun `questions are split by line and numbering is removed`() {
        val reply = "1. What is a coroutine?\n2) Explain StateFlow.\n\n- What is Hilt?"
        assertEquals(
            listOf("What is a coroutine?", "Explain StateFlow.", "What is Hilt?"),
            AiParsing.parseQuestions(reply),
        )
    }

    @Test
    fun `review score and feedback are extracted`() {
        val review = AiParsing.parseReview("SCORE: 78\nFEEDBACK: Good structure.\nAdd a number.")
        assertEquals(78, review.contentScore)
        assertEquals("Good structure.\nAdd a number.", review.feedback)
    }

    @Test
    fun `invalid review falls back to zero`() {
        assertEquals(0, AiParsing.parseReview("no idea").contentScore)
    }

    @Test
    fun `score above 100 is capped`() {
        assertEquals(100, AiParsing.parseReview("SCORE: 140\nFEEDBACK: ok").contentScore)
    }
}
