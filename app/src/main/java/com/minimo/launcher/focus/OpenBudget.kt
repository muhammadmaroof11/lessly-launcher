package com.minimo.launcher.focus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

data class OpenBudget(val count: Int, val maximum: Int) {
    val full get() = count >= maximum
    val label get() = "$count/$maximum"
}

internal const val MIN_REASON = 21

// Count Unicode characters, excluding padding around the explanation.
internal fun reasonLength(text: String): Int = text.trim().let { it.codePointCount(0, it.length) }
internal fun validReason(text: String?) = text != null && reasonLength(text) >= MIN_REASON

/** One observer per drawer. Refresh open rows after a launch, edit or date change. */
@Composable
internal fun rememberOpenBudgets(context: Context): Map<String, String> {
    val prefs = remember(context) { context.getSharedPreferences("focus_rules", Context.MODE_PRIVATE) }
    var revision by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(context) {
        revision++
        onPauseOrDispose { }
    }
    DisposableEffect(context, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key.endsWith(".opens") || key.endsWith(".openCount") ||
                key.endsWith(".openDay")) revision++
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { revision++ }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        context.registerReceiver(receiver, IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        })
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
            context.unregisterReceiver(receiver)
        }
    }
    return remember(context, revision) {
        val limits = Limits(context)
        val protected by lazy { limits.protectedPackages() }
        buildMap {
            for (key in prefs.all.keys) {
                if (!key.endsWith(".opens")) continue
                val pkg = key.removeSuffix(".opens")
                val budget = limits.budget(pkg) ?: continue
                if (pkg !in protected) put(pkg, budget.label)
            }
        }
    }
}
