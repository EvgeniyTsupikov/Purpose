package io.github.evgeniytsupikov.purpose.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTest {

    private fun session(now: Long) =
        Session("id", "pkg", "App", "task", test = false, checkDueActiveMs = 60_000, resumedAt = now)

    @Test
    fun `active time counts only while on screen`() {
        val s = session(now = 0)
        s.pause(now = 10_000, wallNow = 0)
        assertTrue(s.isPaused)
        assertEquals(10_000, s.activeMs(now = 50_000))

        val away = s.resume(now = 50_000)
        assertEquals(40_000, away)
        assertFalse(s.isPaused)
        assertEquals(15_000, s.activeMs(now = 55_000))
        assertEquals(15, s.activeSeconds(now = 55_500))
    }

    @Test
    fun `pause remembers when the app left`() {
        val s = session(now = 0)
        s.pause(now = 7, wallNow = 123)
        assertEquals(7L, s.leftAt)
        assertEquals(123L, s.leftAtWall)
        s.resume(now = 8)
        assertEquals(null, s.leftAt)
    }
}
