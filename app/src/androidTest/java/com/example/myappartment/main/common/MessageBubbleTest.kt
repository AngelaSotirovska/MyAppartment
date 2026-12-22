package com.example.myappartment.main.common

import android.text.format.DateFormat
import androidx.compose.foundation.layout.width
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myappartment.R
import com.example.myappartment.data.Message
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MessageBubbleTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun longMessageAndLocalTimeAreVisibleWithoutTapping() {
        val text = "A long message that should wrap over several lines and remain fully readable without tapping."
        val sendDate = 1700000000000L
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val time = DateFormat.getTimeFormat(context).format(Date(sendDate))

        composeRule.setContent {
            MaterialTheme(colors = lightColors()) {
                MessageBubble(Message(message = text, sendDate = sendDate), true, {}, Modifier.width(200.dp))
            }
        }

        val node = composeRule.onNodeWithText(text).assertIsDisplayed().fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        assertTrue(layouts.single().lineCount > 1)
        assertFalse(layouts.single().hasVisualOverflow)
        composeRule.onNodeWithText(time).assertIsDisplayed()
    }

    @Test
    fun sharedPostIsAccessibleAndOpensInDarkTheme() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val label = context.getString(R.string.sharedPost, context.getString(R.string.postFallback))
        var openedPost: String? = null

        composeRule.setContent {
            MaterialTheme(colors = darkColors()) {
                MessageBubble(Message(postId = "post-123"), false, { openedPost = it })
            }
        }

        val post = composeRule.onNodeWithText(label).assertIsDisplayed().assertHasClickAction()
        assertEquals(Role.Button, post.fetchSemanticsNode().config[SemanticsProperties.Role])
        post.performClick()
        assertEquals("post-123", openedPost)
    }
}
