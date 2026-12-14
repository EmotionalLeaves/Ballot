package com.emotionalleaves.chao.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emotionalleaves.chao.core.Answers
import com.emotionalleaves.chao.core.Grade
import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.Step
import com.emotionalleaves.chao.core.StepBuilder

@Composable
fun SessionScreen(app: AppState, s: Session, onClose: () -> Unit) {
    val progress by app.store.progress.collectAsStateWithLifecycle()
    var confirmQuit by remember { mutableStateOf(false) }

    fun close() {
        if (!s.saved) {
            s.saved = true
            app.store.update { s.applyTo(it, app.today()) }
        }
        onClose()
    }

    BackHandler { if (s.finished || s.answered == 0) close() else confirmQuit = true }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (s.finished || s.answered == 0) close() else confirmQuit = true }) {
                Icon(Icons.Rounded.Close, contentDescription = "Close")
            }
            LinearProgressIndicator(
                progress = { if (s.showTip) 0f else s.progress },
                modifier = Modifier.weight(1f).height(10.dp).padding(end = 16.dp),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                drawStopIndicator = {},
            )
        }

        when {
            s.finished -> Finished(app, s, onDone = { close() })
            s.showTip -> TipCard(s.tip.orEmpty()) { s.showTip = false }
            else -> s.current?.let { step ->
                StepView(app, s, step, progress.settings.autoplay, progress.settings.strictTones)
            }
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text("Stop here?") },
            text = { Text("What you've answered so far is saved.") },
            confirmButton = { TextButton(onClick = { confirmQuit = false; close() }) { Text("Stop") } },
            dismissButton = { TextButton(onClick = { confirmQuit = false }) { Text("Keep going") } },
        )
    }
}

@Composable
private fun TipCard(tip: String, onGo: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
            Spacer(Modifier.height(24.dp))
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(16.dp))
            Text("Quick tip", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Text(tip, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.15f))
        }
        Button(onClick = onGo, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Start") }
    }
}

@Composable
private fun StepView(app: AppState, s: Session, step: Step, autoplay: Boolean, strict: Boolean) {
    val item = step.item
    // Auto-play once per screen, except when the question is to pick or build the Vietnamese from English.
    LaunchedEffect(s.index) {
        if (autoplay && (step is Step.Teach || step is Step.PickMeaning || step is Step.Listen || step is Step.TypeIt)) app.say(item.vi)
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            when (step) {
                is Step.Teach -> Teach(app, item)
                is Step.PickMeaning -> Choice(app, s, item, prompt = "What does this mean?", showVi = true, options = step.options, optionsInVi = false)
                is Step.PickVietnamese -> Choice(app, s, item, prompt = "How do you say this?", showVi = false, options = step.options, optionsInVi = true)
                is Step.Listen -> Choice(app, s, item, prompt = "What did you hear?", showVi = false, options = step.options, optionsInVi = true, listenOnly = true)
                is Step.Build -> Build(app, s, step)
                is Step.TypeIt -> TypeIt(app, s, item, strict)
                is Step.SayIt -> SayIt(app, s, item)
            }
            Spacer(Modifier.height(24.dp))
        }
        BottomBar(app, s, step)
    }
}

@Composable
private fun Teach(app: AppState, item: Item) {
    Text("New", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(16.dp))
    Text(item.vi, style = VietBig)
    Spacer(Modifier.height(16.dp))
    PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) })
    Spacer(Modifier.height(20.dp))
    Text(item.en, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    item.note?.let { NoteCard(it) }
}

@Composable
fun NoteCard(note: String) {
    Spacer(Modifier.height(20.dp))
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(16.dp)) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(10.dp))
            Text(note, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Prompt(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun Choice(
    app: AppState,
    s: Session,
    item: Item,
    prompt: String,
    showVi: Boolean,
    options: List<Item>,
    optionsInVi: Boolean,
    listenOnly: Boolean = false,
) {
    var picked by remember(s.index) { mutableStateOf<String?>(null) }
    val answered = s.feedback != null
    Prompt(prompt)
    when {
        listenOnly -> {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) }, big = true)
            }
            Spacer(Modifier.height(24.dp))
        }
        showVi -> {
            Text(item.vi, style = VietBig)
            Spacer(Modifier.height(12.dp))
            PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) })
            Spacer(Modifier.height(24.dp))
        }
        else -> {
            Text(item.en, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(24.dp))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { opt ->
            val state = when {
                !answered -> OptionState.Idle
                opt.id == item.id -> OptionState.Right
                opt.id == picked -> OptionState.Wrong
                else -> OptionState.Faded
            }
            OptionCard(
                text = if (optionsInVi) opt.vi else opt.en,
                state = state,
                enabled = !answered,
                viet = optionsInVi,
                onClick = {
                    picked = opt.id
                    if (optionsInVi) app.say(opt.vi)
                    s.grade(if (opt.id == item.id) Grade.Right else Grade.Wrong)
                    if (!optionsInVi || opt.id != item.id) app.say(item.vi)
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Build(app: AppState, s: Session, step: Step.Build) {
    val item = step.item
    // Tiles are tracked by position so repeated words work.
    val picked = remember(s.index) { mutableStateListOf<Int>() }
    val answered = s.feedback != null
    Prompt("Put it in Vietnamese")
    Text(item.en, style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(20.dp))
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp),
    ) {
        FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            picked.forEachIndexed { pos, tileIndex ->
                Tile(step.tiles[tileIndex], enabled = !answered) { picked.removeAt(pos) }
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        step.tiles.forEachIndexed { i, word ->
            val used = i in picked
            Tile(word, enabled = !answered && !used, faded = used) {
                picked.add(i)
                app.say(word)
            }
        }
    }
    if (!answered) {
        CheckButton(enabled = picked.isNotEmpty()) {
            val ok = StepBuilder.buildMatches(picked.map { step.tiles[it] }, item)
            s.grade(if (ok) Grade.Right else Grade.Wrong)
            app.say(item.vi)
        }
    }
}

@Composable
private fun Tile(word: String, enabled: Boolean, faded: Boolean = false, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (faded) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = if (faded) 0.3f else 1f)),
        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Text(
            if (faded) " ".repeat(word.length) else word,
            style = VietMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun TypeIt(app: AppState, s: Session, item: Item, strict: Boolean) {
    var text by remember(s.index) { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    val answered = s.feedback != null
    Prompt("Type what you hear")
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) }, big = true)
    }
    Spacer(Modifier.height(24.dp))
    val check: () -> Unit = {
        keyboard?.hide()
        s.grade(Answers.gradeVietnamese(text, item.vi, strict))
    }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        enabled = !answered,
        textStyle = VietMedium,
        placeholder = { Text("Type in Vietnamese") },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (text.isNotBlank()) check() }),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(8.dp))
    Text(
        if (strict) "Tone marks count." else "Tone marks are optional. If your keyboard has no Vietnamese, type without them.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (!answered) CheckButton(enabled = text.isNotBlank(), onClick = check)
}

