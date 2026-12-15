package com.vet.histology.ui.screens.quiz.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vet.histology.R
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.ui.utils.Dimensions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizQuestionContent(
    question: TestQuestion,
    currentIndex: Int,
    totalQuestions: Int,
    selectedOption: Int?,
    selectedMultiIndices: List<Int>,
    selectedOrderIndices: List<Int>,
    isAnswered: Boolean,
    onOptionSelected: (Int) -> Unit,
    onMultiToggled: (Int) -> Unit,
    onMultiConfirm: () -> Unit,
    onOrderChanged: (List<Int>) -> Unit,
    onOrderConfirm: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    isLastQuestion: Boolean,
    widthClass: WindowWidthSizeClass
) {
    var questionVisible by remember { mutableStateOf(false) }
    LaunchedEffect(currentIndex) {
        questionVisible = false
        delay(50)
        questionVisible = true
    }

    // Основной контейнер без verticalScroll
    Column(modifier = Modifier.fillMaxSize()) {
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / totalQuestions },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))

        Text(
            text = stringResource(R.string.quiz_question_progress, currentIndex + 1, totalQuestions),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.alpha(if (questionVisible) 1f else 0f)
        )
        Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))

        if (question.type == "identification" && question.imageUrl != null) {
            AsyncImage(
                model = "file:///android_asset/images/${question.imageUrl}",
                contentDescription = stringResource(R.string.widget_image_desc),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimensions.imageHeightSmall)
                    .padding(bottom = Dimensions.paddingExtraLarge)
                    .alpha(if (questionVisible) 1f else 0f)
            )
        }

        Text(
            text = question.question,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.alpha(if (questionVisible) 1f else 0f)
        )
        Spacer(modifier = Modifier.height(Dimensions.paddingXXL))

        // Контейнер для вариантов ответов с весом 1, чтобы занять оставшееся пространство
        // и дать Lazy-компонентам ограниченную высоту
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (question.type) {
                "identification", "single" -> {
                    SingleChoiceOptions(
                        options = question.options,
                        selectedOption = selectedOption,
                        isAnswered = isAnswered,
                        onOptionSelected = onOptionSelected,
                        widthClass = widthClass,
                        questionVisible = questionVisible
                    )
                }
                "multi" -> {
                    MultiChoiceOptions(
                        options = question.options,
                        selectedIndices = selectedMultiIndices,
                        isAnswered = isAnswered,
                        onOptionToggled = onMultiToggled,
                        onConfirm = onMultiConfirm
                    )
                }
                "order" -> {
                    OrderOptions(
                        options = question.options,
                        orderIndices = selectedOrderIndices,
                        isAnswered = isAnswered,
                        onOrderChanged = onOrderChanged,
                        onConfirm = onOrderConfirm
                    )
                }
            }
        }

        // Кнопки "Следующий вопрос" / "Завершить"
        if (isAnswered && !isLastQuestion) {
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.quiz_next_question))
            }
            Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
        } else if (isAnswered && isLastQuestion) {
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.quiz_finish))
            }
            Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
        }
    }
}

// ===== Остальные компоненты (SingleChoiceOptions, MultiChoiceOptions, OrderOptions) остаются без изменений =====
// Они уже работают с ограниченной высотой через родительский Box.

@Composable
fun SingleChoiceOptions(
    options: List<String>,
    selectedOption: Int?,
    isAnswered: Boolean,
    onOptionSelected: (Int) -> Unit,
    widthClass: WindowWidthSizeClass,
    questionVisible: Boolean
) {
    val coroutineScope = rememberCoroutineScope()
    LazyVerticalGrid(
        columns = when (widthClass) {
            WindowWidthSizeClass.Expanded -> GridCells.Fixed(2)
            else -> GridCells.Fixed(1)
        },
        verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium)
    ) {
        itemsIndexed(options) { idx, option ->
            val isSelected = selectedOption == idx
            val scale = remember { Animatable(1f) }
            var optionVisible by remember { mutableStateOf(false) }
            LaunchedEffect(questionVisible) {
                if (questionVisible) {
                    delay(idx * 50L)
                    optionVisible = true
                } else {
                    optionVisible = false
                }
            }
            OutlinedButton(
                onClick = {
                    if (!isAnswered) {
                        coroutineScope.launch {
                            scale.animateTo(0.95f, spring())
                            delay(100)
                            scale.animateTo(1f, spring())
                        }
                        onOptionSelected(idx)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(scale.value)
                    .alpha(if (optionVisible) 1f else 0f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Text(option)
            }
        }
    }
}

@Composable
private fun MultiChoiceOptions(
    options: List<String>,
    selectedIndices: List<Int>,
    isAnswered: Boolean,
    onOptionToggled: (Int) -> Unit,
    onConfirm: () -> Unit
) {
    Column {
        options.forEachIndexed { idx, option ->
            val checked = selectedIndices.contains(idx)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (!isAnswered) {
                            onOptionToggled(idx)
                        }
                    }
                    .padding(vertical = Dimensions.paddingMedium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = {
                        if (!isAnswered) {
                            onOptionToggled(idx)
                        }
                    },
                    enabled = !isAnswered
                )
                Text(option, modifier = Modifier.padding(start = Dimensions.paddingMedium))
            }
        }
        if (!isAnswered && selectedIndices.isNotEmpty()) {
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingExtraLarge)
            ) {
                Text(stringResource(R.string.quiz_confirm_multi))
            }
        }
    }
}

@Composable
private fun OrderOptions(
    options: List<String>,
    orderIndices: List<Int>,
    isAnswered: Boolean,
    onOrderChanged: (List<Int>) -> Unit,
    onConfirm: () -> Unit
) {
    Column {
        val orderList = if (orderIndices.isNotEmpty()) orderIndices else options.indices.toList()
        orderList.forEachIndexed { index, itemIndex ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}. ${options[itemIndex]}",
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (!isAnswered && index > 0) {
                            val newList = orderList.toMutableList()
                            newList[index] = newList[index - 1].also { newList[index - 1] = newList[index] }
                            onOrderChanged(newList)
                        }
                    },
                    enabled = !isAnswered
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.back))
                }
                IconButton(
                    onClick = {
                        if (!isAnswered && index < orderList.size - 1) {
                            val newList = orderList.toMutableList()
                            newList[index] = newList[index + 1].also { newList[index + 1] = newList[index] }
                            onOrderChanged(newList)
                        }
                    },
                    enabled = !isAnswered
                ) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.back))
                }
            }
        }
        if (!isAnswered && orderIndices.isNotEmpty()) {
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().padding(top = Dimensions.paddingExtraLarge)
            ) {
                Text(stringResource(R.string.quiz_confirm_order))
            }
        }
    }
}