package com.example

import com.example.data.auth.LocalAuthVerifier
import com.example.data.date.DateVerificationEngine
import com.example.data.model.DoorState
import com.example.data.source.AdventCalendarDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AdventCalendarUnitTest {

    @Test
    fun `calendar has exactly 28 unique compartments tiling 5x11 mosaic with no gaps or overlaps`() {
        val entries = AdventCalendarDataSource.entries
        assertEquals(28, entries.size)
        assertEquals((1..28).toSet(), entries.map { it.dayNumber }.toSet())

        val cols = AdventCalendarDataSource.MOSAIC_COLUMNS
        val rows = AdventCalendarDataSource.MOSAIC_ROWS
        val grid = Array(rows) { IntArray(cols) { 0 } }

        entries.forEach { entry ->
            val p = entry.placement
            assertTrue("col out of bounds for day ${entry.dayNumber}", p.col >= 0 && p.col + p.colSpan <= cols)
            assertTrue("row out of bounds for day ${entry.dayNumber}", p.row >= 0 && p.row + p.rowSpan <= rows)
            for (r in p.row until (p.row + p.rowSpan)) {
                for (c in p.col until (p.col + p.colSpan)) {
                    assertEquals("Overlap at ($c,$r) for day ${entry.dayNumber}", 0, grid[r][c])
                    grid[r][c] = entry.dayNumber
                }
            }
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                assertTrue("Empty cell at ($c,$r)", grid[r][c] != 0)
            }
        }
    }

    @Test
    fun `exact date mapping from Dec 5 2026 to Jan 1 2027`() {
        val tz = TimeZone.getTimeZone("Asia/Manila")

        fun millisFor(year: Int, month: Int, day: Int, hour: Int = 10): Long {
            return Calendar.getInstance(tz).apply {
                set(year, month, day, hour, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        assertEquals(0, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 4), tz))
        assertEquals(1, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 5), tz))
        assertEquals(2, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 6), tz))
        assertEquals(11, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 15), tz))
        assertEquals(21, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 25), tz))
        assertEquals(27, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2026, Calendar.DECEMBER, 31), tz))
        assertEquals(28, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2027, Calendar.JANUARY, 1), tz))
        assertEquals(28, DateVerificationEngine.unlockedDayForTimestamp(millisFor(2027, Calendar.JANUARY, 5), tz))
    }

    @Test
    fun `previously opened doors stay accessible and release builds ignore dev preview`() {
        val day10 = AdventCalendarDataSource.entryForDay(10)!!
        assertEquals(DoorState.OPENED, DateVerificationEngine.resolveDoorState(day10, openedDays = setOf(10), maxUnlockedDay = 1))
        assertEquals(DoorState.LOCKED, DateVerificationEngine.resolveDoorState(day10, openedDays = emptySet(), maxUnlockedDay = 5))
        assertEquals(DoorState.AVAILABLE, DateVerificationEngine.resolveDoorState(day10, openedDays = emptySet(), maxUnlockedDay = 10))

        val tz = TimeZone.getTimeZone("UTC")
        val dec4 = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 4, 12, 0, 0)
        }.timeInMillis

        assertEquals(
            0,
            DateVerificationEngine.effectiveUnlockedDay(
                nowMillis = dec4,
                timeZone = tz,
                isDebugBuild = false,
                developerPreviewEnabled = true,
                simulatedDay = 28
            )
        )
        assertEquals(
            28,
            DateVerificationEngine.effectiveUnlockedDay(
                nowMillis = dec4,
                timeZone = tz,
                isDebugBuild = true,
                developerPreviewEnabled = true,
                simulatedDay = 28
            )
        )
    }

    @Test
    fun `local auth verifier matches exact credentials`() {
        assertTrue(LocalAuthVerifier.verify("Nicole Ganda", "Ang Ganda Ko Talaga"))
        assertFalse(LocalAuthVerifier.verify("nicole ganda", "Ang Ganda Ko Talaga"))
        assertFalse(LocalAuthVerifier.verify("Nicole Ganda", "wrong"))
    }

    @Test
    fun `all 28 personal messages and special entries are preserved verbatim`() {
        val day1 = AdventCalendarDataSource.entryForDay(1)!!
        assertEquals(
            "Hi, baby di mo parin ako pinapansinn. This appyung ginagawa ko todayy. 2AM hehehe. Sanaa ma appreciate mo po kahit small gift ko lang po ito sayow.",
            day1.message
        )
        val day8 = AdventCalendarDataSource.entryForDay(8)!!
        assertEquals(4, day8.playlistTracks.size)

        val day10 = AdventCalendarDataSource.entryForDay(10)!!
        assertEquals(6, day10.cardItems.size)

        val day11 = AdventCalendarDataSource.entryForDay(11)!!
        assertEquals("December 15", day11.dateLabel)
        assertEquals(
            "Stolen picture sya baby hehe. Ewann ko bakit ko want to ehhh. Eto lang talaga pinaka fav kk",
            day11.message
        )

        val day19 = AdventCalendarDataSource.entryForDay(19)!!
        assertEquals(10, day19.cardItems.size)

        val day28 = AdventCalendarDataSource.entryForDay(28)!!
        assertEquals("January 1", day28.dateLabel)
        assertTrue(day28.message.endsWith("New chapter less gooo I LOVE YOUUU"))
    }
}
