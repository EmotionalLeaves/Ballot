package com.emotionalleaves.chao.ui

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.emotionalleaves.chao.audio.Speaker
import com.emotionalleaves.chao.core.Course
import com.emotionalleaves.chao.core.CourseText
import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.Progress
import com.emotionalleaves.chao.data.Store
import com.emotionalleaves.chao.data.Update
import java.time.LocalDate

/** App-wide state. Lives as long as the process, so turning the phone doesn't lose a lesson in progress. */
class AppState private constructor(context: Context) {
    val course: Course = context.assets.let { a ->
        fun read(path: String) = a.open(path).bufferedReader().use { it.readText() }
        CourseText.parse(a.list("course").orEmpty().sorted().map { read("course/$it") }, read("phrasebook.txt"))
    }
    val store = Store(context.filesDir)
    val speaker = Speaker(context)
    val canListen: Boolean = runCatching {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).resolveActivity(context.packageManager) != null
    }.getOrDefault(false)

    var tab by mutableIntStateOf(0)
    var session by mutableStateOf<Session?>(null)
    var showing by mutableStateOf<Item?>(null)
    var settingsOpen by mutableStateOf(false)
    var update by mutableStateOf<Update?>(null)
    var updateChecked = false

    init {
        speaker.rate = store.progress.value.settings.speechRate
    }

    fun today(): Long = LocalDate.now().toEpochDay()

    fun allItems(p: Progress): List<Item> = course.items + p.myWords.map { it.asItem() }

    fun item(id: String, p: Progress): Item? = course.item(id) ?: p.myWords.firstOrNull { it.id == id }?.asItem()

    fun say(text: String, slow: Boolean = false) = speaker.say(text, slow)

    companion object {
        @Volatile private var instance: AppState? = null
        fun get(context: Context): AppState =
            instance ?: synchronized(this) { instance ?: AppState(context.applicationContext).also { instance = it } }
    }
}
