package fr.isep.interviewmirror.data.repository

import fr.isep.interviewmirror.data.local.dao.SessionDao
import fr.isep.interviewmirror.data.local.entity.AnswerScoreEntity
import fr.isep.interviewmirror.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// TODO: upload unsynced sessions to Firestore
class SessionRepository @Inject constructor(private val dao: SessionDao) {

    fun getSessions(): Flow<List<SessionEntity>> {
        return dao.getSessions()
    }

    suspend fun saveSession(session: SessionEntity, answers: List<AnswerScoreEntity>) {
        dao.insertSession(session)
        dao.insertAnswers(answers)
    }

    suspend fun getAnswers(sessionId: String): List<AnswerScoreEntity> {
        return dao.getAnswers(sessionId)
    }

    suspend fun getAttempts(questionId: String): List<AnswerScoreEntity> {
        return dao.getAttempts(questionId)
    }
}
