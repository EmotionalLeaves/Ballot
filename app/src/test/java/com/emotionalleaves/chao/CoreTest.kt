package com.emotionalleaves.chao

import com.emotionalleaves.chao.core.Answers
import com.emotionalleaves.chao.core.CardState
import com.emotionalleaves.chao.core.CourseText
import com.emotionalleaves.chao.core.Grade
import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.Progress
import com.emotionalleaves.chao.core.Srs
import com.emotionalleaves.chao.core.StepBuilder
import com.emotionalleaves.chao.core.Versions
import com.emotionalleaves.chao.data.Store
import com.emotionalleaves.chao.data.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class CoreTest {
    @Test fun gradesTones() {
        assertEquals(Grade.Right, Answers.gradeVietnamese("Cảm ơn", "Cảm ơn", false))
        assertEquals(Grade.Right, Answers.gradeVietnamese("  cảm   ơn! ", "Cảm ơn", false))
        assertEquals(Grade.AlmostTones, Answers.gradeVietnamese("cam on", "Cảm ơn", false))
        assertEquals(Grade.Wrong, Answers.gradeVietnamese("cam on", "Cảm ơn", true))
        assertEquals(Grade.AlmostTones, Answers.gradeVietnamese("di", "đi", false))
        assertEquals(Grade.Wrong, Answers.gradeVietnamese("xin chao", "Cảm ơn", false))
        assertEquals(Grade.Wrong, Answers.gradeVietnamese("", "Cảm ơn", false))
    }

    @Test fun decomposedInputStillMatches() {
        val nfd = java.text.Normalizer.normalize("Cảm ơn", java.text.Normalizer.Form.NFD)
        assertEquals(Grade.Right, Answers.gradeVietnamese(nfd, "Cảm ơn", true))
    }

    @Test fun heardPicksBest() {
        assertEquals(Grade.Right, Answers.gradeHeard(listOf("cam on", "cảm ơn"), "Cảm ơn"))
        assertEquals(Grade.AlmostTones, Answers.gradeHeard(listOf("cám ơn"), "Cảm ơn"))
    }

    @Test fun srsMovesUpAndResets() {
        var c = Srs.learned(100)
        assertEquals(101, c.due)
        c = Srs.answer(c, Grade.Right, 101)
        assertEquals(2, c.box); assertEquals(103, c.due)
        c = Srs.answer(c, Grade.AlmostTones, 103)
        assertEquals(3, c.box)
        c = Srs.answer(c, Grade.Wrong, 107)
        assertEquals(1, c.box); assertEquals(108, c.due); assertEquals(1, c.misses)
        repeat(20) { c = Srs.answer(c, Grade.Right, 200) }
        assertEquals(Srs.maxBox, c.box)
    }

    @Test fun dueOrder() {
        val cards = mapOf("a" to CardState(box = 3, due = 5), "b" to CardState(box = 1, due = 5), "c" to CardState(due = 9), "d" to CardState(due = 2))
        assertEquals(listOf("d", "b", "a"), Srs.dueIds(cards, 5))
    }

    @Test fun streaks() {
        var p = Progress()
        p = p.practiced(10, 5)
        assertEquals(1, p.streak); assertEquals(5, p.todayCountOn(10))
        p = p.practiced(10, 3)
        assertEquals(8, p.todayCountOn(10))
        p = p.practiced(11, 1)
        assertEquals(2, p.streak); assertEquals(2, p.streakOn(12)); assertEquals(0, p.streakOn(13))
        p = p.practiced(15, 1)
        assertEquals(1, p.streak)
    }

    @Test fun versions() {
        assertTrue(Versions.isNewer("v1.0.1", "1.0.0"))
        assertTrue(Versions.isNewer("v1.1.0", "1.0.9"))
        assertFalse(Versions.isNewer("v1.0.0", "1.0.0"))
        assertFalse(Versions.isNewer("v0.3.5", "1.0.0"))
        assertTrue(Versions.isNewer("v1.0.0", "1.0.0-dev").not())
    }

    @Test fun updaterParses() {
        val body = """{"tag_name":"v1.2.0","html_url":"https://x/r","body":"## Notes\n- Faster reviews\n","assets":[{"name":"Chao-1.2.0.apk.sha256","browser_download_url":"https://x/s"},{"name":"Chao-1.2.0.apk","browser_download_url":"https://x/a.apk"}]}"""
        val u = Updater.parse(body, "1.0.0")!!
        assertEquals("1.2.0", u.version); assertEquals("https://x/a.apk", u.apkUrl); assertEquals("Faster reviews", u.notes)
        assertNull(Updater.parse(body, "1.2.0"))
    }

    @Test fun parserFormat() {
        val c = CourseText.parse(listOf("@ S\n# U | blurb\n> unit tip\n## L\n> lesson tip\nmột | one | note | 1; uno\nhai | two\nba | three\nbốn | four"), "# G\nhai")
        assertEquals("S", c.units[0].section)
        assertEquals("unit tip", c.units[0].tip)
        assertEquals("lesson tip", c.lessons[0].tip)
        assertEquals(listOf("1", "uno"), c.items[0].alt)
        assertEquals("note", c.items[0].note)
        assertEquals(listOf("hai"), c.phrasebook[0].ids)
    }

    @Test fun buildCheck() {
        val item = Item("x", "Tôi đi làm", "I go to work")
        assertTrue(StepBuilder.buildMatches(listOf("tôi", "đi", "làm"), item))
        assertFalse(StepBuilder.buildMatches(listOf("đi", "tôi", "làm"), item))
    }

    @Test fun storeSurvivesCorruption() {
        val dir = Files.createTempDirectory("chao").toFile()
        val s = Store(dir)
        s.update { it.copy(streak = 3) }
        s.update { it.copy(streak = 4) }
        assertEquals(4, Store(dir).progress.value.streak)
        java.io.File(dir, "progress.json").writeText("{broken")
        assertEquals(3, Store(dir).progress.value.streak) // falls back to the backup copy
    }
}
