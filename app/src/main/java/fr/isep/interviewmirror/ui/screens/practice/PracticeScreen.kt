package fr.isep.interviewmirror.ui.screens.practice

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import fr.isep.interviewmirror.R
import fr.isep.interviewmirror.core.model.AppLanguage
import fr.isep.interviewmirror.core.model.Question
import fr.isep.interviewmirror.core.model.QuestionBank

@Composable
fun PracticeScreen(viewModel: PracticeViewModel = hiltViewModel()) {
    val jobTitle by viewModel.jobTitle.collectAsState()
    val language by viewModel.language.collectAsState()
    val questionsState by viewModel.questionsState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.practice_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = jobTitle,
            onValueChange = { viewModel.onJobTitleChange(it) },
            label = { Text(stringResource(R.string.job_title_label)) },
            placeholder = { Text(stringResource(R.string.job_title_placeholder)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(stringResource(R.string.language_label))
        Row {
            LanguageChip(AppLanguage.EN, R.string.language_en, language) { viewModel.onLanguageChange(it) }
            LanguageChip(AppLanguage.FR, R.string.language_fr, language) { viewModel.onLanguageChange(it) }
            LanguageChip(AppLanguage.ZH, R.string.language_zh, language) { viewModel.onLanguageChange(it) }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { viewModel.generateInterview() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.start_interview))
        }
        Spacer(modifier = Modifier.height(12.dp))

        // TODO: replace the list with the interview (read question, record answer, score)
        when (val state = questionsState) {
            is QuestionsState.Empty -> {}
            is QuestionsState.Loading -> {
                CircularProgressIndicator()
                Text(stringResource(R.string.generating_questions))
            }
            is QuestionsState.Success -> {
                if (state.aiFailed) {
                    Text(stringResource(R.string.error_ai_unavailable), color = MaterialTheme.colorScheme.error)
                }
                LazyColumn {
                    items(state.questions, key = { it.id }) { question ->
                        QuestionCard(question)
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageChip(value: AppLanguage, label: Int, selected: AppLanguage, onClick: (AppLanguage) -> Unit) {
    FilterChip(
        selected = value == selected,
        onClick = { onClick(value) },
        label = { Text(stringResource(label)) }
    )
    Spacer(modifier = Modifier.width(8.dp))
}

@Composable
fun QuestionCard(question: Question) {
    val bankName = if (question.bank == QuestionBank.GENERAL) {
        stringResource(R.string.question_bank_general)
    } else {
        stringResource(R.string.question_bank_professional)
    }
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(bankName, style = MaterialTheme.typography.labelMedium)
            Text(question.text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
