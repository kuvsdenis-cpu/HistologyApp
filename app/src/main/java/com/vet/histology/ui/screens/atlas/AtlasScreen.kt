// AtlasScreen.kt
package com.vet.histology.ui.screens.atlas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.screens.atlas.components.AtlasContent
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtlasScreen(navController: NavController) {
    val atlasRepository = VetApplication.atlasRepository
    val prefs = VetApplication.prefs
    val coroutineScope = rememberCoroutineScope()

    val sections by atlasRepository.sections.collectAsState()
    val isLoading by atlasRepository.isLoading.collectAsState()
    val loadError by atlasRepository.loadError.collectAsState()

    var expandedSections by remember { mutableStateOf(setOf<String>()) }
    val viewedSlides by prefs.progress.getViewedSlidesFlow().collectAsState(initial = emptySet())
    var allNotes by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(Unit) { allNotes = prefs.progress.getAllNotes() }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                        Text(
                            text = "Атлас",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (viewedSlides.isNotEmpty() && sections.isNotEmpty()) {
                            val totalSlides = sections.sumOf { section ->
                                section.subsections.sumOf { it.slides.size }
                            }
                            val progress = if (totalSlides > 0) (viewedSlides.size.toFloat() / totalSlides * 100).toInt() else 0
                            Text(
                                text = "$progress%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                navController.navigate(Screen.Search.route)
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Поиск"
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AtlasContent(
                isLoading = isLoading,
                loadError = loadError,
                searchQuery = "",
                searchResults = emptyList(),
                sections = sections,
                expandedSections = expandedSections,
                onToggleSection = { sectionId ->
                    expandedSections = if (expandedSections.contains(sectionId)) {
                        expandedSections - sectionId
                    } else {
                        expandedSections + sectionId
                    }
                },
                viewedSlides = viewedSlides,
                allNotes = allNotes,
                onSlideClick = { slideId ->
                    navController.navigate(Screen.SlideDetail.passId(slideId))
                },
                onRetry = {
                    coroutineScope.launch { atlasRepository.loadDataAsync(force = true) }
                }
            )
        }
    }
}