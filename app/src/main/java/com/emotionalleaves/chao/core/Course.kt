package com.emotionalleaves.chao.core

/** One thing to learn: a word or a phrase. */
data class Item(
    val id: String,
    val vi: String,
    val en: String,
    val note: String? = null,
    /** Other English meanings that also count as right. */
    val alt: List<String> = emptyList(),
) {
    val words: List<String> get() = Answers.tokens(vi)
    val isPhrase: Boolean get() = words.size >= 3
    /** Phrases with a blank (like "Tên tôi là …") can't be built from tiles or typed exactly. */
    val hasBlank: Boolean get() = vi.contains('…')
}

data class Lesson(val id: String, val title: String, val items: List<Item>, val tip: String? = null)

data class CourseUnit(
    val id: String,
    val title: String,
    val blurb: String,
    val lessons: List<Lesson>,
    val section: String = "",
    val tip: String? = null,
)

data class PhraseGroup(val title: String, val ids: List<String>)

data class Course(val units: List<CourseUnit>, val phrasebook: List<PhraseGroup> = emptyList()) {
    val lessons: List<Lesson> by lazy { units.flatMap { it.lessons } }
    val items: List<Item> by lazy { lessons.flatMap { it.items } }
    val sections: List<String> by lazy { units.map { it.section }.distinct() }
    private val byId: Map<String, Item> by lazy { items.associateBy { it.id } }
    private val unitOfItem: Map<String, CourseUnit> by lazy {
        units.flatMap { u -> u.lessons.flatMap { l -> l.items.map { it.id to u } } }.toMap()
    }
    private val unitOfLesson: Map<String, CourseUnit> by lazy {
        units.flatMap { u -> u.lessons.map { it.id to u } }.toMap()
    }

    fun item(id: String): Item? = byId[id]
    fun unitOf(itemId: String): CourseUnit? = unitOfItem[itemId]
    fun unitOfLesson(lessonId: String): CourseUnit? = unitOfLesson[lessonId]
    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }
}

/**
 * Reads the course from plain text, which is far easier to write and check than JSON.
 *
 *     @ Section title
 *     # Unit title | one-line blurb
 *     > a tip for the unit (or for the lesson, when it follows a ## line)
 *     ## Lesson title
 *     Vietnamese | English | optional note | other accepted English; separated by semicolons
 *
 * Blank lines and lines starting with // are ignored. Ids come from the titles and the Vietnamese, so they
 * stay the same as long as the text does.
 */
object CourseText {
    class Problem(message: String) : IllegalArgumentException(message)

    fun slug(s: String): String =
        Answers.plain(s).replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "x" }

    fun parse(files: List<String>, phrasebook: String = ""): Course {
        val units = mutableListOf<CourseUnit>()
        val usedIds = mutableSetOf<String>()
        val usedUnitIds = mutableSetOf<String>()
        var section = ""

        var unitTitle: String? = null
        var unitBlurb = ""
        var unitTip: String? = null
        var unitId = ""
        val lessons = mutableListOf<Lesson>()

        var lessonTitle: String? = null
        var lessonTip: String? = null
        val items = mutableListOf<Item>()

        fun closeLesson() {
            val t = lessonTitle ?: return
            if (items.isEmpty()) throw Problem("Lesson \"$t\" has no items")
            lessons += Lesson("$unitId-${lessons.size + 1}", t, items.toList(), lessonTip)
            items.clear(); lessonTitle = null; lessonTip = null
        }

        fun closeUnit() {
            closeLesson()
            val t = unitTitle ?: return
            if (lessons.isEmpty()) throw Problem("Unit \"$t\" has no lessons")
            units += CourseUnit(unitId, t, unitBlurb, lessons.toList(), section, unitTip)
            lessons.clear(); unitTitle = null; unitTip = null
        }

        files.forEach { text ->
            text.lineSequence().forEachIndexed { n, raw ->
                val line = raw.trim()
                when {
                    line.isEmpty() || line.startsWith("//") -> Unit
                    line.startsWith("@") -> { closeUnit(); section = line.removePrefix("@").trim() }
                    line.startsWith("##") -> {
                        closeLesson()
                        if (unitTitle == null) throw Problem("Lesson outside a unit on line ${n + 1}: $line")
                        lessonTitle = line.removePrefix("##").trim()
                    }
                    line.startsWith("#") -> {
                        closeUnit()
                        val parts = line.removePrefix("#").split("|").map { it.trim() }
                        unitTitle = parts[0]
                        unitBlurb = parts.getOrElse(1) { "" }
                        var id = slug(parts[0]).take(32)
                        while (!usedUnitIds.add(id)) id += "x"
                        unitId = id
                    }
                    line.startsWith(">") -> {
                        val tip = line.removePrefix(">").trim()
                        if (lessonTitle != null) lessonTip = listOfNotNull(lessonTip, tip).joinToString(" ")
                        else unitTip = listOfNotNull(unitTip, tip).joinToString(" ")
                    }
                    else -> {
                        if (lessonTitle == null) throw Problem("Item outside a lesson on line ${n + 1}: $line")
                        val p = line.split("|").map { it.trim() }
                        if (p.size < 2 || p[0].isEmpty() || p[1].isEmpty()) throw Problem("Bad item on line ${n + 1}: $line")
                        val base = slug(p[0]).take(48)
                        var id = base
                        var n = 2
                        while (!usedIds.add(id)) id = "$base~${n++}"
                        items += Item(
                            id = id,
                            vi = p[0],
                            en = p[1],
                            note = p.getOrNull(2)?.takeIf { it.isNotBlank() },
                            alt = p.getOrNull(3)?.split(";")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty(),
                        )
                    }
                }
            }
            closeUnit()
        }

        val course = Course(units.toList())
        return course.copy(phrasebook = parsePhrasebook(phrasebook, course))
    }

    private fun parsePhrasebook(text: String, course: Course): List<PhraseGroup> {
        val byVi = course.items.groupBy { Answers.norm(it.vi) }
        val groups = mutableListOf<PhraseGroup>()
        var title: String? = null
        val ids = mutableListOf<String>()
        fun close() { title?.let { groups += PhraseGroup(it, ids.toList()) }; ids.clear() }
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("//") }.forEach { line ->
            if (line.startsWith("#")) { close(); title = line.removePrefix("#").trim() }
            else {
                val item = byVi[Answers.norm(line)]?.first() ?: throw Problem("Phrasebook line not in the course: $line")
                ids += item.id
            }
        }
        close()
        return groups
    }
}
