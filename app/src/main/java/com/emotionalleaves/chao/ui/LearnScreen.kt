package com.emotionalleaves.chao.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emotionalleaves.chao.BuildConfig
import com.emotionalleaves.chao.audio.Speaker
import com.emotionalleaves.chao.audio.Voice
import com.emotionalleaves.chao.core.CourseUnit
import com.emotionalleaves.chao.core.Srs
import com.emotionalleaves.chao.data.Updater

@Composable
fun LearnScreen(app: AppState, padding: PaddingValues) {
    val p by app.store.progress.collectAsStateWithLifecycle()
    val voice by app.speaker.voice.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val today = app.today()
    val dueCount = remember(p, today) { Srs.dueIds(p.cards, today).count { app.item(it, p) != null } }
    val next = remember(p) { p.nextLesson(app.course) }
    val nextUnitId = next?.let { app.course.unitOfLesson(it.id)?.id }
    val expanded = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(Unit) {
        if (!app.updateChecked) {
            app.updateChecked = true
            app.update = Updater.check(BuildConfig.UPDATE_REPO, BuildConfig.VERSION_NAME)
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 8.dp, bottom = padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Chào", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Learn Vietnamese", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { app.settingsOpen = true }) { Icon(Icons.Rounded.Settings, contentDescription = "Settings") }
            }
        }
        app.update?.takeIf { it.version != p.settings.dismissedUpdate }?.let { u ->
            item {
                Banner(
                    icon = Icons.Rounded.NewReleases,
                    title = "Version ${u.version} is ready. Tap to install.",
                    body = u.notes,
                    onClick = { openUrl(context, u.apkUrl) },
                    onDismiss = { app.store.update { it.copy(settings = it.settings.copy(dismissedUpdate = u.version)) } },
                )
            }
        }
        if (voice == Voice.Missing || voice == Voice.NoEngine) {
            item {
                Banner(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "Install the Vietnamese voice",
                    body = "So the app can speak. It's free and works offline. Tap, then download Vietnamese.",
                    onClick = { Speaker.openInstall(context) },
                )
            }
        }
        item { TodayCard(app, dueCount, next?.title, p.cards.size, p.streakOn(today), p.todayCountOn(today)) }

        app.course.sections.forEach { section ->
            item(key = "s-$section") { SectionTitle(section, Modifier.padding(start = 4.dp)) }
            items(app.course.units.filter { it.section == section }, key = { it.id }) { unit ->
                val open = expanded[unit.id] ?: (unit.id == nextUnitId)
                UnitCard(app, unit, p.unitDone(unit), open, p.doneLessons, next?.id) { expanded[unit.id] = !open }
            }
        }
    }
}

@Composable
private fun TodayCard(app: AppState, due: Int, nextTitle: String?, learned: Int, streak: Int, todayCount: Int) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                when {
                    learned == 0 -> "Welcome! Start with your first words."
                    streak > 1 -> "$streak days in a row · $todayCount answers today"
                    todayCount > 0 -> "$todayCount answers today"
                    else -> "$learned words and phrases learned"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(16.dp))
            if (due > 0) {
                Button(onClick = { app.startReview() }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(if (due > Srs.SESSION_SIZE) "Review ${Srs.SESSION_SIZE} words ($due due)" else "Review $due words")
                }
                Spacer(Modifier.height(8.dp))
            }
            val lessonAction: @Composable () -> Unit = {
                Text(if (nextTitle != null) "Next lesson: $nextTitle" else "Every lesson done. Practice your weakest words")
            }
            val onLesson = {
                val next = app.store.progress.value.nextLesson(app.course)
                if (next != null) app.startLesson(next) else app.startPractice()
                Unit
            }
            if (due > 0) {
                OutlinedButton(onClick = onLesson, modifier = Modifier.fillMaxWidth().height(52.dp)) { lessonAction() }
            } else {
                Button(onClick = onLesson, modifier = Modifier.fillMaxWidth().height(56.dp)) { lessonAction() }
                if (learned > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Nothing to review right now. Words come back when you're about to forget them.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitCard(
    app: AppState,
    unit: CourseUnit,
    done: Int,
    open: Boolean,
    doneLessons: Set<String>,
    nextId: String?,
    onToggle: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.animateContentSize()) {
        Column {
            Row(Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(unit.title, style = MaterialTheme.typography.titleMedium)
                    Text(unit.blurb, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { done.toFloat() / unit.lessons.size },
                            modifier = Modifier.weight(1f).height(6.dp),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("$done/${unit.lessons.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = if (open) "Collapse" else "Expand")
            }
            if (open) {
                unit.tip?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                }
                unit.lessons.forEach { lesson ->
                    val isDone = lesson.id in doneLessons
                    Row(
                        Modifier.fillMaxWidth().clickable { app.startLesson(lesson) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (isDone) "Done" else "Not done",
                            tint = if (isDone || lesson.id == nextId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lesson.title, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${lesson.items.size} words" + if (isDone) " · tap to practice again" else if (lesson.id == nextId) " · up next" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

fun openUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
    }
}
