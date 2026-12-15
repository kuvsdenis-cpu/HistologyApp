package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {
    val prefs = VetApplication.prefs
    val colloquiumHistory by prefs.quiz.getColloquiumHistoryFlow().collectAsState(initial = emptyList())
    val testHistory by prefs.quiz.getTestHistoryFlow().collectAsState(initial = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(R.string.history_tab_colloquiums), stringResource(R.string.history_tab_tests))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> HistoryList(
                    items = colloquiumHistory,
                    emptyMessage = stringResource(R.string.history_empty_colloquiums),
                    getScore = { it.score },
                    getTotal = { it.total },
                    getDate = { it.date },
                    getPercent = { it.getPercent() }
                )
                1 -> HistoryList(
                    items = testHistory,
                    emptyMessage = stringResource(R.string.history_empty_tests),
                    getScore = { it.score },
                    getTotal = { it.total },
                    getDate = { it.date },
                    getPercent = { it.getPercent() }
                )
            }
        }
    }
}

@Composable
private fun <T> HistoryList(
    items: List<T>,
    emptyMessage: String,
    getScore: (T) -> Int,
    getTotal: (T) -> Int,
    getDate: (T) -> String,
    getPercent: (T) -> Int
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Outlined.History,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Результаты будут отображаться здесь",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items.reversed()) { result ->
                val score = getScore(result)
                val total = getTotal(result)
                val date = getDate(result)
                val percent = getPercent(result)

                val cardColor = when (percent) {
                    in 90..100 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    in 75..89 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    in 60..74 -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                }

                val progressColor = when (percent) {
                    in 90..100 -> MaterialTheme.colorScheme.primary
                    in 75..89 -> MaterialTheme.colorScheme.secondary
                    in 60..74 -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.error
                }

                val grade = when {
                    percent >= 90 -> stringResource(R.string.history_grade_excellent)
                    percent >= 75 -> stringResource(R.string.history_grade_good)
                    percent >= 60 -> stringResource(R.string.history_grade_satisfactory)
                    else -> stringResource(R.string.history_grade_bad)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickWithFeedback { },
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = cardColor
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📅 $date",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$score / $total",
                                style = MaterialTheme.typography.titleMedium,
                                color = progressColor,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = progressColor,
                            trackColor = progressColor.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${percent}% — $grade",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}