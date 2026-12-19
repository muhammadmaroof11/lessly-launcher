package com.minimo.launcher.focus

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.minimo.launcher.data.AppInfoDao
import com.minimo.launcher.ui.entities.AppInfo
import com.minimo.launcher.ui.settings.customisation.components.SettingsItem
import com.minimo.launcher.utils.AppUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val dao: AppInfoDao,
    utils: AppUtils
) : ViewModel() {
    val apps = dao.getAllAppsFlow().map { rows ->
        utils.mapToMainAppInfo(rows.filter { it.userHandle == Process.myUserHandle().hashCode() })
            .filterNot { it.isShortcut }
    }

    fun saveDelay(app: AppInfo, seconds: Int) {
        viewModelScope.launch {
            dao.updateLaunchDelay(app.itemType, app.targetId, app.packageName, app.userHandle, seconds)
        }
    }
}

@Composable
fun FocusSettings() {
    var open by rememberSaveable { mutableStateOf(false) }
    SettingsItem(name = "App limits and quiet hours", onClick = { open = true })
    if (open) Picker { open = false }
}

@Composable
private fun Picker(vm: FocusViewModel = hiltViewModel(), close: () -> Unit) {
    val apps by vm.apps.collectAsStateWithLifecycle(emptyList())
    val context = LocalContext.current
    val limits = remember(context) { Limits(context) }
    val exempt = remember(limits) { limits.protectedPackages() }
    var search by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<AppInfo?>(null) }
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("App limits", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = close) { Text("Done") }
                }
                Note("Choose a game or another personal app. Limits apply to the app, even if its name changes.")
                OutlinedTextField(search, { search = it }, label = { Text("Find an app") },
                    singleLine = true, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                val visible = apps.filter { it.packageName !in exempt && it.name.contains(search, true) }
                    .sortedByDescending { it.launchDelaySeconds > 0 || limits.rule(it.packageName) != Rule() }
                if (visible.isEmpty()) Note("No matching apps")
                LazyColumn(Modifier.weight(1f)) {
                    items(visible, key = { it.id }) { app ->
                        val rule = limits.rule(app.packageName)
                        val summary = buildList {
                            if (app.launchDelaySeconds > 0) add("${app.launchDelaySeconds}s delay")
                            if (rule.daily > 0) add("${limits.read(app.packageName).millis / 60000} / ${rule.daily} min")
                            limits.budget(app.packageName)?.let { add("${it.label} opens") }
                            if (rule.remind > 0) add("Reminder")
                            if (rule.block) add("Scheduled")
                            if (rule.quiet) add("Quiet")
                        }
                        Column(Modifier.fillMaxWidth().clickable { editing = app }.padding(vertical = 14.dp)) {
                            Text(app.name, style = MaterialTheme.typography.titleLarge)
                            if (summary.isNotEmpty()) Note(summary.joinToString("  ·  "))
                        }
                    }
                }
            }
        }
    }
    editing?.let { app ->
        LimitEditor(app, { vm.saveDelay(app, it); editing = null }, { editing = null })
    }
}

@Composable
private fun Note(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Minutes(label: String, value: String, max: Int, change: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= max.toString().length && it.all(Char::isDigit)) change(it) },
        modifier = Modifier.fillMaxWidth(), label = { Text(label) }, placeholder = { Text("Off") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
        isError = (value.toIntOrNull() ?: 0) > max)
}

@Composable
private fun Clock(label: String, value: Int, change: (Int) -> Unit) {
    val ctx = LocalContext.current
    OutlinedButton(onClick = {
        TimePickerDialog(ctx, { _, h, m -> change(h * 60 + m) }, value / 60, value % 60, true).show()
    }) { Text(label + " " + LocalTime.of(value / 60, value % 60)) }
}

@Composable
private fun Toggle(label: String, value: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(value, change)
    }
}

