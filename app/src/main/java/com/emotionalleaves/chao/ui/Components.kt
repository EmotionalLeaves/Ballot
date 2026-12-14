package com.emotionalleaves.chao.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Play at normal speed, and a slow button beside it. */
@Composable
fun PlayButtons(onPlay: () -> Unit, onSlow: () -> Unit, modifier: Modifier = Modifier, big: Boolean = false) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = onPlay, modifier = Modifier.size(if (big) 72.dp else 48.dp)) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", modifier = Modifier.size(if (big) 36.dp else 24.dp))
        }
        FilledTonalIconButton(onClick = onSlow, modifier = Modifier.size(if (big) 56.dp else 40.dp)) {
            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "Play slowly", modifier = Modifier.size(if (big) 28.dp else 20.dp))
        }
    }
}

@Composable
fun SmallPlay(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
    }
}

/** A big answer choice. Colors show right and wrong once answered. */
@Composable
fun OptionCard(
    text: String,
    state: OptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    viet: Boolean,
) {
    val marks = LocalMarks.current
    val cs = MaterialTheme.colorScheme
    val (bg, border, fg) = when (state) {
        OptionState.Idle -> Triple(cs.surfaceContainerLow, cs.outlineVariant, cs.onSurface)
        OptionState.Right -> Triple(marks.rightBg, marks.right, marks.right)
        OptionState.Wrong -> Triple(marks.wrongBg, marks.wrong, marks.wrong)
        OptionState.Faded -> Triple(cs.surfaceContainerLow, cs.outlineVariant, cs.onSurface.copy(alpha = 0.45f))
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (state == OptionState.Idle || state == OptionState.Faded) 1.dp else 2.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Text(
            text,
            style = if (viet) VietMedium else MaterialTheme.typography.titleMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        )
    }
}

enum class OptionState { Idle, Right, Wrong, Faded }

/** A calm, dismissible strip at the top of a screen. */
@Composable
fun Banner(
    icon: ImageVector,
    title: String,
    body: String,
    onClick: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (body.isNotBlank()) Text(body, style = MaterialTheme.typography.bodySmall)
            }
            if (onDismiss != null) {
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Dismiss") }
            } else {
                Spacer(Modifier.width(12.dp))
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 20.dp, bottom = 8.dp),
    )
}

@Composable
fun Centered(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
