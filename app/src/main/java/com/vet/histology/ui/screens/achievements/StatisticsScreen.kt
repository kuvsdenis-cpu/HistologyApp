package com.vet.histology.ui.screens.achievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.data.model.GameStats
import com.vet.histology.data.model.GameType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController) {
    val stats by VetApplication.gameStatsManager.stats.collectAsState(
        initial = GameStats()
    )

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("📊 Статистика игр", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Общая активность",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    StatRow("🎮 Всего партий сыграно", "${stats.totalGamesPlayed}")
                    StatRow("⭐ Любимая игра", favoriteGame(stats))
                }
            }

            GameType.values().forEach { game ->
                GameStatsCard(game, stats)
            }
        }
    }
}

@Composable
private fun GameStatsCard(game: GameType, stats: GameStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${game.emoji} ${game.title}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            when (game) {
                GameType.MICRO_QUIZ -> {
                    StatRow("Раундов сыграно", "${stats.microQuizRounds}")
                    StatRow("Правильных ответов", "${stats.microQuizCorrect}")
                    StatRow("Точность", "${(stats.microQuizAccuracy * 100).toInt()}%")
                    StatRow("Лучшая серия", "${stats.microQuizBestStreak}")
                }
                GameType.PAIRS -> {
                    StatRow("Партий сыграно", "${stats.pairsGames}")
                    StatRow("Лучшее время", formatTime(stats.pairsBestTimeSec))
                    StatRow("Партий без ошибок", "${stats.pairsFlawlessGames}")
                    StatRow("Среднее число ходов", "%.1f".format(stats.pairsAvgMoves))
                }
                GameType.SEQUENCE -> {
                    StatRow("Запусков", "${stats.sequenceRuns}")
                    StatRow("Собрано последовательностей", "${stats.sequenceCompleted}")
                    StatRow("Лучшее время (одна)", formatTime(stats.sequenceBestTimeSec))
                }
                GameType.COLORING -> {
                    StatRow("Уровней пройдено", "${stats.coloringLevels}")
                    StatRow("Уровней без ошибок", "${stats.coloringPerfectLevels}")
                    StatRow("Структур окрашено", "${stats.coloringCorrectItems}")
                }
                GameType.RUNNER -> {
                    StatRow("Игр сыграно", "${stats.runnerGames}")
                    StatRow("Лучший счёт", "${stats.runnerBestScore}")
                    StatRow("Лучшее время", formatTime(stats.runnerBestTimeSec))
                    StatRow("Рекорд АТФ за игру", "${stats.runnerBestAtp}")
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatTime(sec: Int): String {
    if (sec == Int.MAX_VALUE || sec <= 0) return "—"
    return if (sec >= 60) "${sec / 60}м ${sec % 60}с" else "${sec}с"
}

private fun favoriteGame(stats: GameStats): String {
    val counts = mapOf(
        "🎯 Микро-тест" to stats.microQuizRounds,
        "🃏 Пары" to stats.pairsGames,
        "🧩 Пазл" to stats.sequenceRuns,
        "🎨 Раскраска" to stats.coloringLevels,
        "🏃 Раннер" to stats.runnerGames
    )
    val max = counts.maxByOrNull { it.value }
    return if (max == null || max.value == 0) "—" else "${max.key} (${max.value})"
}
