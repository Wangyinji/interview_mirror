package fr.isep.interviewmirror.ui.screens.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.isep.interviewmirror.R

// TODO (phase 4): Firebase Auth sign-in, app language, score weights, daily reminder.
@Composable
fun ProfileScreen() {
    Text(stringResource(R.string.profile_placeholder), modifier = Modifier.padding(16.dp))
}
