package com.example.myappartment.main.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatScrollingTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun followsNewMessagesOnlyWhenNearTheBottom() {
        val scrollState = ScrollState(0)
        var messageCount by mutableIntStateOf(10)
        lateinit var scope: CoroutineScope
        composeRule.setContent {
            scope = rememberCoroutineScope()
            KeepChatAtBottom(scrollState, "conversation")
            Column(Modifier.height(160.dp).verticalScroll(scrollState)) {
                repeat(messageCount) { Text("Message $it", modifier = Modifier.height(40.dp)) }
            }
        }

        composeRule.runOnIdle {
            assertTrue(scrollState.maxValue > 0)
            assertEquals(scrollState.maxValue, scrollState.value)
            messageCount++
        }
        composeRule.runOnIdle {
            assertEquals(scrollState.maxValue, scrollState.value)
            scope.launch { scrollState.scrollTo(0) }
        }
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(0, scrollState.value)
            messageCount++
        }
        composeRule.runOnIdle { assertEquals(0, scrollState.value) }
    }
}
