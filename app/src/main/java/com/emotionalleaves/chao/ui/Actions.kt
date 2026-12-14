package com.emotionalleaves.chao.ui

import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.Lesson
import com.emotionalleaves.chao.core.Srs
import com.emotionalleaves.chao.core.StepBuilder
import kotlin.random.Random

private fun AppState.speakingOn() = store.progress.value.settings.speaking && canListen

private fun AppState.builder() = StepBuilder(course, allItems(store.progress.value))

fun AppState.startLesson(lesson: Lesson) {
    val rnd = Random(System.nanoTime())
    val b = builder()
    session = Session(Kind.LessonRun(lesson.id, lesson.title), b.lesson(lesson, rnd, speakingOn()), b, rnd, tip = lesson.tip)
}

fun AppState.dueItems(): List<Item> {
    val p = store.progress.value
    return Srs.dueIds(p.cards, today()).mapNotNull { item(it, p) }
}

/** Starts a review of what's due. Returns false if nothing is due. */
fun AppState.startReview(): Boolean {
    val items = dueItems().take(Srs.SESSION_SIZE)
    if (items.isEmpty()) return false
    val p = store.progress.value
    val rnd = Random(System.nanoTime())
    val b = builder()
    session = Session(Kind.Review, b.review(items, p.cards.mapValues { it.value.box }, rnd, speakingOn()), b, rnd)
    return true
}

/** Extra practice: the words missed most and the newest, even if they aren't due. */
fun AppState.startPractice(onlyIds: Collection<String>? = null): Boolean {
    val p = store.progress.value
    val rnd = Random(System.nanoTime())
    val pool = p.cards.filterKeys { onlyIds == null || it in onlyIds }
    val ids = pool.entries
        .sortedWith(compareByDescending<Map.Entry<String, com.emotionalleaves.chao.core.CardState>> { it.value.misses }.thenBy { it.value.box })
        .take(40).shuffled(rnd).take(12).map { it.key }
    val items = ids.mapNotNull { item(it, p) }
    if (items.isEmpty()) return false
    val b = builder()
    session = Session(Kind.Practice, b.review(items, p.cards.mapValues { it.value.box }, rnd, speakingOn()), b, rnd)
    return true
}
