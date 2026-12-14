package com.emotionalleaves.chao.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emotionalleaves.chao.core.Answers
import com.emotionalleaves.chao.core.CardState
import com.emotionalleaves.chao.core.Item
import com.emotionalleaves.chao.core.MyWord

/** The message to show a Vietnamese speaker so they know how to help. */
private val friendMessage = Item(
    id = "friend-message",
    vi = "Tôi đang học tiếng Việt. Bạn nói chậm và sửa giúp tôi nhé. Cảm ơn bạn!",
    en = "I'm learning Vietnamese. Please speak slowly and correct me. Thank you!",
)

@Composable
fun TalkScreen(app: AppState, padding: PaddingValues) {
    val p by app.store.progress.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<MyWord?>(null) }
    val open = remember { mutableStateMapOf<String, Boolean>() }

    val results = remember(query, p.myWords) {
        val q = Answers.plain(query)
        if (q.length < 2) emptyList() else app.allItems(p).filter { item ->
            Answers.plain(item.vi).contains(q) || item.en.lowercase().contains(query.trim().lowercase()) ||
                item.alt.any { it.lowercase().contains(query.trim().lowercase()) }
        }.sortedBy { if (Answers.plain(it.vi).startsWith(q) || it.en.lowercase().startsWith(query.trim().lowercase())) 0 else 1 }.take(60)
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 8.dp, bottom = padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Talk", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("For real conversations with your friend", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, contentDescription = "Clear") } },
                placeholder = { Text("Look up a word, English or Vietnamese") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (adding) {
            item(key = "add-form") {
                AddWordCard(
                    startVi = if (query.any { it.code > 127 }) query else "",
                    startEn = if (query.isNotBlank() && query.none { it.code > 127 }) query else "",
                    onCancel = { adding = false },
                    onSave = { vi, en, note ->
                        val today = app.today()
                        val id = "my-" + System.currentTimeMillis()
                        app.store.update {
                            it.copy(
                                myWords = it.myWords + MyWord(id, vi.trim(), en.trim(), note.trim()),
                                cards = it.cards + (id to CardState(box = 1, due = today)),
                            )
                        }
                        adding = false
                        query = ""
                    },
                )
            }
            return@LazyColumn
        }

        if (query.isNotBlank()) {
            if (results.isEmpty()) {
                item {
                    Column(Modifier.padding(vertical = 24.dp)) {
                        Centered(if (Answers.plain(query).length < 2) "Keep typing…" else "Not in the app yet. Ask your friend, then add it to My words.")
                        if (Answers.plain(query).length >= 2) {
                            Spacer(Modifier.height(12.dp))
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                FilledTonalButton(onClick = { adding = true }) { Text("Add a word") }
                            }
                        }
                    }
                }
            }
            items(results, key = { "r-" + it.id }) { item -> PhraseRow(app, item) }
            return@LazyColumn
        }

        item {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().clickable { app.showing = friendMessage }) {
                Column(Modifier.padding(18.dp)) {
                    Text("Show your friend", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(6.dp))
                    Text(friendMessage.vi, style = VietMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(4.dp))
                    Text(friendMessage.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionTitle("My words")
                }
                FilledTonalButton(onClick = { adding = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Add")
                }
            }
            if (p.myWords.isEmpty()) {
                Text(
                    "When your friend teaches you a word, add it here. It joins your reviews so you won't forget it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(p.myWords.reversed(), key = { it.id }) { w ->
            PhraseRow(app, w.asItem(), onDelete = { deleting = w })
        }

        item { SectionTitle("Phrasebook") }
        items(app.course.phrasebook, key = { "g-" + it.title }) { group ->
            val isOpen = open[group.title] ?: (group == app.course.phrasebook.first())
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.animateContentSize()) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().clickable { open[group.title] = !isOpen }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(group.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("${group.ids.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.size(8.dp))
                        Icon(if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                    }
                    if (isOpen) {
                        group.ids.mapNotNull { app.course.item(it) }.forEachIndexed { i, item ->
                            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            PhraseRow(app, item, flat = true)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    deleting?.let { w ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Remove \"${w.vi}\"?") },
            text = { Text("It will leave My words and your reviews.") },
            confirmButton = {
                TextButton(onClick = {
                    app.store.update { it.copy(myWords = it.myWords.filterNot { m -> m.id == w.id }, cards = it.cards - w.id) }
                    deleting = null
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep") } },
        )
    }
}

@Composable
fun PhraseRow(app: AppState, item: Item, flat: Boolean = false, onDelete: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().clickable { app.say(item.vi) }.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.vi, style = MaterialTheme.typography.titleMedium)
                Text(item.en, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                item.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)) }
            }
            SmallPlay { app.say(item.vi) }
            IconButton(onClick = { app.showing = item }) { Icon(Icons.Rounded.Fullscreen, contentDescription = "Show big", tint = MaterialTheme.colorScheme.primary) }
            if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove") }
        }
    }
    if (flat) content() else Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(16.dp)) { content() }
}

@Composable
private fun AddWordCard(startVi: String, startEn: String, onCancel: () -> Unit, onSave: (String, String, String) -> Unit) {
    var vi by rememberSaveable { mutableStateOf(startVi) }
    var en by rememberSaveable { mutableStateOf(startEn) }
    var note by rememberSaveable { mutableStateOf("") }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add a word", style = MaterialTheme.typography.titleMedium)
            Text("Tip: hand your phone to your friend to type the Vietnamese.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(value = vi, onValueChange = { vi = it }, label = { Text("Vietnamese") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = en, onValueChange = { en = it }, label = { Text("Meaning in English") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onCancel) { Text("Cancel") }
                Button(onClick = { onSave(vi, en, note) }, enabled = vi.isNotBlank() && en.isNotBlank()) { Text("Save") }
            }
        }
    }
}

/** Full-screen view for showing a phrase to someone, in big text. */
@Composable
fun ShowBig(app: AppState, item: Item, onClose: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
            Row {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(item.vi, fontSize = 44.sp, lineHeight = 54.sp, textAlign = TextAlign.Center, style = VietBig)
                Spacer(Modifier.height(24.dp))
                Text(item.en, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(32.dp))
                PlayButtons(onPlay = { app.say(item.vi) }, onSlow = { app.say(item.vi, slow = true) }, big = true)
            }
        }
    }
}
