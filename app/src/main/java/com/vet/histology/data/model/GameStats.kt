package com.vet.histology.data.model

data class GameStats(
    val microQuizRounds: Int = 0,
    val microQuizCorrect: Int = 0,
    val microQuizTotal: Int = 0,
    val microQuizBestStreak: Int = 0,

    val pairsGames: Int = 0,
    val pairsBestTimeSec: Int = Int.MAX_VALUE,
    val pairsFlawlessGames: Int = 0,
    val pairsTotalMoves: Int = 0,

    val sequenceRuns: Int = 0,
    val sequenceCompleted: Int = 0,
    val sequenceBestTimeSec: Int = Int.MAX_VALUE,

    val coloringLevels: Int = 0,
    val coloringPerfectLevels: Int = 0,
    val coloringCorrectItems: Int = 0,

    val runnerGames: Int = 0,
    val runnerBestScore: Int = 0,
    val runnerBestTimeSec: Int = 0,
    val runnerBestAtp: Int = 0,

    val totalGamesPlayed: Int = 0
) {
    val microQuizAccuracy: Float
        get() = if (microQuizTotal == 0) 0f else microQuizCorrect.toFloat() / microQuizTotal

    val pairsAvgMoves: Float
        get() = if (pairsGames == 0) 0f else pairsTotalMoves.toFloat() / pairsGames

    fun timeFormatted(sec: Int): String =
        if (sec >= 3600) "${sec / 3600}ч ${(sec % 3600) / 60}м"
        else if (sec >= 60) "${sec / 60}м ${sec % 60}с"
        else "${sec}с"
}
