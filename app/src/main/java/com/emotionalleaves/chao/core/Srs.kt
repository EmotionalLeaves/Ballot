package com.emotionalleaves.chao.core

import kotlinx.serialization.Serializable

/** Where one item stands in spaced review. Days are epoch days (LocalDate.toEpochDay). */
@Serializable
data class CardState(
    val box: Int = 1,
    val due: Long = 0,
    val seen: Int = 0,
    val misses: Int = 0,
)

/**
 * A simple Leitner schedule. Each right answer moves a card up a box and waits longer before it comes back;
 * a miss sends it back to box 1 so it returns tomorrow. Easy to reason about and hard to break.
 */
object Srs {
    /** Days to wait after landing in each box. Index = box. */
    val intervals = intArrayOf(0, 1, 2, 4, 7, 14, 30, 60, 120)
    val maxBox = intervals.size - 1
    const val SESSION_SIZE = 15

    fun learned(today: Long): CardState = CardState(box = 1, due = today + intervals[1], seen = 1)

    fun answer(card: CardState, grade: Grade, today: Long): CardState = when (grade) {
        Grade.Wrong -> card.copy(box = 1, due = today + 1, seen = card.seen + 1, misses = card.misses + 1)
        else -> {
            val box = (card.box + 1).coerceAtMost(maxBox)
            card.copy(box = box, due = today + intervals[box], seen = card.seen + 1)
        }
    }

    fun isDue(card: CardState, today: Long) = card.due <= today

    /** Due ids, most overdue and weakest first. */
    fun dueIds(cards: Map<String, CardState>, today: Long): List<String> =
        cards.filter { isDue(it.value, today) }
            .entries.sortedWith(compareBy({ it.value.due }, { it.value.box }))
            .map { it.key }
}
