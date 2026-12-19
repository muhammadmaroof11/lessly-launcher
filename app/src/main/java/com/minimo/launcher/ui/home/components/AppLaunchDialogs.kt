package com.minimo.launcher.ui.home.components

import android.os.SystemClock
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import com.minimo.launcher.focus.Limits
import com.minimo.launcher.focus.MIN_REASON
import com.minimo.launcher.focus.reasonLength
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.minimo.launcher.R
import com.minimo.launcher.ui.components.AppButton
import com.minimo.launcher.ui.components.AppOutlinedButton
import com.minimo.launcher.ui.entities.AppInfo

@Composable
fun LaunchDelayDialog(
    app: AppInfo,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    com.minimo.launcher.focus.LimitEditor(app, onSave, onDismiss)
}

@Composable
fun AppLaunchConfirmationDialog(
    app: AppInfo,
    deadlineElapsedRealtimeMillis: Long,
    onLaunch: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val totalMillis = app.launchDelaySeconds.coerceAtLeast(0).toLong() * 1_000L
    var remainingMillis by remember(app.id, deadlineElapsedRealtimeMillis) {
        mutableLongStateOf(
            (deadlineElapsedRealtimeMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        )
    }

    LaunchedEffect(app.id, deadlineElapsedRealtimeMillis) {
        while (remainingMillis > 0L) {
            withFrameNanos { }
            remainingMillis =
                (deadlineElapsedRealtimeMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        }
    }

    val remainingSeconds = ((remainingMillis + 999L) / 1_000L).toInt()
    val progress = if (totalMillis == 0L) {
        1f
    } else {
        (1f - remainingMillis.toFloat() / totalMillis).coerceIn(0f, 1f)
    }

    val context = LocalContext.current
    val exhausted = remember(app.id, deadlineElapsedRealtimeMillis) {
        val limits = Limits(context)
        limits.budget(app)?.takeIf { limits.atOpenLimit(app) }
    }
    if (exhausted != null) {
        // Intentionally not saveable. Never persist, log, or pass the reason to the target.
        var expanded by remember(app.id, deadlineElapsedRealtimeMillis) { mutableStateOf(false) }
        var reason by remember(app.id, deadlineElapsedRealtimeMillis) { mutableStateOf("") }
        val length = reasonLength(reason)
        AppDialog(onDismiss = onDismiss) {
            Text("Daily opens used", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Text("${app.name} · ${exhausted.label} opens today. Resets at midnight.")
            Spacer(Modifier.height(16.dp))
            if (!expanded) {
                AppButton(modifier = Modifier.fillMaxWidth(), onClick = onDismiss, text = "Go back")
                TextButton(onClick = { expanded = true }) { Text("Need access?") }
            } else {
                Text("Emergency open", style = MaterialTheme.typography.titleMedium)
                Text("One extra launch. Your reason stays private and is discarded.")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Why do you need access?") },
                    supportingText = { Text("$length characters · at least $MIN_REASON") },
                    minLines = 2, maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                AppButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = length >= MIN_REASON && remainingMillis == 0L,
                    text = if (remainingSeconds > 0) "Wait ${remainingSeconds}s" else "Open once",
                    onClick = { onLaunch(reason) }
                )
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
        return
    }
    AppDialog(onDismiss = onDismiss) {
        Text(
            text = app.name,
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (remainingSeconds > 0) {
                pluralStringResource(
                    R.plurals.launch_delay_remaining,
                    remainingSeconds,
                    remainingSeconds
                )
            } else {
                stringResource(R.string.ready_to_launch)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        AppButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onLaunch(null) },
            text = stringResource(R.string.launch),
            enabled = remainingMillis == 0L
        )
        Spacer(modifier = Modifier.height(12.dp))
        AppOutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onDismiss,
            text = stringResource(R.string.dismiss)
        )
    }
}

@Composable
private fun AppDialog(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
                content = content
            )
        }
    }
}
