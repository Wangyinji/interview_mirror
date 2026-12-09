package fr.isep.interviewmirror.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.isep.interviewmirror.ui.navigation.BottomBar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BottomBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun clickingATabSelectsIt() {
        composeRule.setContent {
            var route by remember { mutableStateOf("practice") }
            BottomBar(currentRoute = route, onTabClick = { route = it })
        }

        composeRule.onNodeWithTag("tab_practice").assertIsSelected()
        composeRule.onNodeWithTag("tab_history").performClick()
        composeRule.onNodeWithTag("tab_history").assertIsSelected()
        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithTag("tab_profile").assertIsSelected()
    }
}
