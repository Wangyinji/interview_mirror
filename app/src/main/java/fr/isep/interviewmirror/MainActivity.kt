package fr.isep.interviewmirror

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import fr.isep.interviewmirror.ui.navigation.InterviewMirrorApp
import fr.isep.interviewmirror.ui.theme.InterviewMirrorTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterviewMirrorTheme {
                InterviewMirrorApp()
            }
        }
    }
}
