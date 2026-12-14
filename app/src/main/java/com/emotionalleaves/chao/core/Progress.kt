package com.emotionalleaves.chao.core

import kotlinx.serialization.Serializable

/** A word the learner picked up from a real person. */
@Serializable
data class MyWord(val id: String, val vi: String, val en: String, val note: String = "") {
    fun asItem() = Item(id = id, vi = vi, en = en, note = note.ifBlank { null })
}

@Serializable
data class Settings(
    val speaking: Boolean = true,
    val strictTones: Boolean = false,
    val autoplay: Boolean = true,
    val speechRate: Float = 0.9f,
    val dismissedUpdate: String = "",
)

/** Everything saved on the phone. Bump [version] and migrate in Store if a field's meaning ever changes. */
@Serializable
data class Progress(
    val version: Int = 1,
    val cards: Map<String, CardState> = emptyMap(),
    val doneLessons: Set<String> = emptySet(),
    val myWords: List<MyWord> = emptyList(),
    val streak: Int = 0,
    val lastDay: Long = -1,
    val todayCount: Int = 0,
    val settings: Settings = Settings(),
) {
    fun todayCountOn(today: Long) = if (lastDay == today) todayCount else 0
    fun streakOn(today: Long) = if (lastDay == today || lastDay == today - 1) streak else 0

    /** Record a finished session of [answered] graded answers. */
    fun practiced(today: Long, answered: Int): Progress = when (lastDay) {
        today -> copy(todayCount = todayCount + answered)
        today - 1 -> copy(streak = streak + 1, lastDay = today, todayCount = answered)
        else -> copy(streak = 1, lastDay = today, todayCount = answered)
    }

    fun nextLesson(course: Course): Lesson? = course.lessons.firstOrNull { it.id !in doneLessons }

    fun unitDone(unit: CourseUnit) = unit.lessons.count { it.id in doneLessons }
}
