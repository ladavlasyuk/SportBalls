package com.sportballs.app.mkwsmz

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class GameTest {
    @Test
    fun fullTimeStopsClockAndPreservesScore() {
        for (arena in Arena.entries) for (tactic in Tactic.entries) {
            val random = Random(arena.ordinal)
            var game = Match()
            repeat(90) {
                game = game.advance(arena, tactic, random)
                assertEquals(it + 1, game.minute)
                assertTrue(game.possession in 0..100)
                listOf(game.home, game.away).forEach { team ->
                    assertTrue(team.goals <= team.onTarget && team.onTarget <= team.shots)
                }
                assertTrue(game.home.shots + game.away.shots <= game.minute)
            }
            assertTrue(game.finished)
            assertEquals(game, game.advance(arena, tactic, random))
            assertEquals(game.home.goals, Record.fromMatch(arena, game).scored)
        }
    }

    @Test
    fun reachChangesWithDifficultyAndKeeperPosition() {
        val easy = Arena.Emerald
        assertEquals(Outcome.Goal, takeKick(easy, .62f, .5f, 0f).outcome)
        assertEquals(Outcome.Saved, takeKick(Arena.Violet, .62f, .5f, 0f).outcome)
        assertEquals(Outcome.Saved, takeKick(easy, .62f, .5f, .45f).outcome)
        assertEquals(Outcome.Goal, takeKick(Arena.Violet, -.9f, .2f, .59f).outcome)
        assertEquals(Outcome.Wide, takeKick(easy, 1.01f, .5f, .5f).outcome)
        assertEquals(Outcome.Wide, takeKick(easy, .3f, -.01f, 0f).outcome)
        assertEquals(Outcome.Wide, takeKick(easy, -.3f, 1.01f, 0f).outcome)
    }

    @Test
    fun levelsAndModesHaveIndependentTotals() {
        val arena = Arena.Azure
        val rows = listOf(
            Record(arena, Mode.MatchSim, 3, 0, 7, 5, 65),
            Record(arena, Mode.MatchSim, 1, 1, 4, 3, 40),
            Record(arena, Mode.MatchSim, 0, 1, 6, 3, 51),
            Record.fromKicks(arena, List(5) { Outcome.Goal }),
            Record.fromKicks(arena, listOf(Outcome.Goal, Outcome.Goal, Outcome.Wide, Outcome.Saved, Outcome.Goal)),
            Record(Arena.Sunset, Mode.MatchSim, 9, 0, 9, 9, 80)
        )
        with(Statistics(arena, rows)) {
            assertEquals(3, played)
            assertEquals(1, wins)
            assertEquals(1, draws)
            assertEquals(1, losses)
            assertEquals(33, winRate)
            assertEquals(4, goals)
            assertEquals(2, conceded)
            assertEquals(1, cleanSheets)
            assertEquals(52, possession)
            assertEquals(17, shots)
            assertEquals(11, accurate)
            assertEquals(80, conversion)
            assertEquals(10, penalties)
            assertEquals(1, saved)
            assertEquals(1, wide)
            assertEquals(1, perfect)
            assertEquals(5, best)
        }
        with(Statistics(Arena.Violet, rows)) {
            assertEquals(0, played)
            assertEquals(0, possession)
            assertEquals(0, winRate)
            assertEquals(0, conversion)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun noPartialRounds() {
        Record.fromKicks(Arena.Azure, listOf(Outcome.Goal))
    }

    @Test(expected = IllegalArgumentException::class)
    fun noPartialMatches() {
        Record.fromMatch(Arena.Azure, Match(minute = 89))
    }
}
