package fr.isep.interviewmirror.domain.scoring

import fr.isep.interviewmirror.core.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class FillerWordDetectorTest {

    @Test
    fun `empty transcript has no filler words`() {
        assertEquals(0, FillerWordDetector.count("", AppLanguage.EN))
    }

    @Test
    fun `english fillers are counted as whole words only`() {
        val text = "Um, I took my umbrella and, uh, you know, went to the meeting"
        assertEquals(3, FillerWordDetector.count(text, AppLanguage.EN)) // um, uh, you know
    }

    @Test
    fun `french fillers include multi word expressions`() {
        val text = "Euh, du coup j'ai fait le projet, euh, en fait c'était difficile"
        val counts = FillerWordDetector.countByWord(text, AppLanguage.FR)
        assertEquals(2, counts["euh"])
        assertEquals(1, counts["du coup"])
        assertEquals(1, counts["en fait"])
    }

    @Test
    fun `chinese fillers are counted without spaces`() {
        val text = "那个我觉得就是这个项目那个很有意思"
        val counts = FillerWordDetector.countByWord(text, AppLanguage.ZH)
        assertEquals(2, counts["那个"])
        assertEquals(1, counts["就是"])
        assertEquals(1, counts["这个"])
    }
}