@Composable
private fun SayIt(app: AppState, s: Session, item: Item) {
    var failed by remember(s.index) { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val heard = if (res.resultCode == Activity.RESULT_OK) {
            res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
        } else emptyList()
        if (heard.isNotEmpty()) s.grade(Answers.gradeHeard(heard, item.vi), heard.first())
    }
    Prompt("Say it out loud")
    Text(item.vi, style = VietBig)
    Spacer(Modifier.height(8.dp))
    Text(item.en, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(16.dp))
    PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) })
    Spacer(Modifier.height(32.dp))
    if (s.feedback == null) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(96.dp).clickable(role = Role.Button) {
                    app.speaker.stop()
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
                        .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                        .putExtra(RecognizerIntent.EXTRA_PROMPT, item.vi)
                    try { launcher.launch(intent) } catch (_: ActivityNotFoundException) { failed = true }
                },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Speak", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(44.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                if (failed) "Speech recognition isn't available on this phone." else "Tap and speak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = { s.skip() }) { Text("Skip speaking for now") }
        }
    }
}

@Composable
private fun BottomBar(app: AppState, s: Session, step: Step) {
    val marks = LocalMarks.current
    val f = s.feedback
    val item = step.item
    when {
        step is Step.Teach -> Bar { Button(onClick = { s.next() }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Got it") } }
        f == null -> Unit
        else -> {
            val (fg, bg, title) = when (f.grade) {
                Grade.Right -> Triple(marks.right, marks.rightBg, listOf("Nice!", "Right!", "Đúng rồi!", "Good job!")[s.index % 4])
                Grade.AlmostTones -> Triple(marks.almost, marks.almostBg, "Almost! Check the tone marks")
                Grade.Wrong -> Triple(marks.wrong, marks.wrongBg, "Not quite. It's coming back later.")
            }
            Surface(color = bg, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = fg)
                    if (f.heard != null) {
                        Spacer(Modifier.height(4.dp))
                        Text("Heard: ${f.heard}", style = MaterialTheme.typography.bodyMedium, color = fg)
                    }
                    if (f.grade != Grade.Right || step is Step.Listen || step is Step.PickVietnamese) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.vi, style = VietMedium, color = fg)
                                Text(item.en, style = MaterialTheme.typography.bodyMedium, color = fg)
                            }
                            IconButton(onClick = { app.say(item.vi) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = fg)
                            }
                        }
                    }
                    if (f.grade == Grade.Wrong && item.note != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(item.note, style = MaterialTheme.typography.bodySmall, color = fg)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { s.next() }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Continue") }
                }
            }
        }
    }
}

@Composable
private fun CheckButton(enabled: Boolean, onClick: () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Check") }
}

@Composable
private fun Bar(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(20.dp)) { content() }
}

@Composable
private fun Finished(app: AppState, s: Session, onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        if (!s.saved) {
            s.saved = true
            app.store.update { s.applyTo(it, app.today()) }
        }
    }
    val title = when (s.kind) {
        is Kind.LessonRun -> "Lesson done"
        Kind.Review -> "Review done"
        Kind.Practice -> "Practice done"
    }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(40.dp))
            Text("Giỏi quá!", style = VietBig, color = MaterialTheme.colorScheme.primary)
            Text("Great job!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            if (s.answered > 0) {
                Text(
                    "${s.rightFirstTime} of ${s.answered} right on the first try.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            val missed = s.missedItems
            if (missed.isNotEmpty()) {
                SectionTitle("These will come back in review")
                missed.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.vi, style = MaterialTheme.typography.titleMedium)
                            Text(item.en, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SmallPlay { app.say(item.vi) }
                    }
                }
            }
        }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Done") }
    }
}