private fun Context.openAccess(action: String) {
    runCatching { startActivity(Intent(action)) }.onFailure {
        Toast.makeText(this, "Open this permission in Android Settings.", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun LimitEditor(app: AppInfo, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val limits = remember(ctx) { Limits(ctx) }
    val pkg = app.packageName
    val eligible = remember(app.id) {
        app.userHandle == Process.myUserHandle().hashCode() && pkg !in limits.protectedPackages()
    }
    val old = remember(pkg) { limits.rule(pkg) }
    fun Int.entry() = if (this == 0) "" else toString()
    var delay by rememberSaveable(app.id) { mutableStateOf(app.launchDelaySeconds.entry()) }
    var opens by rememberSaveable(pkg) { mutableStateOf(old.opens.entry()) }
    var cap by rememberSaveable(pkg) { mutableStateOf(old.daily.entry()) }
    var remind by rememberSaveable(pkg) { mutableStateOf(old.remind.entry()) }
    var block by rememberSaveable(pkg) { mutableStateOf(old.block) }
    var quiet by rememberSaveable(pkg) { mutableStateOf(old.quiet) }
    var start by rememberSaveable(pkg) { mutableIntStateOf(if (old.start == old.end) 1320 else old.start) }
    var end by rememberSaveable(pkg) { mutableIntStateOf(if (old.start == old.end) 420 else old.end) }
    var more by rememberSaveable(pkg) { mutableStateOf(old.block || old.quiet || old.remind > 0) }
    var timer by remember { mutableStateOf(FocusTimer.running) }
    var notifications by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        timer = FocusTimer.running
        notifications = ctx.packageName in NotificationManagerCompat.getEnabledListenerPackages(ctx)
        onPauseOrDispose { }
    }
    val scheduled = block || quiet
    val rule = Rule(cap.toIntOrNull() ?: 0, remind.toIntOrNull() ?: 0,
        if (scheduled) start else 0, if (scheduled) end else 0, quiet, block, opens.toIntOrNull() ?: 0)
    val valid = rule.daily <= 1440 && rule.remind <= 1440 && (!scheduled || start != end)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(app.name, style = MaterialTheme.typography.headlineMedium)
                    Note("Leave a field blank or enter 0 to turn it off.")
                    Minutes("Launch delay in seconds", delay, 999) { delay = it }
                    Note("Applies when you open this item from Lessly Launcher.")
                    if (eligible) {
                        Minutes("Daily limit in minutes", cap, 1440) { cap = it }
                        val used = limits.read(pkg).millis / 1000
                        Note("Counted today  ·  ${used / 60} min ${used % 60} sec\nAt the limit you return Home. Time resets at local midnight.")
                        Minutes("Maximum opens per day", opens, 999) { opens = it }
                        Note("Counts launches through Lessly. Resets at midnight. An emergency open requires a reason of at least 21 characters.")
                        if (rule.timed) {
                            if (timer) Note("Focus timer is on") else {
                                Text("Timer is off", color = MaterialTheme.colorScheme.error)
                                Note("Enable Lessly Focus timer in Accessibility to count time and return Home. It checks which app is open without reading screen contents. Only selected totals are saved locally. Without it, daily time is not counted.")
                                OutlinedButton(onClick = { ctx.openAccess(Settings.ACTION_ACCESSIBILITY_SETTINGS) }) {
                                    Text("Open Accessibility")
                                }
                            }
                        }
                        HorizontalDivider()
                        TextButton(onClick = { more = !more }) {
                            Text(if (more) "Hide optional controls" else "Reminders and quiet hours")
                        }
                        if (more) {
                            Minutes("Remind me after minutes", remind, 1440) { remind = it }
                            Note("A single reminder per session. You can keep using the app.")
                            Toggle("Block during focus hours", block) { block = it }
                            Toggle("Hold notifications", quiet) { quiet = it }
                            if (scheduled) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Clock("From", start) { start = it }
                                    Clock("To", end) { end = it }
                                }
                                Note("Repeats every day" + if (start > end) " until the next morning." else ".")
                            }
                            if (quiet) {
                                Note("Android will snooze new, dismissible alerts until the end time. An alert may sound first. Calls and alarms are excluded. Notification access is optional and can expose private messages to apps. This filter does not store them.")
                                if (!notifications) OutlinedButton(onClick = {
                                    ctx.openAccess(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                }) { Text("Enable notification access") }
                            }
                        }
                        if (!valid) Text("Use up to 1,440 minutes and two different clock times.",
                            color = MaterialTheme.colorScheme.error)
                    } else Note("Daily limits are available for nonessential personal apps.")
                    Spacer(Modifier.height(8.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = {
                        if (eligible) limits.save(pkg, rule)
                        onSave(delay.toIntOrNull() ?: 0)
                    }, enabled = valid, modifier = Modifier.weight(1f)) { Text("Save") }
                }
            }
        }
    }
}
