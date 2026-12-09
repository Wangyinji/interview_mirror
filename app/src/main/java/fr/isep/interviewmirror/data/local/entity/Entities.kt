package fr.isep.interviewmirror.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val bank: String,          // "GENERAL" or "PROFESSIONAL"
    val language: String,      // "en", "fr" or "zh"
    val text: String,
    val category: String,
    val jobTitle: String? = null,
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// One mock interview
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val jobTitle: String,
    val language: String,
    val totalScore: Int,
    val synced: Boolean = false   // true when saved in Firestore
)

// Scores of one answer
@Entity(tableName = "answer_scores")
data class AnswerScoreEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val questionId: String,
    val pace: Int,
    val fillers: Int,
    val eyeContact: Int?,
    val expression: Int?,
    val content: Int?,
    val wordsPerMinute: Int,
    val fillerCount: Int,
    val transcript: String,
    val aiFeedback: String?
)
