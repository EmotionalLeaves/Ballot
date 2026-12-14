package com.emotionalleaves.chao.data

import com.emotionalleaves.chao.core.Progress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Saves progress as one small JSON file. Writes go to a temp file first and are then renamed, and the previous
 * good copy is kept as a .bak, so a crash mid-write can never wipe progress.
 */
class Store(dir: File) {
    private val file = File(dir, "progress.json")
    private val backup = File(dir, "progress.json.bak")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val state = MutableStateFlow(load())
    val progress: StateFlow<Progress> = state.asStateFlow()

    private fun read(f: File): Progress? = runCatching {
        if (f.exists()) json.decodeFromString(Progress.serializer(), f.readText()) else null
    }.getOrNull()

    private fun load(): Progress = migrate(read(file) ?: read(backup) ?: Progress())

    private fun migrate(p: Progress): Progress = p // Version 1 is the first; future versions migrate here.

    @Synchronized
    fun update(change: (Progress) -> Progress) {
        val next = change(state.value)
        if (next == state.value) return
        state.value = next
        save(next)
    }

    private fun save(p: Progress) {
        runCatching {
            val tmp = File(file.parentFile, "progress.json.tmp")
            tmp.writeText(json.encodeToString(Progress.serializer(), p))
            if (file.exists()) file.copyTo(backup, overwrite = true)
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        }
    }
}
