package app.keyling

import app.keyling.domain.dayOf
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** The day begins at the hour one picks (#12). */
class DayTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private fun at(h: Int, m: Int) = LocalDate.of(2026, 12, 4).atTime(h, m).atZone(zone).toInstant().toEpochMilli()
    private val dec4 = LocalDate.of(2026, 12, 4).toEpochDay()

    @Test fun midnightByDefault() {
        assertEquals(dec4, dayOf(at(0, 30), 0, zone))
        assertEquals(dec4 - 1, dayOf(at(23, 59) - 86_400_000L, 0, zone))
    }

    @Test fun pastMidnightIsStillYesterday() {
        assertEquals(dec4 - 1, dayOf(at(1, 30), 4, zone))
        assertEquals(dec4 - 1, dayOf(at(3, 59), 4, zone))
        assertEquals(dec4, dayOf(at(4, 0), 4, zone))
    }

}
