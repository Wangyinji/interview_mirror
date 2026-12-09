package fr.isep.interviewmirror.ui.screens.progress

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.isep.interviewmirror.R

// TODO (phase 3): trend chart and radar comparison with Vico, fed by SessionRepository.
@Composable
fun ProgressScreen() {
    Text(stringResource(R.string.progress_placeholder), modifier = Modifier.padding(16.dp))
}
