package com.vet.histology.ui.screens.atlas.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vet.histology.R
import com.vet.histology.data.model.Section
import com.vet.histology.data.model.Subsection

@Composable
fun AtlasSectionItem(
    section: Section,
    isExpanded: Boolean,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    onSlideClick: (String) -> Unit,
    viewedSlides: Set<String>
) {
    val allSlidesInSection = section.subsections.flatMap { it.slides }
    val totalSlides = allSlidesInSection.size
    val viewedCount = allSlidesInSection.count { viewedSlides.contains(it.id) }
    val progress = if (totalSlides > 0) viewedCount.toFloat() / totalSlides else 0f
    val percent = (progress * 100).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(28.dp),
                        color = when {
                            isCompleted -> Color.Green
                            percent >= 50 -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.tertiary
                        },
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = stringResource(R.string.atlas_section_completed),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }
            }
            if (isExpanded) {
                for (subsection in section.subsections) {
                    AtlasSubsectionItem(
                        subsection = subsection,
                        onSlideClick = onSlideClick,
                        viewedSlides = viewedSlides
                    )
                }
            }
        }
    }
}

@Composable
fun AtlasSubsectionItem(
    subsection: Subsection,
    onSlideClick: (String) -> Unit,
    viewedSlides: Set<String>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            Text(
                text = subsection.title,
                modifier = Modifier.padding(all = 12.dp),
                style = MaterialTheme.typography.bodyLarge
            )
            val slides = subsection.slides
            val viewedCount = slides.count { viewedSlides.contains(it.id) }
            val total = slides.size
            if (total > 0) {
                LinearProgressIndicator(
                    progress = { viewedCount.toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    color = if (viewedCount == total) Color.Green else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
                Text(
                    text = "Просмотрено: $viewedCount из $total",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            for (slide in slides) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSlideClick(slide.id) }
                        .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${slide.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (viewedSlides.contains(slide.id)) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Просмотрено",
                            tint = Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}