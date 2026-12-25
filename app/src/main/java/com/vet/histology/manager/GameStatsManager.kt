package com.vet.histology.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vet.histology.data.model.GameStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.statsStore by preferencesDataStore(name = "game_stats")

class GameStatsManager(private val context: Context) {

    private object Keys {
        val mqRounds = intPreferencesKey("mq_rounds")
        val mqCorrect = intPreferencesKey("mq_correct")
        val mqTotal = intPreferencesKey("mq_total")
        val mqBestStreak = intPreferencesKey("mq_best_streak")
        val prGames = intPreferencesKey("pr_games")
        val prBestTime = intPreferencesKey("pr_best_time")
        val prFlawless = intPreferencesKey("pr_flawless")
        val prTotalMoves = intPreferencesKey("pr_total_moves")
        val sqRuns = intPreferencesKey("sq_runs")
        val sqCompleted = intPreferencesKey("sq_completed")
        val sqBestTime = intPreferencesKey("sq_best_time")
        val clLevels = intPreferencesKey("cl_levels")
        val clPerfect = intPreferencesKey("cl_perfect")
        val clCorrect = intPreferencesKey("cl_correct")
        val rnGames = intPreferencesKey("rn_games")
        val rnBestScore = intPreferencesKey("rn_best_score")
        val rnBestTime = intPreferencesKey("rn_best_time")
        val rnBestAtp = intPreferencesKey("rn_best_atp")
        val totalGames = intPreferencesKey("total_games")
    }

    val stats: Flow<GameStats> = context.statsStore.data.map { p ->
        GameStats(
            microQuizRounds = p[Keys.mqRounds] ?: 0,
            microQuizCorrect = p[Keys.mqCorrect] ?: 0,
            microQuizTotal = p[Keys.mqTotal] ?: 0,
            microQuizBestStreak = p[Keys.mqBestStreak] ?: 0,
            pairsGames = p[Keys.prGames] ?: 0,
            pairsBestTimeSec = p[Keys.prBestTime] ?: Int.MAX_VALUE,
            pairsFlawlessGames = p[Keys.prFlawless] ?: 0,
            pairsTotalMoves = p[Keys.prTotalMoves] ?: 0,
            sequenceRuns = p[Keys.sqRuns] ?: 0,
            sequenceCompleted = p[Keys.sqCompleted] ?: 0,
            sequenceBestTimeSec = p[Keys.sqBestTime] ?: Int.MAX_VALUE,
            coloringLevels = p[Keys.clLevels] ?: 0,
            coloringPerfectLevels = p[Keys.clPerfect] ?: 0,
            coloringCorrectItems = p[Keys.clCorrect] ?: 0,
            runnerGames = p[Keys.rnGames] ?: 0,
            runnerBestScore = p[Keys.rnBestScore] ?: 0,
            runnerBestTimeSec = p[Keys.rnBestTime] ?: 0,
            runnerBestAtp = p[Keys.rnBestAtp] ?: 0,
            totalGamesPlayed = p[Keys.totalGames] ?: 0
        )
    }

    suspend fun recordMicroQuizRound(correct: Int, total: Int) {
        context.statsStore.edit { p ->
            p[Keys.mqRounds] = (p[Keys.mqRounds] ?: 0) + 1
            p[Keys.mqCorrect] = (p[Keys.mqCorrect] ?: 0) + correct
            p[Keys.mqTotal] = (p[Keys.mqTotal] ?: 0) + total
            p[Keys.totalGames] = (p[Keys.totalGames] ?: 0) + 1
            val curBest = p[Keys.mqBestStreak] ?: 0
            if (correct > curBest) p[Keys.mqBestStreak] = correct
        }
    }

    suspend fun updateMicroQuizStreak(streak: Int) {
        context.statsStore.edit { p ->
            val curBest = p[Keys.mqBestStreak] ?: 0
            if (streak > curBest) p[Keys.mqBestStreak] = streak
        }
    }

    suspend fun recordPairsGame(timeSec: Int, moves: Int, flawless: Boolean) {
        context.statsStore.edit { p ->
            p[Keys.prGames] = (p[Keys.prGames] ?: 0) + 1
            p[Keys.prTotalMoves] = (p[Keys.prTotalMoves] ?: 0) + moves
            p[Keys.totalGames] = (p[Keys.totalGames] ?: 0) + 1
            val curBest = p[Keys.prBestTime] ?: Int.MAX_VALUE
            if (timeSec < curBest) p[Keys.prBestTime] = timeSec
            if (flawless) p[Keys.prFlawless] = (p[Keys.prFlawless] ?: 0) + 1
        }
    }

    suspend fun recordSequenceRun(completed: Int, bestTimeSec: Int) {
        context.statsStore.edit { p ->
            p[Keys.sqRuns] = (p[Keys.sqRuns] ?: 0) + 1
            p[Keys.sqCompleted] = (p[Keys.sqCompleted] ?: 0) + completed
            p[Keys.totalGames] = (p[Keys.totalGames] ?: 0) + 1
            val curBest = p[Keys.sqBestTime] ?: Int.MAX_VALUE
            if (bestTimeSec > 0 && bestTimeSec < curBest) p[Keys.sqBestTime] = bestTimeSec
        }
    }

    suspend fun recordColoringLevel(perfect: Boolean, correctItems: Int) {
        context.statsStore.edit { p ->
            p[Keys.clLevels] = (p[Keys.clLevels] ?: 0) + 1
            p[Keys.clCorrect] = (p[Keys.clCorrect] ?: 0) + correctItems
            p[Keys.totalGames] = (p[Keys.totalGames] ?: 0) + 1
            if (perfect) p[Keys.clPerfect] = (p[Keys.clPerfect] ?: 0) + 1
        }
    }

    suspend fun recordRunnerGame(score: Int, timeSec: Int, atp: Int) {
        context.statsStore.edit { p ->
            p[Keys.rnGames] = (p[Keys.rnGames] ?: 0) + 1
            p[Keys.totalGames] = (p[Keys.totalGames] ?: 0) + 1
            if (score > (p[Keys.rnBestScore] ?: 0)) p[Keys.rnBestScore] = score
            if (timeSec > (p[Keys.rnBestTime] ?: 0)) p[Keys.rnBestTime] = timeSec
            if (atp > (p[Keys.rnBestAtp] ?: 0)) p[Keys.rnBestAtp] = atp
        }
    }

    suspend fun reset() {
        context.statsStore.edit { it.clear() }
    }
}
