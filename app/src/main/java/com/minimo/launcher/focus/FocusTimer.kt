package com.minimo.launcher.focus

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import java.time.ZonedDateTime

/**
 * Optional, separate from Minimo's double-tap service. Only the package name of
 * window changes is used. No view hierarchy, typed text or event history.
 */
class FocusTimer : AccessibilityService() {
    companion object {
        var running = false
            private set
    }

    private val limits by lazy { Limits(this) }
    private val exempt by lazy { limits.protectedPackages() }
    private val handler = Handler(Looper.getMainLooper())
    private val power by lazy { getSystemService(PowerManager::class.java)!! }
    private val lock by lazy { getSystemService(KeyguardManager::class.java)!! }
    private var active: String? = null
    private var last = 0L
    private var session = 0L
    private var reminded = false
    private val tick = Runnable { checkTime() }

    private val screen = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) stopCounting()
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(screen, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onServiceConnected() {
        running = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == active) return
        stopCounting()
        if (pkg in exempt || !power.isInteractive || lock.isKeyguardLocked) return
        if (!limits.rule(pkg).timed) return
        active = pkg
        last = SystemClock.elapsedRealtime()
        session = 0
        reminded = false
        checkTime()
    }

    private fun charge(pkg: String, rule: Rule, now: ZonedDateTime): Long {
        val current = SystemClock.elapsedRealtime()
        val dt = (current - last).coerceAtLeast(0L)
        last = current
        session += dt
        if (rule.daily == 0) return 0
        val old = limits.read(pkg, now.toLocalDate().toEpochDay())
        val usage = old.add(now, dt)
        if (usage != old) limits.write(pkg, usage)
        return usage.millis
    }

    private fun checkTime() {
        val pkg = active ?: return
        if (!power.isInteractive || lock.isKeyguardLocked) {
            stopCounting()
            return
        }
        val rule = limits.rule(pkg)
        val now = ZonedDateTime.now()
        val reason = rule.reason(charge(pkg, rule, now), now.toLocalTime())
        if (reason != null) {
            if (performGlobalAction(GLOBAL_ACTION_HOME)) {
                active = null
                Toast.makeText(this, reason, Toast.LENGTH_LONG).show()
                return
            }
        } else if (!reminded && rule.remind > 0 && session >= rule.remind * 60000L) {
            reminded = true
            Toast.makeText(this, "You’ve spent ${rule.remind} min here. Take a break?", Toast.LENGTH_LONG).show()
        }
        if (rule.timed) handler.postDelayed(tick, 1000L) else active = null
    }

    private fun stopCounting() {
        handler.removeCallbacks(tick)
        active?.let { charge(it, limits.rule(it), ZonedDateTime.now()) }
        active = null
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        running = false
        stopCounting()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        running = false
        stopCounting()
        unregisterReceiver(screen)
        super.onDestroy()
    }
}
