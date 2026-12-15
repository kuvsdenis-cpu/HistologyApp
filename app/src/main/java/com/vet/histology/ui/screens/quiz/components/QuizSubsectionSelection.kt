package com.vet.histology.ui.screens.quiz.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.vet.histology.data.model.Subsection
import com.vet.histology.ui.utils.Dimensions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizSubsectionSelection(
    subsections: List<Subsection>,
    onSubsectionSelected: (String) -> Unit,
    onBack: () -> Unit,
    widthClass: androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
) {
    var selectedSubsectionId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок с кнопкой назад
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.quiz_select_subsection),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.quiz_back_section)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.quiz_back_section))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Список подразделов с анимацией
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(subsections, key = { it.id }) { subsection ->
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(50L)
                    visible = true
                }

                val scale = remember { Animatable(1f) }
                val coroutineScope = rememberCoroutineScope()
                val isSelected = selectedSubsectionId == subsection.id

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
                            selectedSubsectionId = subsection.id
                            onSubsectionSelected(subsection.id)
                        },
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 4.dp else 2.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = subsection.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${subsection.slides.size} слайдов",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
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
}