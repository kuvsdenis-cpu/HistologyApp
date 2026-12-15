package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.vet.histology.ui.components.UnifiedSubsectionItem
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.Dimensions
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubsectionListScreen(
    navController: NavController,
    sectionId: String
) {
    val coroutineScope = rememberCoroutineScope()
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository

    val sections by atlasRepository.sections.collectAsState()
    val isLoading by atlasRepository.isLoading.collectAsState()

    val section = sections.find { it.id == sectionId }
    val subsections = section?.subsections ?: emptyList()

    var viewedSlides by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        viewedSlides = prefs.progress.getViewedSlidesFlow().first()
    }

    LaunchedEffect(Unit) {
        prefs.progress.getViewedSlidesFlow().collect { slides ->
            viewedSlides = slides
        }
    }

    val sectionColor = getSectionColor(sectionId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = section?.title ?: stringResource(R.string.section_not_found),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.navigateUp() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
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
                    ShimmerList(count = 4)
                }
                section == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.section_not_found),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                subsections.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "В этом разделе нет подразделов",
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
                        items(subsections, key = { it.id }) { subsection ->
                            val slideIds = subsection.slides.map { it.id }
                            val viewedCount = slideIds.count { viewedSlides.contains(it) }
                            val totalCount = slideIds.size
                            val progress = if (totalCount > 0) viewedCount.toFloat() / totalCount else 0f

                            UnifiedSubsectionItem(
                                title = subsection.title,
                                progress = progress,
                                viewedCount = viewedCount,
                                totalCount = totalCount,
                                iconEmoji = "📂",
                                iconColor = sectionColor,
                                onClick = {
                                    navController.navigate(
                                        Screen.SlideList.createRoute(sectionId, subsection.id)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getSectionColor(sectionId: String): Color {
    return when (sectionId) {
        "cytology" -> Color(0xFFE91E63)
        "embryology" -> Color(0xFF9C27B0)
        "epithelial_tissues" -> Color(0xFF2196F3)
        "connective_tissues" -> Color(0xFF00BCD4)
        "muscle_tissues" -> Color(0xFF4CAF50)
        "nervous_tissue" -> Color(0xFFFF9800)
        "private_histology" -> Color(0xFFF44336)
        else -> Color(0xFF607D8B)
    }
}