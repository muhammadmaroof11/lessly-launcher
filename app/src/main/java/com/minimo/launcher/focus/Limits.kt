package com.minimo.launcher.focus

import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.telecom.TelecomManager
import android.widget.Toast
import com.minimo.launcher.ui.entities.AppInfo
import java.time.LocalDate
import java.time.LocalTime

class Limits(val context: Context) {
    private val prefs = context.getSharedPreferences("focus_rules", Context.MODE_PRIVATE)
    private val usage = context.getSharedPreferences("focus_time", Context.MODE_PRIVATE)

    fun rule(pkg: String) = Rule(
        prefs.getInt("$pkg.daily", 0), prefs.getInt("$pkg.remind", 0),
        prefs.getInt("$pkg.start", 0), prefs.getInt("$pkg.end", 0),
        prefs.getBoolean("$pkg.quiet", false), prefs.getBoolean("$pkg.block", false)
    )

    fun save(pkg: String, rule: Rule) {
        prefs.edit().putInt("$pkg.daily", rule.daily).putInt("$pkg.remind", rule.remind)
            .putInt("$pkg.start", rule.start).putInt("$pkg.end", rule.end)
            .putBoolean("$pkg.quiet", rule.quiet).putBoolean("$pkg.block", rule.block).apply()
    }

    fun read(pkg: String, day: Long = LocalDate.now().toEpochDay()): Usage =
        Usage(day, if (usage.getLong("$pkg.day", -1) == day) usage.getLong(pkg, 0) else 0)

    fun write(pkg: String, value: Usage) {
        usage.edit().putLong("$pkg.day", value.day).putLong(pkg, value.millis).apply()
    }

    fun protectedPackages(): Set<String> {
        val pm = context.packageManager
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return buildSet {
            add(context.packageName)
            add("com.android.settings")
            add("com.android.systemui")
            add("android")
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let { add(it) }
            Intent(Settings.ACTION_SETTINGS).resolveActivity(pm)?.packageName?.let { add(it) }
            pm.queryIntentActivities(home, 0).forEach { add(it.activityInfo.packageName) }
        }
    }

    fun denied(app: AppInfo): Boolean {
        if (app.userHandle != Process.myUserHandle().hashCode()) return false
        val pkg = app.packageName
        val reason = rule(pkg).reason(read(pkg).millis, LocalTime.now()) ?: return false
        if (pkg in protectedPackages()) return false
        Toast.makeText(context, reason, Toast.LENGTH_SHORT).show()
        return true
    }
}
