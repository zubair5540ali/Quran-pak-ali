package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesStore
import com.example.ui.tasbeeh.RotatingDhikrCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RotatingDhikrUnlockTest {

    @Test
    fun datastorePersistsSequentialSixDhikrRotationAndWrapAround() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)

        // Default before any completion points to index -1 -> first launch shows index 0 (SubhanAllah)
        val initial = store.preferences.first()
        val firstLaunchIndex = RotatingDhikrCatalog.nextIndexAfter(initial.lastCompletedDhikrIndex)
        assertEquals(0, firstLaunchIndex)
        assertEquals("SubhanAllah", RotatingDhikrCatalog.dhikrAt(firstLaunchIndex).englishTitle)

        // Walk through all 6 fresh-launch completions and verify wrap-around to index 0
        for (expectedIdx in 0 until RotatingDhikrCatalog.TOTAL_COUNT) {
            val prefsBefore = store.preferences.first()
            val shownIdx = RotatingDhikrCatalog.nextIndexAfter(prefsBefore.lastCompletedDhikrIndex)
            assertEquals("Expected Dhikr index $expectedIdx", expectedIdx, shownIdx)

            // User completes 7/7 for shownIdx
            store.setLastCompletedDhikrIndex(shownIdx)

            val prefsAfter = store.preferences.first()
            assertEquals(shownIdx, prefsAfter.lastCompletedDhikrIndex)
            assertEquals(7, prefsAfter.tasbeehUnlockCount)
            assertTrue(prefsAfter.tasbeehUnlockCompleted)
        }

        // Next fresh launch after completing #6 (index 5) loops back to #1 (SubhanAllah, index 0)
        val afterCycle = store.preferences.first()
        assertEquals(5, afterCycle.lastCompletedDhikrIndex)
        assertEquals(0, RotatingDhikrCatalog.nextIndexAfter(afterCycle.lastCompletedDhikrIndex))
    }

    @Test
    fun datastorePersistsOptionalBeadClickSoundPreference() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)

        // Default is enabled
        assertTrue(store.preferences.first().dhikrUnlockSoundEnabled)

        store.setDhikrUnlockSoundEnabled(false)
        assertFalse(store.preferences.first().dhikrUnlockSoundEnabled)

        store.setDhikrUnlockSoundEnabled(true)
        assertTrue(store.preferences.first().dhikrUnlockSoundEnabled)
    }
}
