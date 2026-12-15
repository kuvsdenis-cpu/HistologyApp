package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.components.ShimmerList
import com.vet.histology.ui.components.UnifiedSectionItem
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.Dimensions
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionListScreen(
    navController: NavController,
    showBackButton: Boolean = true,
    showSearchButton: Boolean = true
) {
    val coroutineScope = rememberCoroutineScope()
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository

    val sections by atlasRepository.sections.collectAsState()
    val isLoading by atlasRepository.isLoading.collectAsState()
    val loadError by atlasRepository.loadError.collectAsState()

    var viewedSlides by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        viewedSlides = prefs.progress.getViewedSlidesFlow().first()
    }

    LaunchedEffect(Unit) {
        prefs.progress.getViewedSlidesFlow().collect { slides ->
            viewedSlides = slides
        }
    }

    fun getSectionEmoji(sectionId: String): String {
        return when (sectionId) {
            "cytology" -> "🧬"
            "embryology" -> "🔬"
            "epithelial_tissues" -> "🧫"
            "connective_tissues" -> "🦴"
            "muscle_tissues" -> "💪"
            "nervous_tissue" -> "🧠"
            "private_histology" -> "🐾"
            "additional_materials" -> "📚"
            else -> "📖"
        }
    }

    fun getSectionColor(sectionId: String): Color {
        return when (sectionId) {
            "cytology" -> Color(0xFFE91E63)
            "embryology" -> Color(0xFF9C27B0)
            "epithelial_tissues" -> Color(0xFF2196F3)
            "connective_tissues" -> Color(0xFF00BCD4)
            "muscle_tissues" -> Color(0xFF4CAF50)
            "nervous_tissue" -> Color(0xFFFF9800)
            "private_histology" -> Color(0xFFF44336)
            "additional_materials" -> Color(0xFF795548)
            else -> Color(0xFF607D8B)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.atlas_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = { navController.navigateUp() },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = {
                    if (showSearchButton) {
                        IconButton(
                            onClick = {
                                navController.navigate(Screen.Search.route)
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Поиск")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    ShimmerList(count = 6)
                }
                loadError != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.atlas_error_loading),
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = loadError ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    atlasRepository.loadDataAsync(force = true)
                                }
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Text(stringResource(R.string.main_retry))
                        }
                    }
                }
                sections.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.atlas_no_data),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sections, key = { it.id }) { section ->
                            val allSlideIds = section.subsections.flatMap { subsection ->
                                subsection.slides.map { it.id }
                            }
                            val viewedCount = allSlideIds.count { viewedSlides.contains(it) }
                            val totalCount = allSlideIds.size
                            val progress = if (totalCount > 0) viewedCount.toFloat() / totalCount else 0f

                            UnifiedSectionItem(
                                title = section.title,
                                progress = progress,
                                viewedCount = viewedCount,
                                totalCount = totalCount,
                                iconEmoji = getSectionEmoji(section.id),
                                iconColor = getSectionColor(section.id),
                                isCompleted = progress >= 1f,
                                onClick = {
                                    navController.navigate(Screen.SubsectionList.createRoute(section.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}