package fr.isep.interviewmirror.ui.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.isep.interviewmirror.core.model.AppLanguage
import fr.isep.interviewmirror.core.model.Question
import fr.isep.interviewmirror.data.prefs.SettingsRepository
import fr.isep.interviewmirror.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class QuestionsState {
    object Empty : QuestionsState()
    object Loading : QuestionsState()
    data class Success(val questions: List<Question>, val aiFailed: Boolean) : QuestionsState()
}

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val repository: QuestionRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _jobTitle = MutableStateFlow(settings.getTargetJob())
    val jobTitle: StateFlow<String> = _jobTitle

    private val _language = MutableStateFlow(settings.getLanguage())
    val language: StateFlow<AppLanguage> = _language

    private val _questionsState = MutableStateFlow<QuestionsState>(QuestionsState.Empty)
    val questionsState: StateFlow<QuestionsState> = _questionsState

    init {
        viewModelScope.launch {
            repository.loadGeneralQuestions()
        }
    }

    fun onJobTitleChange(value: String) {
        _jobTitle.value = value
        settings.saveTargetJob(value)
    }

    fun onLanguageChange(value: AppLanguage) {
        _language.value = value
        settings.saveLanguage(value)
    }

    // 3 general questions + 2 professional questions
    fun generateInterview() {
        _questionsState.value = QuestionsState.Loading
        viewModelScope.launch {
            val job = _jobTitle.value.trim()
            val general = repository.getGeneralQuestions(_language.value, 3)

            var professional = emptyList<Question>()
            var aiFailed = false
            if (job.isNotEmpty()) {
                try {
                    professional = repository.getProfessionalQuestions(job, _language.value, 2)
                } catch (e: Exception) {
                    aiFailed = true   // no internet or API error
                }
            }

            _questionsState.value = QuestionsState.Success(general + professional, aiFailed)
        }
    }
}
