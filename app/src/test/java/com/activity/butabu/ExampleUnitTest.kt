package com.activity.butabu

import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Objects
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun defaultMainWordsCoverAllDifficultiesAndCategories() {
        val difficulties = listOf("sade", "orta", "cetin")
        for (diff in difficulties) {
            val words = Objects.getDefaultMainWordsFiltered("difficulty", diff)
            assertTrue("Expected words for difficulty '$diff'", words.size >= 15)
            words.forEach { w ->
                assertTrue("Blank mainWord", w.mainWord.isNotBlank())
                assertTrue("Need at least 4 prohibited words for ${w.mainWord}", w.prohibitedWords.size >= 4)
            }
        }

        val categories = listOf("Əşya", "Yer", "Yemək", "Heyvan")
        for (cat in categories) {
            val words = Objects.getDefaultMainWordsFiltered("category", cat)
            assertTrue("Expected words for category '$cat'", words.size >= 15)
        }
    }

    @Test
    fun defaultSoloWordsHaveValidSpoilers() {
        assertTrue(Objects.defaultSoloWords.size >= 25)
        Objects.defaultSoloWords.forEach { w ->
            assertTrue("Blank solo mainWord", w.mainWord.isNotBlank())
            assertEquals("Expected 6 spoilers for ${w.mainWord}", 6, w.spoilers.size)
        }
    }

    @Test
    fun team2ResetDoesNotAffectTeam1AndResetsTeam2() {
        Team1.totalCorrect = 5
        Team1.totalCancelled = 2
        Team1.totalNext = 1
        Team1.played = true

        Team2.totalCorrect = 4
        Team2.totalCancelled = 3
        Team2.totalNext = 2
        Team2.played = true

        Team2.reset()

        assertEquals(0, Team2.totalCorrect)
        assertEquals(0, Team2.totalCancelled)
        assertEquals(0, Team2.totalNext)
        assertFalse(Team2.played)

        assertEquals(5, Team1.totalCorrect)
        assertEquals(2, Team1.totalCancelled)
        assertEquals(1, Team1.totalNext)
        assertTrue(Team1.played)

        Team1.reset()
        assertEquals(0, Team1.totalCorrect)
        assertFalse(Team1.played)
    }

    @Test
    fun wordCountsAndGamePropertiesResetProperly() {
        WordCounts.correctWord = 7
        WordCounts.cancelledWord = 3
        WordCounts.nextWord = 2
        GameProperties.roundCurrent = 4

        WordCounts.reset()
        GameProperties.reset()

        assertEquals(0, WordCounts.correctWord)
        assertEquals(0, WordCounts.cancelledWord)
        assertEquals(0, WordCounts.nextWord)
        assertEquals(1, GameProperties.roundCurrent)
    }
}
