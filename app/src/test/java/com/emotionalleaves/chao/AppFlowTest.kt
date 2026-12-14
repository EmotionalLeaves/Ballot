package com.emotionalleaves.chao

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasSetTextAction
import com.emotionalleaves.chao.core.CardState
import com.emotionalleaves.chao.core.Step
import com.emotionalleaves.chao.ui.AppState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Drives the real app like a person would: a whole lesson, a review, and every tab. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AppFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun has(text: String, substring: Boolean = false) =
        rule.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()

    private fun SemanticsNodeInteractionsProvider.tap(text: String, substring: Boolean = false) =
        onAllNodesWithText(text, substring = substring).onFirst().scrollAndClick()

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.scrollAndClick() {
        try { performScrollTo() } catch (_: Throwable) { }
        performClick()
    }

    /** Answers whatever step is on screen correctly, then continues. Returns false when the session is over. */
    private fun answerCurrent(app: AppState): Boolean {
        val s = app.session ?: return false
        if (s.finished) return false
        if (s.showTip) { rule.tap("Start"); rule.waitForIdle(); return true }
        val step = s.current ?: return false
        when (step) {
            is Step.Teach -> rule.tap("Got it")
            is Step.PickMeaning -> rule.tap(step.item.en)
            is Step.PickVietnamese, is Step.Listen -> rule.onAllNodesWithText(step.item.vi).onLast().scrollAndClick()
            is Step.Build -> {
                step.item.words.forEach { w -> rule.onAllNodesWithText(w).onLast().scrollAndClick(); rule.waitForIdle() }
                rule.tap("Check")
            }
            is Step.TypeIt -> {
                rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(step.item.vi)
                rule.tap("Check")
            }
            is Step.SayIt -> rule.tap("Skip speaking for now")
        }
        rule.waitForIdle()
        if (step !is Step.Teach && step !is Step.SayIt) {
            val g = s.feedback?.grade
            assertTrue("Expected a right answer for ${step::class.simpleName} ${step.item.vi}, got $g", g != null && g != com.emotionalleaves.chao.core.Grade.Wrong)
            rule.tap("Continue")
        }
        rule.waitForIdle()
        return true
    }

    @Test fun wholeAppWorks() {
        val app = AppState.get(rule.activity)
        rule.onNodeWithText("Chào").assertIsDisplayed()

        // First lesson, start to finish.
        rule.tap("Next lesson:", substring = true)
        rule.waitForIdle()
        var guard = 0
        while (answerCurrent(app) && guard++ < 80) Unit
        rule.onNodeWithText("Lesson done").assertIsDisplayed()
        rule.tap("Done")
        rule.waitForIdle()
        val p = app.store.progress.value
        assertTrue(p.doneLessons.isNotEmpty())
        assertTrue(p.cards.size >= 6)

        // Make everything due and review it.
        app.store.update { it.copy(cards = it.cards.mapValues { (_, c) -> c.copy(due = 0, box = 3) }) }
        rule.waitForIdle()
        rule.tap("Review", substring = true)
        rule.waitForIdle()
        guard = 0
        while (answerCurrent(app) && guard++ < 80) Unit
        rule.onNodeWithText("Review done").assertIsDisplayed()
        rule.tap("Done")
        rule.waitForIdle()

        // Talk: search, add a word, show big.
        rule.tap("Talk")
        rule.waitForIdle()
        rule.onNodeWithText("Show your friend").assertIsDisplayed()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("thank")
        rule.waitForIdle()
        assertTrue(has("Cảm ơn"))
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("zzzzqq")
        rule.waitForIdle()
        rule.tap("Add a word")
        rule.waitForIdle()
        rule.onNode(hasSetTextAction() and androidx.compose.ui.test.hasText("Vietnamese")).performTextInput("chó cưng")
        rule.onNode(hasSetTextAction() and androidx.compose.ui.test.hasText("Meaning in English")).performTextInput(" pet dog")
        rule.tap("Save")
        rule.waitForIdle()
        assertTrue(app.store.progress.value.myWords.any { it.vi == "chó cưng" })
        assertTrue(app.store.progress.value.cards.keys.any { it.startsWith("my-") })

        // Guide tabs.
        rule.tap("Guide")
        rule.waitForIdle()
        listOf("Sounds", "I and you", "North & South", "Tones").forEach { rule.tap(it); rule.waitForIdle() }
        assertTrue(has("ngang", substring = true))

        // Settings.
        rule.tap("Learn")
        rule.waitForIdle()
        tapDescription("Settings")
        assertTrue(has("Speaking speed"))
    }

    private fun tapDescription(desc: String) {
        rule.onAllNodes(androidx.compose.ui.test.hasContentDescription(desc)).onFirst().performClick()
        rule.waitForIdle()
    }
}
