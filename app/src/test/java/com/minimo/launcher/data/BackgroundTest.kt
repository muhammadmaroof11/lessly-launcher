package com.minimo.launcher.data

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class BackgroundTest {
    @get:Rule val temp = TemporaryFolder()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val helper by lazy {
        PreferenceHelper(PreferenceDataStoreFactory.create(scope = scope) {
            temp.root.resolve("background.preferences_pb")
        })
    }

    @After fun tearDown() = scope.cancel()

    @Test fun existingPhoneWallpaperStaysOptIn() = runBlocking {
        val prefs = helper.getMainPreferencesFlow().first()
        assertEquals(WallpaperSource.Phone, prefs.wallpaperSource)
        assertFalse(prefs.enableWallpaper)
        assertFalse(prefs.enableWallpaperOnDrawer)
        assertEquals(0L, prefs.photoVersion)
    }

    @Test fun selectedSourcePreservesDrawerOnlyAndDimming() = runBlocking {
        helper.set(Prefs.enableWallpaperOnDrawer, true)
        helper.set(Prefs.setWallpaperToThemeColor, true)
        helper.set(Prefs.dimWallpaper, true)
        helper.chooseBackground(WallpaperSource.Aurora)
        val prefs = helper.getMainPreferencesFlow().first()
        assertFalse(prefs.enableWallpaper)
        assertTrue(prefs.enableWallpaperOnDrawer)
        assertFalse(prefs.setWallpaperToThemeColor)
        assertTrue(prefs.dimWallpaper)
        assertTrue(prefs.lightTextOnWallpaper)
    }

    @Test fun replacingAndRemovingActivePhoto() = runBlocking {
        helper.chooseBackground(WallpaperSource.Photo, newPhoto = true)
        helper.chooseBackground(WallpaperSource.Photo, newPhoto = true)
        val prefs = helper.getMainPreferencesFlow().first()
        assertTrue(prefs.enableWallpaper)
        assertEquals(2L, prefs.photoVersion)
        helper.forgetPhoto()
        val cleared = helper.getMainPreferencesFlow().first()
        assertEquals(0L, cleared.photoVersion)
        assertFalse(cleared.enableWallpaper)
        assertEquals(WallpaperSource.Phone, cleared.wallpaperSource)
    }
}
