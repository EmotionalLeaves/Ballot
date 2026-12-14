package com.emotionalleaves.chao.core

import java.text.Normalizer

enum class Grade { Right, AlmostTones, Wrong }

/** Compares what the learner typed or said with the answer, and knows when only tone marks are off. */
object Answers {
    private val notLetters = Regex("[^\\p{L}\\p{N}\\s']")
    private val spaces = Regex("\\s+")
    private val marks = Regex("\\p{Mn}+")

    /** Lowercase, NFC, punctuation removed, single spaces. Keeps tone marks. */
    fun norm(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFC).lowercase()
            .replace('’', '\'')
            .replace(notLetters, " ")
            .trim()
            .replace(spaces, " ")

    /** [norm] with every tone and vowel mark removed, and đ treated as d. */
    fun plain(s: String): String =
        Normalizer.normalize(norm(s), Normalizer.Form.NFD)
            .replace(marks, "")
            .replace('đ', 'd')

    fun tokens(s: String): List<String> = norm(s).split(' ').filter { it.isNotBlank() }

    fun gradeVietnamese(input: String, answer: String, strictTones: Boolean): Grade {
        val a = norm(answer.replace("…", ""))
        val i = norm(input)
        if (i.isEmpty()) return Grade.Wrong
        if (i == a) return Grade.Right
        if (plain(i) == plain(a)) return if (strictTones) Grade.Wrong else Grade.AlmostTones
        return Grade.Wrong
    }

    /** Best grade across several speech-recognition guesses. */
    fun gradeHeard(heard: List<String>, answer: String): Grade {
        val grades = heard.map { gradeVietnamese(it, answer, strictTones = false) }
        return when {
            Grade.Right in grades -> Grade.Right
            Grade.AlmostTones in grades -> Grade.AlmostTones
            else -> Grade.Wrong
        }
    }

    /** All English strings that count as a meaning of [item], normalized. */
    fun meanings(item: Item): Set<String> {
        val base = item.en.split(" / ", "/", ", ").map { norm(it.replace(Regex("\\(.*?\\)"), "")) }
        return (listOf(norm(item.en.replace(Regex("\\(.*?\\)"), ""))) + base + item.alt.map(::norm))
            .filter { it.isNotBlank() }.toSet()
    }
}
