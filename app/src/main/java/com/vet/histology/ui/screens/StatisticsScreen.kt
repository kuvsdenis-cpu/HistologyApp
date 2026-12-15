package com.vet.histology.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.components.ShimmerStatistics
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController) {
    val context = navController.context
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository
    val sections by atlasRepository.sections.collectAsState()
    val isLoading by atlasRepository.isLoading.collectAsState()
    val widthClass = LocalWindowWidthSizeClass.current

    val viewedSlides by prefs.progress.getViewedSlidesFlow().collectAsState(initial = emptySet())

    val totalSlides = sections.sumOf { section ->
        section.subsections.sumOf { it.slides.size }
    }
    val viewedCount = viewedSlides.size

    val progressList = sections.map { section ->
        val slidesInSection = section.subsections.flatMap { it.slides }
        val viewedInSection = slidesInSection.count { viewedSlides.contains(it.id) }
        Triple(section.title, viewedInSection, slidesInSection.size)
    }

    val colors = listOf(
        Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFF9800),
        Color(0xFF9C27B0), Color(0xFFF44336), Color(0xFF00BCD4),
        Color(0xFFFFEB3B), Color(0xFF795548), Color(0xFF607D8B)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.statistics_title)) },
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
        AdaptiveContent(
            widthClass = widthClass,
            modifier = Modifier.padding(padding)
        ) {
            if (isLoading || sections.isEmpty()) {
                ShimmerStatistics(count = 6)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickWithFeedback { },
                            elevation = CardDefaults.cardElevation(4.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(stringResource(R.string.statistics_overall), style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = stringResource(R.string.main_progress_label, viewedCount, totalSlides),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                LinearProgressIndicator(
                                    progress = { if (totalSlides > 0) viewedCount.toFloat() / totalSlides else 0f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = stringResource(R.string.statistics_progress),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    items(progressList) { (title, viewed, total) ->
                        val percent = if (total > 0) (viewed * 100 / total) else 0
                        val colorIndex = progressList.indexOf(Triple(title, viewed, total)) % colors.size
                        val color = colors[colorIndex]

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickWithFeedback { },
                            elevation = CardDefaults.cardElevation(2.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(color.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$percent%",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = color,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "$viewed из $total слайдов",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LinearProgressIndicator(
                                        progress = { if (total > 0) viewed.toFloat() / total else 0f },
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        color = color,
                                        trackColor = color.copy(alpha = 0.2f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}