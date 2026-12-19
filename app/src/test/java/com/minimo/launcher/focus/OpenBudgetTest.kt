package com.minimo.launcher.focus

import android.app.Application
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class OpenBudgetTest {
    private val context = RuntimeEnvironment.getApplication()
    private val limits = Limits(context)
    private val pkg = "example.game"

    @Test fun failedLaunchDoesNotSpendAnOpen() {
        limits.save(pkg, Rule(opens = 1))
        assertFalse(limits.dispatchPersonal(pkg, null, 10) { false })
        assertEquals("0/1", limits.budget(pkg, 10)?.label)
        assertTrue(limits.dispatchPersonal(pkg, null, 10) { true })
        assertFalse(limits.dispatchPersonal(pkg, null, 10) { error("Over cap") })
    }

    @Test fun reasonOnlyAuthorizesOneLaunchAndCountsIt() {
        limits.save(pkg, Rule(opens = 5))
        repeat(5) { assertTrue(limits.dispatchPersonal(pkg, null, 20) { true }) }
        assertEquals("5/5", Limits(context).budget(pkg, 20)?.label)
        assertFalse(limits.dispatchPersonal(pkg, " 12345678901234567890  ", 20) { error("Too short") })
        assertTrue(limits.dispatchPersonal(pkg, "Apply for the job my friend sent", 20) { true })
        assertEquals("6/5", limits.budget(pkg, 20)?.label)
        assertFalse(limits.dispatchPersonal(pkg, null, 20) { error("Second override") })
        assertEquals("0/5", limits.budget(pkg, 21)?.label)
        assertTrue(limits.dispatchPersonal(pkg, null, 21) { true })
        assertEquals("1/5", limits.budget(pkg, 21)?.label)
    }

    @Test fun optionalAndIndependentOfTimeAndOtherApps() {
        limits.save(pkg, Rule(opens = 1))
        assertFalse(limits.rule(pkg).timed)
        limits.dispatchPersonal(pkg, null, 2) { true }
        assertTrue(limits.dispatchPersonal("other.app", null, 2) { true })
        assertNull(limits.budget("other.app", 2))
        limits.save(pkg, Rule())
        assertTrue(limits.dispatchPersonal(pkg, null, 2) { true })
        assertNull(limits.budget(pkg, 2))
        limits.save(pkg, Rule(opens = 3))
        assertEquals("1/3", limits.budget(pkg, 2)?.label)
    }

    @Test fun protectedAppsAndReasonBoundary() {
        assertFalse(validReason(" ".repeat(30)))
        assertFalse(validReason("a".repeat(20)))
        assertTrue(validReason("a".repeat(21)))
        limits.save("com.android.settings", Rule(opens = 1))
        repeat(2) { assertTrue(limits.dispatchPersonal("com.android.settings", null, 1) { true }) }
        assertEquals(0, limits.budget("com.android.settings", 1)?.count)
    }
}
