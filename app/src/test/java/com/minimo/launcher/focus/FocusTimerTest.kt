package com.minimo.launcher.focus

import android.accessibilityservice.AccessibilityService
import android.app.Application
import android.os.Looper
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowAccessibilityService
import org.robolectric.shadows.ShadowToast
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class FocusTimerTest {
    private val game = "example.game"
    private val controller = Robolectric.buildService(FocusTimer::class.java).create()
    private val timer = controller.get()
    private val limits = Limits(timer)
    private val actions get() = Shadow.extract<ShadowAccessibilityService>(timer).globalActionsPerformed

    @After fun stop() { controller.destroy() }

    private fun switch(pkg: String) {
        val event = AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
        event.packageName = pkg
        timer.onAccessibilityEvent(event)
    }

    private fun waitSeconds(seconds: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(seconds))
    }

    @Test fun onlyGameTimeCountsAndRelaunchReturnsHome() {
        limits.save(game, Rule(daily = 1))
        switch(game)
        waitSeconds(25)
        switch("example.reader")
        waitSeconds(80)
        assertEquals(25000L, limits.read(game).millis)
        assertTrue(actions.isEmpty())
        switch(game)
        waitSeconds(34)
        assertTrue(actions.isEmpty())
        waitSeconds(1)
        assertEquals(listOf(AccessibilityService.GLOBAL_ACTION_HOME), actions)
        switch(game)
        assertEquals(2, actions.size)
        assertEquals(60000L, Limits(timer).read(game).millis)
        limits.save(game, Rule())
        switch(game)
        waitSeconds(60)
        assertEquals(2, actions.size)
    }

    @Test fun screenOffStopsPlayTime() {
        limits.save(game, Rule(daily = 1))
        switch(game)
        waitSeconds(10)
        shadowOf(timer.getSystemService(PowerManager::class.java)!!).turnScreenOn(false)
        waitSeconds(100)
        assertTrue(actions.isEmpty())
        assertEquals(10000L, limits.read(game).millis)
    }

    @Test fun reminderDoesNotBlock() {
        limits.save(game, Rule(remind = 1))
        switch(game)
        waitSeconds(61)
        assertTrue(ShadowToast.getTextOfLatestToast().toString().contains("break"))
        assertTrue(actions.isEmpty())
        assertEquals(0L, limits.read(game).millis)
    }
}
