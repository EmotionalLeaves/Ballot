package com.emotionalleaves.chao.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Learn", Icons.Rounded.School),
    Tab("Talk", Icons.Rounded.Forum),
    Tab("Guide", Icons.AutoMirrored.Rounded.MenuBook),
)

@Composable
fun App(app: AppState) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        val session = app.session
        val showing = app.showing
        when {
            session != null -> SessionScreen(app, session) { app.session = null }
            showing != null -> ShowBig(app, showing) { app.showing = null }
            app.settingsOpen -> SettingsScreen(app) { app.settingsOpen = false }
            else -> Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        tabs.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = app.tab == i,
                                onClick = { app.tab = i },
                                icon = { Icon(t.icon, contentDescription = null) },
                                label = { Text(t.label) },
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize()) {
                    when (app.tab) {
                        0 -> LearnScreen(app, padding)
                        1 -> TalkScreen(app, padding)
                        else -> GuideScreen(app, padding)
                    }
                }
            }
        }
    }
}
