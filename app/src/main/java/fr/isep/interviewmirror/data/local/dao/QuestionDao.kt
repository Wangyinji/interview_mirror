package fr.isep.interviewmirror.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.isep.interviewmirror.data.local.entity.QuestionEntity

@Dao
interface QuestionDao {

    @Query("SELECT COUNT(*) FROM questions WHERE bank = 'GENERAL'")
    suspend fun countGeneral(): Int

    @Query("SELECT * FROM questions WHERE bank = 'GENERAL' AND language = :language")
    suspend fun getGeneral(language: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE bank = 'PROFESSIONAL' AND language = :language AND jobTitle = :jobTitle")
    suspend fun getProfessional(language: String, jobTitle: String): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("UPDATE questions SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun delete(id: String)
}
