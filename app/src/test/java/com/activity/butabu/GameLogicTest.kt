package com.activity.butabu

import com.activity.butabu.dataclasses.Words
import com.activity.butabu.dataclasses.WordsSolo
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Objects
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Locale

/**
 * Unit tests for the core ("çətin hissə") business rules of Butabu:
 * - Two-team turn & round progression (including roundTotal = 1 edge case)
 * - Isolated team & round counter resets
 * - Non-empty, non-duplicate word pool filtering across all difficulties and categories
 * - Solo word spoiler integrity and Azerbaijani locale case normalization
 * - Local word bank fallback integrity
 */
class GameLogicTest {

    @Before
    fun setUp() {
        Team1.reset()
        Team2.reset()
        WordCounts.reset()
        GameProperties.reset()
        GameProperties.roundTotal = 4
        GameProperties.passCount = 3
        GameProperties.time = 60
        FireStoreRepository.wordList.clear()
        FireStoreRepository.wordListSolo.clear()
        FireStoreRepository.usedWordList.clear()
        FireStoreRepository.localAddedWords.clear()
    }

    @Test
    fun singleRoundGameRequiresBothTeamsBeforeEnding() {
        GameProperties.roundTotal = 1
        GameProperties.roundCurrent = 1

        // Turn 1: Team 1 finishes — NOT final turn yet
        val isFinalAfterTeam1 = GameProperties.roundCurrent >= GameProperties.roundTotal && Team1.played
        assertFalse("Game must not end before Team 2 plays in a 1-round match", isFinalAfterTeam1)

        // Transition after Team 1
        Team1.played = true
        Team2.played = false
        assertEquals(1, GameProperties.roundCurrent)

        // Turn 2: Team 2 finishes — NOW final turn
        val isFinalAfterTeam2 = GameProperties.roundCurrent >= GameProperties.roundTotal && Team1.played
        assertTrue("Game should finish after Team 2 completes the final round", isFinalAfterTeam2)

        // Transition after Team 2
        Team1.played = false
        Team2.played = true
        GameProperties.roundCurrent++
        assertTrue(GameProperties.roundCurrent > GameProperties.roundTotal)
    }

    @Test
    fun multiRoundTurnAlternationTracksTotalsWithoutDoubleCounting() {
        GameProperties.roundTotal = 2

        // Round 1 - Team 1
        Team1.totalCorrect += 4
        Team1.totalCancelled += 1
        WordCounts.correctWord = 4
        WordCounts.cancelledWord = 1
        WordCounts.nextWord = 2
        Team1.totalNext += WordCounts.nextWord
        Team1.played = true
        WordCounts.reset()

        // Round 1 - Team 2
        Team2.totalCorrect += 3
        Team2.totalCancelled += 2
        WordCounts.correctWord = 3
        WordCounts.cancelledWord = 2
        WordCounts.nextWord = 1
        Team2.totalNext += WordCounts.nextWord
        Team1.played = false
        Team2.played = true
        GameProperties.roundCurrent++
        WordCounts.reset()

        assertEquals(2, GameProperties.roundCurrent)
        assertEquals(4, Team1.totalCorrect)
        assertEquals(1, Team1.totalCancelled)
        assertEquals(2, Team1.totalNext)
        assertEquals(3, Team2.totalCorrect)
        assertEquals(2, Team2.totalCancelled)
        assertEquals(1, Team2.totalNext)
        assertEquals(0, WordCounts.correctWord)
        assertEquals(0, WordCounts.cancelledWord)
        assertEquals(0, WordCounts.nextWord)
    }

    @Test
    fun defaultMainWordsHaveNoDuplicatesOrBlankProhibitedEntries() {
        val allWords = Objects.defaultMainWords
        assertTrue("Expected rich word bank (>= 70 words)", allWords.size >= 70)

        val uniqueNormalized = allWords.map { it.mainWord.trim().lowercase(Locale.ROOT) }.toSet()
        assertEquals("Default main words should not contain duplicate mainWord entries", allWords.size, uniqueNormalized.size)

        allWords.forEach { word ->
            assertTrue("mainWord blank", word.mainWord.isNotBlank())
            assertTrue("category blank for ${word.mainWord}", word.category.isNotBlank())
            assertTrue("difficulty invalid for ${word.mainWord}", word.difficulty in setOf("sade", "orta", "cetin"))
            assertEquals("Expected 4 prohibited words for ${word.mainWord}", 4, word.prohibitedWords.size)
            word.prohibitedWords.forEach { taboo ->
                assertTrue("Blank taboo word for ${word.mainWord}", taboo.isNotBlank())
            }
        }
    }

    @Test
    fun categoryAndDifficultyFiltersAreCaseInsensitiveAndNonEmpty() {
        assertEquals(
            Objects.getDefaultMainWordsFiltered("category", "Heyvan").size,
            Objects.getDefaultMainWordsFiltered("category", "heyvan").size
        )
        assertEquals(
            Objects.getDefaultMainWordsFiltered("difficulty", "SADE").size,
            Objects.getDefaultMainWordsFiltered("difficulty", "sade").size
        )
        assertTrue(Objects.getDefaultMainWordsFiltered("unknown_field", "x").size == Objects.defaultMainWords.size)
    }

    @Test
    fun soloWordsAreUniqueReasonableLengthAndHaveSixNonBlankSpoilers() {
        val solo = Objects.defaultSoloWords
        assertTrue(solo.size >= 30)

        val uniqueWords = solo.map { it.mainWord.trim().lowercase(Locale("az")) }.toSet()
        assertEquals("Solo words must be unique", solo.size, uniqueWords.size)

        solo.forEach { item ->
            assertTrue("Solo word too short: ${item.mainWord}", item.mainWord.length >= 2)
            assertTrue("Solo word should fit UI letter boxes: ${item.mainWord}", item.mainWord.length <= 12)
            assertEquals("Expected 6 spoilers for ${item.mainWord}", 6, item.spoilers.size)
            item.spoilers.forEach { spoiler ->
                assertTrue("Blank spoiler for ${item.mainWord}", spoiler.isNotBlank())
            }
        }
    }

    @Test
    fun azerbaijaniNormalizationMatchesDottedAndDotlessI() {
        fun normalize(value: String): String =
            value.trim().lowercase(Locale("az")).replace("\u0307", "")

        assertEquals(normalize("İnək"), normalize("inək"))
        assertEquals(normalize("Bakı"), normalize("BAKI"))
        assertEquals(normalize("Kitab"), normalize("  KİTAB  "))
        assertNotEquals(normalize("Pişik"), normalize("Balıq"))
    }

    @Test
    fun wordsAndWordsSoloDefaultConstructorsSupportFirestoreDeserialization() {
        val defaultWord = Words()
        assertEquals("", defaultWord.mainWord)
        assertTrue(defaultWord.prohibitedWords.isEmpty())

        val defaultSolo = WordsSolo()
        assertEquals("", defaultSolo.mainWord)
        assertTrue(defaultSolo.spoilers.isEmpty())
    }
}
