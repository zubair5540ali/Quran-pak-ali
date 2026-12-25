package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.example.data.ai.IslamicChatMessage
import com.example.ui.screens.IslamicAiScreen
import com.example.ui.theme.SakinahTheme
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextPrimaryLight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IslamicAiInputVisibilityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun darkMode_typedEnglishUrduArabic_areVisibleAndSendable() {
        val sentMessages = mutableListOf<String>()
        composeTestRule.setContent {
            SakinahTheme(darkTheme = true) {
                IslamicAiScreen(
                    messages = emptyList(),
                    sessions = emptyList(),
                    favoriteMessages = emptyList(),
                    activeSessionId = "test",
                    isThinking = false,
                    errorMessage = null,
                    remainingRequests = 12,
                    maxRequests = 12,
                    onSendQuestion = { q, _ -> sentMessages.add(q) },
                    onNewChat = {},
                    onSelectSession = {},
                    onDeleteSession = {},
                    onDismissError = {},
                    onBack = {},
                    contentPadding = PaddingValues(0.dp)
                )
            }
        }

        val samples = listOf(
            "What is the meaning of Surah Al-Fatiha?",
            "سورۃ الفاتحہ کی تفسیر بتائیں۔",
            "ما معنى بسم الله الرحمن الرحيم؟"
        )

        val input = composeTestRule.onNodeWithTag("islamic_ai_input")
        input.performClick()
        composeTestRule.waitForIdle()

        for (sample in samples) {
            input.performTextReplacement(sample)
            composeTestRule.waitForIdle()

            input.assertTextContains(sample)
            val node = input.fetchSemanticsNode()
            val results = mutableListOf<TextLayoutResult>()
            val gotLayout = node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results) ?: false
            assertTrue("Expected text layout result for: $sample", gotLayout && results.isNotEmpty())
            assertEquals(TextPrimaryDark, results.first().layoutInput.style.color)
            assertTrue(
                "Expected visible editable text in dark mode",
                node.config[SemanticsProperties.EditableText].text == sample
            )

            composeTestRule.onNodeWithTag("islamic_ai_send")
                .assertIsEnabled()
                .performClick()
            composeTestRule.waitForIdle()
        }

        assertEquals(samples, sentMessages)
    }

    @Test
    fun lightMode_typedEnglishUrduArabic_haveHighContrastTextColor() {
        composeTestRule.setContent {
            SakinahTheme(darkTheme = false) {
                IslamicAiScreen(
                    messages = emptyList(),
                    sessions = emptyList(),
                    favoriteMessages = emptyList(),
                    activeSessionId = "test",
                    isThinking = false,
                    errorMessage = null,
                    remainingRequests = 12,
                    maxRequests = 12,
                    onSendQuestion = { _, _ -> },
                    onNewChat = {},
                    onSelectSession = {},
                    onDeleteSession = {},
                    onDismissError = {},
                    onBack = {},
                    contentPadding = PaddingValues(0.dp)
                )
            }
        }

        val samples = listOf(
            "Explain Ayat-ul-Kursi.",
            "مجھے نماز کا طریقہ سمجھائیں۔",
            "ما هي أركان الإسلام؟"
        )

        val input = composeTestRule.onNodeWithTag("islamic_ai_input")
        input.performClick()
        composeTestRule.waitForIdle()

        for (sample in samples) {
            input.performTextReplacement(sample)
            composeTestRule.waitForIdle()

            input.assertTextContains(sample)
            val node = input.fetchSemanticsNode()
            val results = mutableListOf<TextLayoutResult>()
            val gotLayout = node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results) ?: false
            assertTrue("Expected text layout result for: $sample", gotLayout && results.isNotEmpty())
            assertEquals(TextPrimaryLight, results.first().layoutInput.style.color)
        }
    }

    @Test
    fun keyboardOpenViewport_keepsHeaderMessagesInputAndSendVisible() {
        val sampleMessages = listOf(
            IslamicChatMessage(
                id = 1L,
                sessionId = "s1",
                isUser = true,
                text = "What is Sabr in Islam?"
            ),
            IslamicChatMessage(
                id = 2L,
                sessionId = "s1",
                isUser = false,
                text = "Sabr means steadfast patience and perseverance in faith."
            )
        )

        composeTestRule.setContent {
            SakinahTheme(darkTheme = true) {
                Box(
                    modifier = Modifier.size(width = 390.dp, height = 400.dp)
                ) {
                    IslamicAiScreen(
                        messages = sampleMessages,
                        sessions = emptyList(),
                        favoriteMessages = emptyList(),
                        activeSessionId = "s1",
                        isThinking = false,
                        errorMessage = null,
                        remainingRequests = 12,
                        maxRequests = 12,
                        onSendQuestion = { _, _ -> },
                        onNewChat = {},
                        onSelectSession = {},
                        onDeleteSession = {},
                        onDismissError = {},
                        onBack = {},
                        contentPadding = PaddingValues(0.dp)
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        val backBounds = composeTestRule.onNodeWithTag("islamic_ai_back").fetchSemanticsNode().boundsInRoot
        val inputBounds = composeTestRule.onNodeWithTag("islamic_ai_input").fetchSemanticsNode().boundsInRoot
        val sendBounds = composeTestRule.onNodeWithTag("islamic_ai_send").fetchSemanticsNode().boundsInRoot

        assertTrue("Header back button must remain visible", backBounds.height > 0f && backBounds.top >= 0f)
        assertTrue("Input field must remain visible above keyboard", inputBounds.height > 0f && inputBounds.bottom <= 400f * 3f)
        assertTrue("Send button must remain visible above keyboard", sendBounds.height > 0f && sendBounds.top > backBounds.bottom)
    }
}
