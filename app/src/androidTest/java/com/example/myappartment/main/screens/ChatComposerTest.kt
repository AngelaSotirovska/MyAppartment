package com.example.myappartment.main.screens

import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myappartment.R
import com.example.myappartment.data.PostData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatComposerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun messageCanBeWrittenAndSent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var message by mutableStateOf("")
        var sent = ""
        composeRule.setContent {
            MaterialTheme {
                ChatComposer(
                    message = message,
                    onMessageChange = { message = it },
                    pendingPost = null,
                    onRemovePost = {},
                    sending = false,
                    canSend = message.isNotBlank(),
                    onSend = { sent = message }
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.send)).assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("Hello")
        composeRule.onNodeWithText(context.getString(R.string.send)).performClick()
        assertEquals("Hello", sent)
    }

    @Test
    fun sharedPostCanBeRemovedAndControlsAreDisabledWhileSending() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var pendingPost by mutableStateOf<PostData?>(PostData(postId = "post", title = "Apartment"))
        var sending by mutableStateOf(true)
        composeRule.setContent {
            MaterialTheme {
                ChatComposer(
                    message = "",
                    onMessageChange = {},
                    pendingPost = pendingPost,
                    onRemovePost = { pendingPost = null },
                    sending = sending,
                    canSend = !sending && pendingPost != null,
                    onSend = {}
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.sharePostPrompt, "Apartment")).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.removePost)).assertIsNotEnabled()
        composeRule.onNodeWithText(context.getString(R.string.send)).assertIsNotEnabled()
        composeRule.runOnIdle { sending = false }
        composeRule.onNodeWithText(context.getString(R.string.removePost)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.sharePostPrompt, "Apartment")).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.send)).assertIsNotEnabled()
    }
}
