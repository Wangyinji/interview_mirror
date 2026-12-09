package fr.isep.interviewmirror.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import fr.isep.interviewmirror.data.local.dao.QuestionDao
import fr.isep.interviewmirror.data.local.dao.SessionDao
import fr.isep.interviewmirror.data.local.entity.AnswerScoreEntity
import fr.isep.interviewmirror.data.local.entity.QuestionEntity
import fr.isep.interviewmirror.data.local.entity.SessionEntity

@Database(
    entities = [QuestionEntity::class, SessionEntity::class, AnswerScoreEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun sessionDao(): SessionDao
}
