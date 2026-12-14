package com.emotionalleaves.chao

import com.emotionalleaves.chao.core.Answers
import com.emotionalleaves.chao.core.Course
import com.emotionalleaves.chao.core.CourseText
import com.emotionalleaves.chao.core.StepBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the real course text that ships in the app. */
class CourseTest {
    companion object {
        val course: Course by lazy {
            val dir = File("src/main/assets/course")
            CourseText.parse(dir.listFiles()!!.filter { it.name.endsWith(".txt") }.sortedBy { it.name }.map { it.readText() }, File("src/main/assets/phrasebook.txt").readText())
        }
    }

    @Test fun parsesAndIsBig() {
        println("units=${course.units.size} lessons=${course.lessons.size} items=${course.items.size}")
        assertTrue(course.items.size >= 1200)
        assertTrue(course.lessons.size >= 100)
    }

    @Test fun idsAreUnique() {
        val ids = course.items.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val lessonIds = course.lessons.map { it.id }
        assertEquals(lessonIds.size, lessonIds.toSet().size)
    }

    @Test fun noRealDuplicates() {
        // The same Vietnamese may appear twice only with a different meaning (thứ hai = second, Monday).
        val dupes = course.items.groupBy { Answers.norm(it.vi) }.filter { it.value.size > 1 }.flatMap { (vi, list) ->
            list.indices.flatMap { i -> (i + 1 until list.size).map { j -> list[i] to list[j] } }
                .filter { (a, b) -> Answers.meanings(a).intersect(Answers.meanings(b)).isNotEmpty() }
                .map { (a, b) -> "$vi: ${a.en} / ${b.en}" }
        }
        assertTrue("Duplicates: $dupes", dupes.isEmpty())
    }

    @Test fun lessonsHaveEnoughItemsForChoices() {
        course.lessons.forEach { assertTrue("${it.title} too small", it.items.size >= 4) }
    }

    @Test fun everyItemHasThreeSafeWrongOptions() {
        val b = StepBuilder(course)
        val rnd = kotlin.random.Random(1)
        course.items.forEach { item ->
            val opts = b.options(item, rnd)
            assertEquals("options for ${item.vi}", 4, opts.size)
            assertEquals(1, opts.count { it.id == item.id })
            opts.filter { it.id != item.id }.forEach { assertTrue(!StepBuilder.conflicts(item, it)) }
        }
    }

    @Test fun phrasebookResolves() {
        assertTrue(course.phrasebook.size >= 6)
        course.phrasebook.flatMap { it.ids }.forEach { assertTrue(course.item(it) != null) }
    }

    @Test fun textIsClean() {
        course.items.forEach { i ->
            assertTrue("slash in vi: ${i.vi}", !i.vi.contains('/'))
            assertTrue("double space: ${i.vi}", !i.vi.contains("  "))
            assertTrue("empty en: ${i.vi}", i.en.isNotBlank())
        }
    }

    @Test fun lessonStepsCoverEveryItem() {
        val b = StepBuilder(course)
        course.lessons.forEach { l ->
            val steps = b.lesson(l, kotlin.random.Random(2), speaking = true)
            l.items.forEach { item -> assertTrue(steps.count { it.item.id == item.id } >= 3) }
        }
    }
}
