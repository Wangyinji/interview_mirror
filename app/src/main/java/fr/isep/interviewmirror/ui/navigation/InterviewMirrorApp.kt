package fr.isep.interviewmirror.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.isep.interviewmirror.R
import fr.isep.interviewmirror.ui.screens.history.HistoryScreen
import fr.isep.interviewmirror.ui.screens.practice.PracticeScreen
import fr.isep.interviewmirror.ui.screens.profile.ProfileScreen
import fr.isep.interviewmirror.ui.screens.progress.ProgressScreen

data class Tab(val route: String, val label: Int, val icon: ImageVector)

val tabs = listOf(
    Tab("practice", R.string.tab_practice, Icons.Filled.PlayArrow),
    Tab("history", R.string.tab_history, Icons.AutoMirrored.Filled.List),
    Tab("progress", R.string.tab_progress, Icons.Filled.Star),
    Tab("profile", R.string.tab_profile, Icons.Filled.Person)
)

@Composable
fun InterviewMirrorApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomBar(currentRoute) { route ->
                navController.navigate(route) {
                    popUpTo("practice")   // do not stack the tabs
                    launchSingleTop = true
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "practice",
            modifier = Modifier.padding(padding)
        ) {
            composable("practice") { PracticeScreen() }
            composable("history") { HistoryScreen() }
            composable("progress") { ProgressScreen() }
            composable("profile") { ProfileScreen() }
        }
    }
}

@Composable
fun BottomBar(currentRoute: String?, onTabClick: (String) -> Unit) {
    NavigationBar {
        for (tab in tabs) {
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onTabClick(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                modifier = Modifier.testTag("tab_" + tab.route)
            )
        }
    }
}
