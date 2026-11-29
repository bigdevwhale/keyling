package app.keyling

import app.keyling.data.Entry
import app.keyling.data.Settings
import app.keyling.domain.Stats
import org.junit.Assert.assertEquals
import org.junit.Test

/** #15: the ghost runs at the last sprints' average, so one odd count doesn't set it out of reach. */
class GhostTest {
    private fun sprint(at: Long, words: Int, minutes: Int) = Entry(bookId = 1, day = 20000, at = at, kind = "sprint", words = words, minutes = minutes)

    @Test fun averageOfTheLastFive() {
        // an odd 15-minute sprint of 3000 words long ago, then five ordinary ones at 20 wpm
        val e = listOf(sprint(1, 3000, 15)) + (2L..6L).map { sprint(it, 300, 15) }
        val s = Settings(bestSprint = 2000)
        assertEquals(200, Stats(emptyList(), e, emptyList(), s, 20000).ghost())
        assertEquals(2000, Stats(emptyList(), e, emptyList(), s.copy(ghostBest = true), 20000).ghost())
    }

    @Test fun noSprintsYet() = assertEquals(0, Stats(emptyList(), emptyList(), emptyList(), Settings(), 20000).ghost())
}
