package fr.isep.interviewmirror.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.isep.interviewmirror.core.model.AppLanguage
import fr.isep.interviewmirror.core.model.Question
import fr.isep.interviewmirror.core.model.QuestionBank
import fr.isep.interviewmirror.data.ai.AiService
import fr.isep.interviewmirror.data.local.dao.QuestionDao
import fr.isep.interviewmirror.data.local.entity.QuestionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject

// One question of assets/general_questions.json
@Serializable
data class GeneralQuestionJson(
    val id: String,
    val category: String,
    val text: Map<String, String>
)

class QuestionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: QuestionDao,
    private val ai: AiService,
    private val json: Json
) {

    // First launch: copy the general questions from the JSON file into Room
    suspend fun loadGeneralQuestions() {
        if (dao.countGeneral() > 0) return

        val text = withContext(Dispatchers.IO) {
            context.assets.open("general_questions.json").bufferedReader().readText()
        }
        val items = json.decodeFromString<List<GeneralQuestionJson>>(text)

        val entities = mutableListOf<QuestionEntity>()
        for (item in items) {
            for ((languageCode, questionText) in item.text) {
                entities.add(
                    QuestionEntity(
                        id = item.id + "-" + languageCode,
                        bank = "GENERAL",
                        language = languageCode,
                        text = questionText,
                        category = item.category
                    )
                )
            }
        }
        dao.insertAll(entities)
    }

    // Random questions from the general bank
    suspend fun getGeneralQuestions(language: AppLanguage, count: Int): List<Question> {
        loadGeneralQuestions()
        val list = dao.getGeneral(language.code).shuffled().take(count)
        return list.map { toQuestion(it) }
    }

    // Cache first, then the AI. Throws an exception if the AI is not available.
    suspend fun getProfessionalQuestions(jobTitle: String, language: AppLanguage, count: Int): List<Question> {
        val cached = dao.getProfessional(language.code, jobTitle)
        if (cached.size >= count) {
            return cached.take(count).map { toQuestion(it) }
        }

        // Not enough questions in the cache: ask the AI and save the result
        val newTexts = ai.generateQuestions(jobTitle, language, count - cached.size)
        val newEntities = newTexts.map { text ->
            QuestionEntity(
                id = UUID.randomUUID().toString(),
                bank = "PROFESSIONAL",
                language = language.code,
                text = text,
                category = "professional",
                jobTitle = jobTitle
            )
        }
        dao.insertAll(newEntities)
        return (cached + newEntities).map { toQuestion(it) }
    }

    suspend fun setFavorite(id: String, favorite: Boolean) {
        dao.setFavorite(id, favorite)
    }

    suspend fun deleteQuestion(id: String) {
        dao.delete(id)
    }

    private fun toQuestion(entity: QuestionEntity): Question {
        return Question(
            id = entity.id,
            bank = QuestionBank.valueOf(entity.bank),
            language = AppLanguage.fromCode(entity.language),
            text = entity.text,
            category = entity.category,
            jobTitle = entity.jobTitle
        )
    }
}
