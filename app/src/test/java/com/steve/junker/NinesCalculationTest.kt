package com.steve.junker

import com.steve.junker.data.models.HoleScore
import com.steve.junker.data.models.NinesTeamMode
import com.steve.junker.data.models.Player
import com.steve.junker.data.models.Team
import com.steve.junker.data.models.calculateNinesPoints
import org.junit.Assert.assertEquals
import org.junit.Test

class NinesCalculationTest {

    private val p1 = Player("p1", "Alice", 5)
    private val p2 = Player("p2", "Bob", 10)
    private val p3 = Player("p3", "Charlie", 15)
    private val p4 = Player("p4", "Dave", 20)

    private fun emptyHoles(): MutableList<HoleScore> = MutableList(18) { HoleScore() }

    @Test
    fun `three players no ties returns 5-3-1`() {
        val players = listOf(p1, p2, p3)
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 4) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 5) }
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = false)

        assertEquals(5, result.holePoints["p1"]!![0])
        assertEquals(3, result.holePoints["p2"]!![0])
        assertEquals(1, result.holePoints["p3"]!![0])
        assertEquals(5, result.playerTotals["p1"])
        assertEquals(3, result.playerTotals["p2"])
        assertEquals(1, result.playerTotals["p3"])
    }

    @Test
    fun `three players two-way tie for first returns 4-4-1`() {
        val players = listOf(p1, p2, p3)
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 3) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 4) }
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = false)

        assertEquals(4, result.holePoints["p1"]!![0])
        assertEquals(4, result.holePoints["p2"]!![0])
        assertEquals(1, result.holePoints["p3"]!![0])
    }

    @Test
    fun `four players no ties returns 7-5-3-1`() {
        val players = listOf(p1, p2, p3, p4)
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 4) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 5) },
            "p4" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 6) }
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = false)

        assertEquals(7, result.holePoints["p1"]!![0])
        assertEquals(5, result.holePoints["p2"]!![0])
        assertEquals(3, result.holePoints["p3"]!![0])
        assertEquals(1, result.holePoints["p4"]!![0])
    }

    @Test
    fun `four players tie scenarios match 6-6-3-1, 5-5-5-1, and 4-4-4-4`() {
        val players = listOf(p1, p2, p3, p4)

        // Hole 1: 2-way tie for 1st -> 6-6-3-1
        // Hole 2: 3-way tie for 1st -> 5-5-5-1
        // Hole 3: 4-way tie -> 4-4-4-4
        val scores = mapOf(
            "p1" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 4, netScore = 3)
                this[1] = HoleScore(grossScore = 4, netScore = 4)
                this[2] = HoleScore(grossScore = 4, netScore = 4)
            },
            "p2" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 4, netScore = 3)
                this[1] = HoleScore(grossScore = 4, netScore = 4)
                this[2] = HoleScore(grossScore = 4, netScore = 4)
            },
            "p3" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 5, netScore = 4)
                this[1] = HoleScore(grossScore = 4, netScore = 4)
                this[2] = HoleScore(grossScore = 4, netScore = 4)
            },
            "p4" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 6, netScore = 5)
                this[1] = HoleScore(grossScore = 6, netScore = 5)
                this[2] = HoleScore(grossScore = 4, netScore = 4)
            }
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = false)

        assertEquals(6, result.holePoints["p1"]!![0])
        assertEquals(6, result.holePoints["p2"]!![0])
        assertEquals(3, result.holePoints["p3"]!![0])
        assertEquals(1, result.holePoints["p4"]!![0])

        assertEquals(5, result.holePoints["p1"]!![1])
        assertEquals(5, result.holePoints["p2"]!![1])
        assertEquals(5, result.holePoints["p3"]!![1])
        assertEquals(1, result.holePoints["p4"]!![1])

        assertEquals(4, result.holePoints["p1"]!![2])
        assertEquals(4, result.holePoints["p2"]!![2])
        assertEquals(4, result.holePoints["p3"]!![2])
        assertEquals(4, result.holePoints["p4"]!![2])

        assertEquals(15, result.playerTotals["p1"])
        assertEquals(15, result.playerTotals["p2"])
        assertEquals(12, result.playerTotals["p3"])
        assertEquals(6, result.playerTotals["p4"])
    }

    @Test
    fun `blitz awards all points when sole lowest is 2 or more strokes better`() {
        val players3 = listOf(p1, p2, p3)
        val scores3 = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 2) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 4) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 5) }
        )

        val result3 = calculateNinesPoints(scores3, players3, isBlitzEnabled = true)
        assertEquals(9, result3.holePoints["p1"]!![0])
        assertEquals(0, result3.holePoints["p2"]!![0])
        assertEquals(0, result3.holePoints["p3"]!![0])

        val players4 = listOf(p1, p2, p3, p4)
        val scores4 = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 2) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 4) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 5) },
            "p4" to emptyHoles().apply { this[0] = HoleScore(grossScore = 7, netScore = 6) }
        )

        val result4 = calculateNinesPoints(scores4, players4, isBlitzEnabled = true)
        assertEquals(16, result4.holePoints["p1"]!![0])
        assertEquals(0, result4.holePoints["p2"]!![0])
        assertEquals(0, result4.holePoints["p3"]!![0])
        assertEquals(0, result4.holePoints["p4"]!![0])
    }

    @Test
    fun `blitz does not trigger if margin is 1 stroke or tied`() {
        val players = listOf(p1, p2, p3)
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 4) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 6) }
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = true)
        assertEquals(5, result.holePoints["p1"]!![0])
        assertEquals(3, result.holePoints["p2"]!![0])
        assertEquals(1, result.holePoints["p3"]!![0])
    }

    @Test
    fun `incomplete hole where any player has grossScore 0 is skipped`() {
        val players = listOf(p1, p2, p3)
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 4) },
            "p3" to emptyHoles() // grossScore = 0
        )

        val result = calculateNinesPoints(scores, players, isBlitzEnabled = true)
        assertEquals(0, result.holePoints["p1"]!![0])
        assertEquals(0, result.holePoints["p2"]!![0])
        assertEquals(0, result.holePoints["p3"]!![0])
        assertEquals(0, result.playerTotals["p1"])
    }

    @Test
    fun `2v2 COMBINED_INDIVIDUAL sums 16-point individual results per team`() {
        val players = listOf(p1, p2, p3, p4)
        val teams = listOf(
            Team("t1", "Alice / Bob", listOf("p1", "p2")),
            Team("t2", "Charlie / Dave", listOf("p3", "p4"))
        )
        // Nets: p1=3 (7 pts), p3=4 (5 pts), p2=5 (3 pts), p4=6 (1 pt)
        // Team 1 = 7 + 3 = 10 pts, Team 2 = 5 + 1 = 6 pts
        val scores = mapOf(
            "p1" to emptyHoles().apply { this[0] = HoleScore(grossScore = 3, netScore = 3) },
            "p2" to emptyHoles().apply { this[0] = HoleScore(grossScore = 5, netScore = 5) },
            "p3" to emptyHoles().apply { this[0] = HoleScore(grossScore = 4, netScore = 4) },
            "p4" to emptyHoles().apply { this[0] = HoleScore(grossScore = 6, netScore = 6) }
        )

        val result = calculateNinesPoints(
            scores = scores,
            activePlayers = players,
            isBlitzEnabled = false,
            teams = teams,
            useTeams = true,
            ninesTeamMode = NinesTeamMode.COMBINED_INDIVIDUAL
        )

        assertEquals(7, result.holePoints["p1"]!![0])
        assertEquals(3, result.holePoints["p2"]!![0])
        assertEquals(5, result.holePoints["p3"]!![0])
        assertEquals(1, result.holePoints["p4"]!![0])

        assertEquals(10.0, result.teamNinesPoints["t1"]!![0], 0.01)
        assertEquals(6.0, result.teamNinesPoints["t2"]!![0], 0.01)
        assertEquals(10.0, result.teamNinesTotals["t1"]!!, 0.01)
        assertEquals(6.0, result.teamNinesTotals["t2"]!!, 0.01)
    }

    @Test
    fun `2v2 BEST_BALL distributes 6-3, 4_5-4_5 tie, and 9-0 blitz`() {
        val players = listOf(p1, p2, p3, p4)
        val teams = listOf(
            Team("t1", "Alice / Bob", listOf("p1", "p2")),
            Team("t2", "Charlie / Dave", listOf("p3", "p4"))
        )

        val scores = mapOf(
            // Hole 1: Team1 best=3, Team2 best=4 (diff=1) -> 6.0 / 3.0
            // Hole 2: Team1 best=4, Team2 best=4 (tie) -> 4.5 / 4.5
            // Hole 3: Team1 best=5, Team2 best=3 (diff=2, blitz) -> 0.0 / 9.0
            "p1" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 3, netScore = 3)
                this[1] = HoleScore(grossScore = 4, netScore = 4)
                this[2] = HoleScore(grossScore = 5, netScore = 5)
            },
            "p2" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 6, netScore = 6)
                this[1] = HoleScore(grossScore = 5, netScore = 5)
                this[2] = HoleScore(grossScore = 6, netScore = 6)
            },
            "p3" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 4, netScore = 4)
                this[1] = HoleScore(grossScore = 4, netScore = 4)
                this[2] = HoleScore(grossScore = 3, netScore = 3)
            },
            "p4" to emptyHoles().apply {
                this[0] = HoleScore(grossScore = 5, netScore = 5)
                this[1] = HoleScore(grossScore = 6, netScore = 6)
                this[2] = HoleScore(grossScore = 5, netScore = 5)
            }
        )

        val result = calculateNinesPoints(
            scores = scores,
            activePlayers = players,
            isBlitzEnabled = true,
            teams = teams,
            useTeams = true,
            ninesTeamMode = NinesTeamMode.BEST_BALL
        )

        assertEquals(6.0, result.teamNinesPoints["t1"]!![0], 0.01)
        assertEquals(3.0, result.teamNinesPoints["t2"]!![0], 0.01)

        assertEquals(4.5, result.teamNinesPoints["t1"]!![1], 0.01)
        assertEquals(4.5, result.teamNinesPoints["t2"]!![1], 0.01)

        assertEquals(0.0, result.teamNinesPoints["t1"]!![2], 0.01)
        assertEquals(9.0, result.teamNinesPoints["t2"]!![2], 0.01)

        assertEquals(10.5, result.teamNinesTotals["t1"]!!, 0.01)
        assertEquals(16.5, result.teamNinesTotals["t2"]!!, 0.01)
    }
}
