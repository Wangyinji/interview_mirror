package fr.isep.interviewmirror.domain.scoring

import fr.isep.interviewmirror.core.model.AppLanguage

object FillerWordDetector {

    private val englishFillers = listOf("um", "uh", "erm", "you know", "basically", "kind of", "sort of")
    private val frenchFillers = listOf("euh", "bah", "ben", "du coup", "genre", "en fait", "voilà", "quoi")
    private val chineseFillers = listOf("那个", "就是", "然后", "嗯", "呃", "这个")

    fun fillerWords(language: AppLanguage): List<String> {
        return when (language) {
            AppLanguage.EN -> englishFillers
            AppLanguage.FR -> frenchFillers
            AppLanguage.ZH -> chineseFillers
        }
    }

    fun count(transcript: String, language: AppLanguage): Int {
        var total = 0
        for (number in countByWord(transcript, language).values) {
            total += number
        }
        return total
    }

    // Returns how many times each filler word appears
    fun countByWord(transcript: String, language: AppLanguage): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        if (transcript.isBlank()) return result

        // Chinese has no spaces, so we search the raw text.
        // Other languages: keep only letters so "um," becomes " um " and "umbrella" is not matched.
        val text = if (language == AppLanguage.ZH) {
            transcript
        } else {
            " " + cleanText(transcript) + " "
        }

        for (filler in fillerWords(language)) {
            val target = if (language == AppLanguage.ZH) filler else " $filler "
            val number = countOccurrences(text, target)
            if (number > 0) {
                result[filler] = number
            }
        }
        return result
    }

    private fun cleanText(text: String): String {
        val builder = StringBuilder()
        for (char in text.lowercase()) {
            if (char.isLetter() || char == '\'') builder.append(char) else builder.append(' ')
        }
        // replace several spaces with one space
        return builder.toString().split(" ").filter { it.isNotEmpty() }.joinToString(" ")
    }

    private fun countOccurrences(text: String, target: String): Int {
        var count = 0
        var index = text.indexOf(target)
        while (index != -1) {
            count++
            // for latin words, the next search starts on the last space so "uh uh" counts twice
            val step = if (target.endsWith(" ")) target.length - 1 else target.length
            index = text.indexOf(target, index + step)
        }
        return count
    }
}
