package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.AppTimerStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppTimerStoreTest {

    @Test
    fun `timer enforces limit persists usage supports reset and rolls over next day`() {
        var fakeDay = "2026-12-19"
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = AppTimerStore(context, todayKeyProvider = { fakeDay })

        // Default is off
        assertFalse(store.state.value.isEnabled)
        assertFalse(store.state.value.isTimeUp)
        assertFalse(store.tickSeconds(10))

        // Set 1 minute limit and tick 59s -> not expired yet
        store.setLimitMinutes(1)
        assertTrue(store.state.value.isEnabled)
        assertFalse(store.tickSeconds(59))
        assertEquals(59, store.state.value.usedSecondsToday)
        assertEquals(1, store.state.value.remainingSeconds)
        assertFalse(store.state.value.isTimeUp)

        // Final second expires timer and persists immediately
        assertTrue(store.tickSeconds(1))
        assertTrue(store.state.value.isTimeUp)
        assertEquals(0, store.state.value.remainingSeconds)

        // Reloading store on the same day preserves limit and expired state
        val reloadedSameDay = AppTimerStore(context, todayKeyProvider = { fakeDay })
        assertEquals(1, reloadedSameDay.state.value.limitMinutes)
        assertTrue(reloadedSameDay.state.value.isTimeUp)

        // Reset clears usage while keeping the selected limit
        reloadedSameDay.resetToday()
        assertEquals(0, reloadedSameDay.state.value.usedSecondsToday)
        assertFalse(reloadedSameDay.state.value.isTimeUp)
        assertEquals(1, reloadedSameDay.state.value.limitMinutes)

        // Tick some seconds, flush, then simulate next calendar day auto-reset
        reloadedSameDay.tickSeconds(5)
        reloadedSameDay.flush()
        fakeDay = "2026-12-20"
        val reloadedNextDay = AppTimerStore(context, todayKeyProvider = { fakeDay })
        assertEquals(1, reloadedNextDay.state.value.limitMinutes)
        assertEquals(0, reloadedNextDay.state.value.usedSecondsToday)
        assertFalse(reloadedNextDay.state.value.isTimeUp)
    }

    @Test
    fun `formatDuration renders MM SS and H MM SS cleanly`() {
        assertEquals("00:00", AppTimerStore.formatDuration(0))
        assertEquals("05:09", AppTimerStore.formatDuration(309))
        assertEquals("1:00:00", AppTimerStore.formatDuration(3600))
    }
}
