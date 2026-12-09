package fr.isep.interviewmirror.data.ai

import fr.isep.interviewmirror.core.model.AppLanguage
import fr.isep.interviewmirror.data.remote.ChatMessage
import fr.isep.interviewmirror.data.remote.ChatRequest
import fr.isep.interviewmirror.data.remote.DeepSeekApi

data class AiReview(val contentScore: Int, val feedback: String)

interface AiService {
    suspend fun generateQuestions(jobTitle: String, language: AppLanguage, count: Int): List<String>
    suspend fun reviewAnswer(question: String, transcript: String, language: AppLanguage): AiReview
}

// Real AI (prod flavor)
class DeepSeekAiService(private val api: DeepSeekApi, private val model: String) : AiService {

    override suspend fun generateQuestions(jobTitle: String, language: AppLanguage, count: Int): List<String> {
        val prompt = "You are a recruiter. Write $count technical interview questions for the position " +
            "\"$jobTitle\". Answer in ${languageName(language)}. One question per line, no numbering."
        val request = ChatRequest(model = model, messages = listOf(ChatMessage("user", prompt)))
        val reply = api.chat(request).firstText()
        return AiParsing.parseQuestions(reply).take(count)
    }

    override suspend fun reviewAnswer(question: String, transcript: String, language: AppLanguage): AiReview {
        val prompt = "You are an interview coach. Question: \"$question\". Answer: \"$transcript\". " +
            "Give a score from 0 to 100 and two short tips in ${languageName(language)}. " +
            "Reply like this:\nSCORE: <number>\nFEEDBACK: <text>"
        val request = ChatRequest(model = model, messages = listOf(ChatMessage("user", prompt)), temperature = 0.3)
        val reply = api.chat(request).firstText()
        return AiParsing.parseReview(reply)
    }

    private fun languageName(language: AppLanguage): String {
        return when (language) {
            AppLanguage.EN -> "English"
            AppLanguage.FR -> "French"
            AppLanguage.ZH -> "Simplified Chinese"
        }
    }
}

// Fake AI (demo flavor): works without internet
class FakeAiService : AiService {

    override suspend fun generateQuestions(jobTitle: String, language: AppLanguage, count: Int): List<String> {
        val questions = mutableListOf<String>()
        for (i in 1..count) {
            val text = when (language) {
                AppLanguage.FR -> "Question métier $i pour le poste $jobTitle ?"
                AppLanguage.ZH -> "关于「$jobTitle」岗位的专业问题 $i？"
                AppLanguage.EN -> "Technical question $i for the $jobTitle position?"
            }
            questions.add(text)
        }
        return questions
    }

    override suspend fun reviewAnswer(question: String, transcript: String, language: AppLanguage): AiReview {
        return AiReview(70, "Demo feedback: give a concrete example and a result.")
    }
}

// Reads the text returned by the AI
object AiParsing {

    fun parseQuestions(reply: String): List<String> {
        val questions = mutableListOf<String>()
        for (line in reply.lines()) {
            // remove "1." "2)" "-" at the start of the line
            val text = line.trim().trimStart('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '.', ')', '-', '*', ' ')
            if (text.isNotEmpty()) {
                questions.add(text)
            }
        }
        return questions
    }

    fun parseReview(reply: String): AiReview {
        var score = 0
        var feedback = ""
        if (reply.contains("SCORE:")) {
            val number = reply.substringAfter("SCORE:").trim().takeWhile { it.isDigit() }
            score = number.toIntOrNull() ?: 0
            if (score > 100) score = 100
        }
        if (reply.contains("FEEDBACK:")) {
            feedback = reply.substringAfter("FEEDBACK:").trim()
        }
        return AiReview(score, feedback)
    }
}
