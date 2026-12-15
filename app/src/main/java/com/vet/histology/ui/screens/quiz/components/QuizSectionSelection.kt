package com.vet.histology.ui.screens.quiz.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vet.histology.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizSectionSelection(
    sections: List<String>,
    onSectionSelected: (String) -> Unit,
    widthClass: androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.quiz_select_section),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(sections, key = { it }) { sectionId ->
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(50L)
                    visible = true
                }

                val scale = remember { Animatable(1f) }
                val coroutineScope = rememberCoroutineScope()

                val sectionTitle = when (sectionId) {
                    "cytology" -> stringResource(R.string.section_cytology)
                    "embryology" -> stringResource(R.string.section_embryology)
                    "epithelial_tissues" -> stringResource(R.string.section_epithelial_tissues)
                    "connective_tissues" -> stringResource(R.string.section_connective_tissues)
                    "muscle_tissues" -> stringResource(R.string.section_muscle_tissues)
                    "nervous_tissue" -> stringResource(R.string.section_nervous_tissue)
                    "private_histology" -> stringResource(R.string.section_private_histology)
                    else -> sectionId
                }

                val sectionEmoji = when (sectionId) {
                    "cytology" -> "🧬"
                    "embryology" -> "🔬"
                    "epithelial_tissues" -> "🧫"
                    "connective_tissues" -> "🦴"
                    "muscle_tissues" -> "💪"
                    "nervous_tissue" -> "🧠"
                    "private_histology" -> "🐾"
                    else -> "📖"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (visible) 1f else 0f)
                        .scale(scale.value)
                        .clickable {
                            coroutineScope.launch {
                                scale.animateTo(0.95f, spring())
                                delay(100)
                                scale.animateTo(1f, spring())
                            }
                            onSectionSelected(sectionId)
                        },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = sectionEmoji,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}