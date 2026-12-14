package com.emotionalleaves.chao.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.emotionalleaves.chao.core.Guide

@Composable
fun GuideScreen(app: AppState, padding: PaddingValues) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Tones", "Sounds", "I and you", "North & South")

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 8.dp, bottom = padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Guide", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("How Vietnamese works", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { i, t -> FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(t) }) }
            }
        }
        when (tab) {
            0 -> {
                item { Intro(Guide.tonesIntro) }
                items(Guide.tones) { t ->
                    Card(onClick = { app.say(t.example, slow = true) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.example, style = VietBig, modifier = Modifier.widthIn(min = 80.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${t.name} · ${t.mark}", style = MaterialTheme.typography.titleMedium)
                                Text(t.how, style = MaterialTheme.typography.bodyMedium)
                                Text("\"${t.meaning}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            SmallPlay { app.say(t.example, slow = true) }
                        }
                    }
                }
                item { SectionTitle("Hear the difference") }
                items(Guide.tonePairs) { (vi, en) ->
                    Card(onClick = { app.say(vi) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(vi, style = VietMedium, modifier = Modifier.weight(1f))
                            Text(en, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            SmallPlay { app.say(vi) }
                        }
                    }
                }
            }
            1 -> {
                item { Intro(Guide.soundsIntro) }
                items(Guide.sounds) { s ->
                    Card(onClick = { app.say(s.example) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.letters, style = VietMedium, modifier = Modifier.widthIn(min = 72.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Sounds like ${s.sayLike}", style = MaterialTheme.typography.bodyMedium)
                                Text("${s.example} · ${s.meaning}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            SmallPlay { app.say(s.example) }
                        }
                    }
                }
            }
            2 -> {
                item { Intro(Guide.pronounsIntro) }
                items(Guide.pronouns) { p ->
                    Card(onClick = { app.say(p.callThem) }) {
                        Column {
                            Text(p.who, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Row {
                                Column(Modifier.weight(1f)) {
                                    Text("Call them", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(p.callThem, style = VietMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("Call yourself", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(p.callYourself, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                item { Intro(Guide.regionalIntro) }
                items(Guide.regional) { r ->
                    Card {
                        Column {
                            Text(r.en, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("North: ", style = MaterialTheme.typography.bodySmall)
                                Text(r.north, style = MaterialTheme.typography.titleMedium, modifier = Modifier.clickable { app.say(r.north) })
                                SmallPlay { app.say(r.north) }
                                Spacer(Modifier.weight(1f))
                                Text("South: ", style = MaterialTheme.typography.bodySmall)
                                Text(r.south, style = MaterialTheme.typography.titleMedium, modifier = Modifier.clickable { app.say(r.south) })
                                SmallPlay { app.say(r.south) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Intro(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
private fun Card(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it },
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { content() }
    }
}
