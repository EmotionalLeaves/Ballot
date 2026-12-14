package com.emotionalleaves.chao.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emotionalleaves.chao.BuildConfig
import com.emotionalleaves.chao.audio.Speaker
import com.emotionalleaves.chao.audio.Voice
import com.emotionalleaves.chao.core.Progress
import com.emotionalleaves.chao.core.Settings
import com.emotionalleaves.chao.data.Updater
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(app: AppState, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val p by app.store.progress.collectAsStateWithLifecycle()
    val voice by app.speaker.voice.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var updateMsg by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    fun set(change: (Settings) -> Settings) = app.store.update { it.copy(settings = change(it.settings)) }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Text("Settings", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                SectionTitle("Practice")
                Toggle("Speaking exercises", if (app.canListen) "Say words out loud and the phone checks you." else "Speech recognition isn't available on this phone.", p.settings.speaking && app.canListen, enabled = app.canListen) { v -> set { it.copy(speaking = v) } }
                Toggle("Strict tone marks", "When typing, missing tone marks count as wrong.", p.settings.strictTones) { v -> set { it.copy(strictTones = v) } }
                Toggle("Play audio automatically", "Speak each new word as it appears.", p.settings.autoplay) { v -> set { it.copy(autoplay = v) } }

                SectionTitle("Voice")
                Text(
                    when (voice) {
                        Voice.Ready -> "Vietnamese voice is ready."
                        Voice.Loading -> "Checking the voice…"
                        Voice.Missing -> "The Vietnamese voice isn't installed yet."
                        Voice.NoEngine -> "No text-to-speech engine found. Install \"Speech Services by Google\" from the Play Store."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                Text("Speaking speed", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = p.settings.speechRate,
                    onValueChange = { v -> app.speaker.rate = v; set { it.copy(speechRate = v) } },
                    onValueChangeFinished = { app.say("Xin chào, bạn khỏe không?") },
                    valueRange = 0.5f..1.3f,
                )
                FilledTonalButton(onClick = { Speaker.openInstall(context) }) { Text("Voice settings") }
                Text(
                    "To get the voice: in Voice settings, pick Google's engine, then Install voice data, then Vietnamese.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )

                SectionTitle("Updates")
                Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(onClick = {
                    updateMsg = "Checking…"
                    scope.launch {
                        val u = Updater.check(BuildConfig.UPDATE_REPO, BuildConfig.VERSION_NAME)
                        app.update = u
                        updateMsg = if (u == null) "You have the newest version." else "Version ${u.version} is ready. Opening the download…"
                        if (u != null) openUrl(context, u.apkUrl)
                    }
                }) { Text("Check for updates") }
                updateMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
                Text(
                    "Updates install over this app and keep your progress. The first time, Android asks you to allow installing from your browser; say yes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )

                SectionTitle("Progress")
                Text(
                    "${p.cards.size} words learned · ${p.doneLessons.size} of ${app.course.lessons.size} lessons · ${p.myWords.size} of your own words",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmReset = true }) { Text("Start over", color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Start over?") },
            text = { Text("This clears lessons and reviews. Your own words and settings stay.") },
            confirmButton = {
                TextButton(onClick = {
                    app.store.update { Progress(myWords = it.myWords, settings = it.settings) }
                    confirmReset = false
                }) { Text("Start over", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Toggle(title: String, body: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}
