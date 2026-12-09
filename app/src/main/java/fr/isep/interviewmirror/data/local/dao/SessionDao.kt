package fr.isep.interviewmirror.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.isep.interviewmirror.data.local.entity.AnswerScoreEntity
import fr.isep.interviewmirror.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun getSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM answer_scores WHERE sessionId = :sessionId")
    suspend fun getAnswers(sessionId: String): List<AnswerScoreEntity>

    // All the answers to the same question, to compare them
    @Query("SELECT * FROM answer_scores WHERE questionId = :questionId")
    suspend fun getAttempts(questionId: String): List<AnswerScoreEntity>

    @Query("SELECT * FROM sessions WHERE synced = 0")
    suspend fun getUnsynced(): List<SessionEntity>

    @Query("UPDATE sessions SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<AnswerScoreEntity>)
}
