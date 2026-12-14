package com.emotionalleaves.chao.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.emotionalleaves.chao.core.CardState
import com.emotionalleaves.chao.core.Grade
import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.Progress
import com.emotionalleaves.chao.core.Srs
import com.emotionalleaves.chao.core.Step
import com.emotionalleaves.chao.core.StepBuilder
import com.emotionalleaves.chao.core.graded
import kotlin.random.Random

sealed interface Kind {
    data class LessonRun(val lessonId: String, val title: String) : Kind
    data object Review : Kind
    /** Extra practice when nothing is due. Only misses change the schedule. */
    data object Practice : Kind
}

data class Feedback(val grade: Grade, val heard: String? = null)

/** One lesson or review in progress. Mistakes come back at the end, gently, with no lives to lose. */
class Session(
    val kind: Kind,
    steps: List<Step>,
    private val builder: StepBuilder,
    private val rnd: Random,
    val tip: String? = null,
) {
    /** A lesson's grammar tip shows once, before the first step. */
    var showTip by mutableStateOf(tip != null)
    val queue = mutableStateListOf<Step>().apply { addAll(steps) }
    var index by mutableIntStateOf(0)
        private set
    var feedback by mutableStateOf<Feedback?>(null)
        private set
    var finished by mutableStateOf(false)
        private set
    var saved = false

    private val first = mutableMapOf<String, Grade>()
    private val items = mutableMapOf<String, Item>()
    private val retries = mutableMapOf<String, Int>()

    val current: Step? get() = queue.getOrNull(index)
    val progress: Float get() = if (queue.isEmpty()) 1f else index.toFloat() / queue.size
    val answered: Int get() = first.size
    val rightFirstTime: Int get() = first.values.count { it != Grade.Wrong }
    val missedItems: List<Item> get() = first.filterValues { it == Grade.Wrong }.keys.mapNotNull { items[it] }

    fun grade(g: Grade, heard: String? = null) {
        val step = current ?: return
        if (feedback != null) return
        items[step.item.id] = step.item
        first.putIfAbsent(step.item.id, g)
        feedback = Feedback(g, heard)
    }

    /** Skips a speaking step without counting it either way. */
    fun skip() {
        feedback = null
        advance()
    }

    fun next() {
        val step = current ?: return
        val f = feedback
        if (step.graded && f == null) return
        if (f?.grade == Grade.Wrong) {
            val n = retries[step.item.id] ?: 0
            if (n < 2) {
                retries[step.item.id] = n + 1
                queue.add(builder.retry(step.item, rnd))
            }
        }
        feedback = null
        advance()
    }

    private fun advance() {
        if (index + 1 >= queue.size) {
            index = queue.size
            finished = true
        } else {
            index++
        }
    }

    /** Folds the results into saved progress. Safe to call on a half-done session; it only counts what was answered. */
    fun applyTo(p: Progress, today: Long): Progress {
        val cards = p.cards.toMutableMap()
        first.forEach { (id, g) ->
            val old = cards[id]
            cards[id] = when {
                old == null -> if (g == Grade.Wrong) CardState(box = 1, due = today, seen = 1, misses = 1) else Srs.learned(today)
                kind is Kind.Practice -> if (g == Grade.Wrong) Srs.answer(old, g, today) else old.copy(seen = old.seen + 1)
                else -> Srs.answer(old, g, today)
            }
        }
        var next = p.copy(cards = cards)
        if (finished && kind is Kind.LessonRun) next = next.copy(doneLessons = next.doneLessons + kind.lessonId)
        if (answered > 0) next = next.practiced(today, answered)
        return next
    }
}
