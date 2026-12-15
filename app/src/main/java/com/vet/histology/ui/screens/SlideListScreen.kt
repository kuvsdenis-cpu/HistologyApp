package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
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
import com.vet.histology.ui.components.UnifiedSlideItem
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlideListScreen(
    navController: NavController,
    sectionId: String,
    subsectionId: String
) {
    val coroutineScope = rememberCoroutineScope()
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository

    val sections by atlasRepository.sections.collectAsState()
    val isLoading by atlasRepository.isLoading.collectAsState()

    val section = sections.find { it.id == sectionId }
    val subsection = section?.subsections?.find { it.id == subsectionId }
    val slides = subsection?.slides ?: emptyList()

    var viewedSlides by remember { mutableStateOf<Set<String>>(emptySet()) }
    var favorites by remember { mutableStateOf<Set<String>>(emptySet()) }

    var selectionMode by remember { mutableStateOf(false) }
    var selectedSlides by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        viewedSlides = prefs.progress.getViewedSlidesFlow().first()
        favorites = prefs.progress.getFavoritesFlow().first()
    }

    LaunchedEffect(Unit) {
        prefs.progress.getViewedSlidesFlow().collect { slides ->
            viewedSlides = slides
        }
    }

    LaunchedEffect(Unit) {
        prefs.progress.getFavoritesFlow().collect { favs ->
            favorites = favs
        }
    }

    LaunchedEffect(slides) {
        if (slides.size == 1 && !selectionMode) {
            navController.navigate(Screen.SlideDetail.passId(slides.first().id)) {
                popUpTo(Screen.SlideList.route) { inclusive = true }
            }
        }
    }

    val sectionColor = getSectionColor(sectionId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = subsection?.title ?: stringResource(R.string.subsection_not_found),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (section != null) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                actions = {
                    if (slides.size >= 2) {
                        IconButton(
                            onClick = {
                                if (selectionMode) {
                                    selectionMode = false
                                    selectedSlides = emptySet()
                                } else {
                                    selectionMode = true
                                    selectedSlides = emptySet()
                                }
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.CompareArrows,
                                contentDescription = "Сравнение",
                                tint = if (selectionMode)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (selectionMode && selectedSlides.size == 2) {
                        TextButton(
                            onClick = {
                                val ids = selectedSlides.toList()
                                navController.navigate(
                                    Screen.SlideComparison.passIds(ids[0], ids[1])
                                )
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Text("Сравнить (2/2)")
                        }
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
                    ShimmerList(count = 8)
                }
                subsection == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.subsection_not_found),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                slides.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "В этом подразделе нет слайдов",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                slides.size == 1 && !selectionMode -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(slides, key = { it.id }) { slide ->
                            val isViewed = viewedSlides.contains(slide.id)
                            val isFavorite = favorites.contains(slide.id)
                            val isSelected = selectedSlides.contains(slide.id)

                            val description = atlasRepository.getSlideDescription(slide.id)

                            UnifiedSlideItem(
                                title = slide.title.replace("_", " "),
                                onClick = {
                                    if (selectionMode) {
                                        selectedSlides = if (isSelected) {
                                            selectedSlides - slide.id
                                        } else {
                                            if (selectedSlides.size < 2) {
                                                selectedSlides + slide.id
                                            } else {
                                                selectedSlides
                                            }
                                        }
                                    } else {
                                        navController.navigate(
                                            Screen.SlideDetail.passId(slide.id)
                                        )
                                    }
                                },
                                subtitle = if (!description.isNullOrEmpty()) {
                                    if (description.length > 100) description.take(100) + "..." else description
                                } else "Без описания",
                                isViewed = isViewed,
                                isFavorite = isFavorite,
                                iconEmoji = "🖼️",
                                iconColor = if (isSelected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    sectionColor,
                                trailingText = if (selectionMode && isSelected) "✓" else null,
                                showPreview = true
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