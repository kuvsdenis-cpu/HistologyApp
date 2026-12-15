package com.vet.histology.ui.screens.atlas.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vet.histology.R
import com.vet.histology.data.model.Section
import com.vet.histology.ui.screens.atlas.SearchResult

@Composable
fun AtlasContent(
    isLoading: Boolean,
    loadError: String?,
    searchQuery: String,
    searchResults: List<SearchResult>,
    sections: List<Section>,
    expandedSections: Set<String>,
    onToggleSection: (String) -> Unit,
    viewedSlides: Set<String>,
    allNotes: Map<String, String>,
    onSlideClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(stringResource(R.string.atlas_loading_data))
                }
            }
        }
        loadError != null -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.atlas_error_loading), color = MaterialTheme.colorScheme.error)
                    Text(loadError, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.main_retry))
                    }
                }
            }
        }
        searchQuery.isNotBlank() -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.atlas_no_results), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                } else {
                    items(searchResults) { result ->
                        AtlasSearchResultItem(
                            result = result,
                            allNotes = allNotes,
                            onClick = { onSlideClick(result.slide.id) }
                        )
                    }
                }
            }
        }
        sections.isEmpty() -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.atlas_no_data), style = MaterialTheme.typography.bodyLarge)
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { section ->
                    val allSlidesInSection = section.subsections.flatMap { it.slides }
                    val allViewed = allSlidesInSection.all { viewedSlides.contains(it.id) }

                    AtlasSectionItem(
                        section = section,
                        isExpanded = expandedSections.contains(section.id),
                        isCompleted = allViewed,
                        onToggle = { onToggleSection(section.id) },
                        onSlideClick = onSlideClick,
                        viewedSlides = viewedSlides
                    )
                }
            }
        }
    }
}