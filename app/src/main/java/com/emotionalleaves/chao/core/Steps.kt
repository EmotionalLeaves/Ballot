package com.emotionalleaves.chao.core

import kotlin.random.Random

/** One screen in a lesson or review. */
sealed interface Step {
    val item: Item

    /** New item: see it, hear it, read the note. Not graded. */
    data class Teach(override val item: Item) : Step

    /** See and hear the Vietnamese, pick the English. */
    data class PickMeaning(override val item: Item, val options: List<Item>) : Step

    /** See the English, pick the Vietnamese. */
    data class PickVietnamese(override val item: Item, val options: List<Item>) : Step

    /** Only hear it, pick what was said. */
    data class Listen(override val item: Item, val options: List<Item>) : Step

    /** See the English, tap Vietnamese word tiles in order. */
    data class Build(override val item: Item, val tiles: List<String>) : Step

    /** Hear it, type it. Missing tone marks count as "almost". */
    data class TypeIt(override val item: Item) : Step

    /** Say it out loud; speech recognition checks it. */
    data class SayIt(override val item: Item) : Step
}

val Step.graded: Boolean get() = this !is Step.Teach

/**
 * Builds lessons and reviews. Pure code, so the order and choices are testable.
 * [pool] is every item that can be a wrong option (course items plus the learner's own words).
 */
class StepBuilder(private val course: Course, private val pool: List<Item> = course.items) {
    private val keys = Keys()

    fun lesson(lesson: Lesson, rnd: Random, speaking: Boolean): List<Step> {
        val out = mutableListOf<Step>()
        // Teach two, quiz those two, repeat. Short loops keep it from feeling like a wall of words.
        lesson.items.chunked(2).forEach { pair ->
            pair.forEach { out += Step.Teach(it) }
            pair.shuffled(rnd).forEach { out += easy(it, rnd) }
        }
        // Then one harder round over the whole lesson, mixed up.
        lesson.items.shuffled(rnd).forEachIndexed { i, item ->
            out += if (speaking && i % 4 == 3) Step.SayIt(item) else hard(item, rnd)
        }
        return out
    }

    fun review(items: List<Item>, boxes: Map<String, Int>, rnd: Random, speaking: Boolean): List<Step> =
        items.mapIndexed { i, item ->
            val box = boxes[item.id] ?: 1
            when {
                speaking && i % 5 == 4 -> Step.SayIt(item)
                box <= 2 -> easy(item, rnd)
                else -> hard(item, rnd)
            }
        }

    /** A gentler second try after a miss. */
    fun retry(item: Item, rnd: Random): Step = easy(item, rnd)

    fun easy(item: Item, rnd: Random): Step = when (rnd.nextInt(3)) {
        0 -> Step.PickMeaning(item, options(item, rnd))
        1 -> Step.PickVietnamese(item, options(item, rnd))
        else -> Step.Listen(item, options(item, rnd))
    }

    fun hard(item: Item, rnd: Random): Step {
        val choices = buildList {
            if (item.isPhrase && !item.hasBlank) { add(0); add(0) }
            if (!item.hasBlank && item.words.size <= 3) add(1)
            add(2)
            add(3)
        }
        return when (choices[rnd.nextInt(choices.size)]) {
            0 -> Step.Build(item, tiles(item, rnd))
            1 -> Step.TypeIt(item)
            2 -> Step.Listen(item, options(item, rnd))
            else -> Step.PickVietnamese(item, options(item, rnd))
        }
    }

    /** The right item plus up to three wrong ones that can't be mistaken for it, shuffled. */
    fun options(item: Item, rnd: Random, count: Int = 4): List<Item> {
        val near = course.unitOf(item.id)?.lessons?.flatMap { it.items }.orEmpty()
        val wrong = mutableListOf<Item>()
        // Same topic first (harder, more useful), then anything. Stops as soon as there are enough.
        for (c in near.shuffled(rnd).asSequence() + generateSequence { pool[rnd.nextInt(pool.size)] }.take(400)) {
            if (wrong.size >= count - 1) break
            if (!keys.conflicts(item, c) && wrong.none { keys.conflicts(it, c) }) wrong += c
        }
        return (wrong + item).shuffled(rnd)
    }

    fun tiles(item: Item, rnd: Random): List<String> {
        val answer = item.words
        val extra = List(30) { pool[rnd.nextInt(pool.size)] }.flatMap { it.words }
            .filter { it !in answer }
            .distinct()
            .take(if (answer.size >= 5) 3 else 2)
        return (answer + extra).shuffled(rnd)
    }

    /** Caches the normalized forms used for comparing items, so building options stays fast. */
    class Keys {
        private val plain = HashMap<String, String>()
        private val meanings = HashMap<String, Set<String>>()
        fun conflicts(a: Item, b: Item): Boolean =
            a.id == b.id ||
                plain.getOrPut(a.id) { Answers.plain(a.vi) } == plain.getOrPut(b.id) { Answers.plain(b.vi) } ||
                meanings.getOrPut(a.id) { Answers.meanings(a) }.any { it in meanings.getOrPut(b.id) { Answers.meanings(b) } }
    }

    companion object {
        /** True when [a] and [b] are too alike to be offered side by side. */
        fun conflicts(a: Item, b: Item): Boolean = Keys().conflicts(a, b)

        fun buildMatches(picked: List<String>, item: Item): Boolean =
            picked.joinToString(" ") == item.words.joinToString(" ")
    }
}
