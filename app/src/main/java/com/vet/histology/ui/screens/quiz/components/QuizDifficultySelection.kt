package com.vet.histology.ui.screens.quiz.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vet.histology.R
import com.vet.histology.ui.utils.Dimensions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizDifficultySelection(
    difficulties: List<String>,
    onDifficultySelected: (String) -> Unit,
    onBack: () -> Unit,
    selectedSectionId: String?
) {
    Text(text = stringResource(R.string.quiz_select_difficulty), style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(difficulties) { index, diff ->
            // ===== ИСПРАВЛЕНИЕ: используем stringResource напрямую =====
            val label = when (diff) {
                "easy" -> stringResource(R.string.quiz_difficulty_easy)
                "medium" -> stringResource(R.string.quiz_difficulty_medium)
                "hard" -> stringResource(R.string.quiz_difficulty_hard)
                else -> diff
            }
            val scale = remember { Animatable(1f) }
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(index * 50L)
                visible = true
            }
            val coroutineScope = rememberCoroutineScope()
            Button(
                onClick = {
                    coroutineScope.launch {
                        scale.animateTo(0.95f, spring())
                        delay(100)
                        scale.animateTo(1f, spring())
                    }
                    onDifficultySelected(diff)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(scale.value)
                    .alpha(if (visible) 1f else 0f)
            ) {
                Text(label)
            }
        }
    }
    Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))
    val backText = if (selectedSectionId == "private_histology") {
        stringResource(R.string.quiz_back_subsection)
    } else {
        stringResource(R.string.quiz_back_section)
    }
    Button(
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(backText)
    }
}