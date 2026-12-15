package com.vet.histology.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.screens.quiz.components.SingleChoiceOptions
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.Animations
import com.vet.histology.ui.utils.Dimensions
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.ui.viewmodel.ColloquiumQuizViewModel
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun ColloquiumQuizScreen(
    navController: NavController,
    sectionIds: String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val viewModel: ColloquiumQuizViewModel = viewModel(
        factory = ColloquiumQuizViewModel.Factory(
            atlasRepository = VetApplication.atlasRepository,
            prefs = VetApplication.prefs
        )
    )

    val petManager = VetApplication.petManager

    LaunchedEffect(sectionIds) {
        Log.d("ColloquiumNav", "Получено sectionIds: $sectionIds")
        viewModel.loadQuestionsForSection(sectionIds)
    }

    val questions by viewModel.questions.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val selectedOption by viewModel.selectedOption.collectAsState()
    val isAnswered by viewModel.isAnswered.collectAsState()
    val score by viewModel.score.collectAsState()
    val showResult by viewModel.showResult.collectAsState()
    val widthClass = LocalWindowWidthSizeClass.current

    var questionVisible by remember { mutableStateOf(true) }
    LaunchedEffect(currentIndex) {
        questionVisible = false
        delay(50.milliseconds)
        questionVisible = true
    }

    fun getColloquiumTitle(sectionIds: String, context: Context): String {
        val ids = sectionIds.split(",")
        val number = when {
            ids.contains("cytology") && ids.contains("embryology") -> 1
            ids.contains("epithelial_tissues") || ids.contains("connective_tissues") -> 2
            ids.contains("private_histology") -> 3
            else -> 0
        }
        val sectionNames = ids.joinToString(separator = ", ") { id ->
            when (id) {
                "cytology" -> context.getString(R.string.section_cytology)
                "embryology" -> context.getString(R.string.section_embryology)
                "epithelial_tissues" -> context.getString(R.string.section_epithelial_tissues)
                "connective_tissues" -> context.getString(R.string.section_connective_tissues)
                "muscle_tissues" -> context.getString(R.string.section_muscle_tissues)
                "nervous_tissue" -> context.getString(R.string.section_nervous_tissue)
                "private_histology" -> context.getString(R.string.section_private_histology)
                else -> id
            }
        }
        return "${context.getString(R.string.colloquium_title)} $number: $sectionNames"
    }

    val colloquiumTitle = remember(sectionIds) {
        getColloquiumTitle(sectionIds, context)
    }

    val certificateSectionName = remember(sectionIds) {
        when {
            sectionIds.contains("cytology") && sectionIds.contains("embryology") ->
                "${context.getString(R.string.colloquium_title)} 1"
            sectionIds.contains("epithelial_tissues") || sectionIds.contains("connective_tissues") ->
                "${context.getString(R.string.colloquium_title)} 2"
            sectionIds.contains("private_histology") ->
                "${context.getString(R.string.colloquium_title)} 3"
            else -> context.getString(R.string.colloquium_title)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(colloquiumTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        AdaptiveContent(
            widthClass = widthClass,
            modifier = Modifier.padding(padding)
        ) {
            if (showResult) {
                LaunchedEffect(Unit) {
                    petManager.onColloquiumCompleted()
                }

                val total = questions.size
                val correct = score
                val percent = if (total > 0) (correct * 100 / total) else 0
                val grade = when {
                    percent >= 90 -> stringResource(R.string.quiz_result_grade_excellent)
                    percent >= 75 -> stringResource(R.string.quiz_result_grade_good)
                    percent >= 60 -> stringResource(R.string.quiz_result_grade_satisfactory)
                    else -> stringResource(R.string.quiz_result_grade_bad)
                }

                var resultVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(100.milliseconds)
                    resultVisible = true
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (resultVisible) 1f else 0f)
                            .animateContentSize(animationSpec = Animations.defaultTween),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.quiz_result_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.quiz_result_score, correct, total),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.quiz_result_percent, percent, grade),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.restartQuiz() },
                            modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                        ) {
                            Text(stringResource(R.string.quiz_restart))
                        }

                        Button(
                            onClick = {
                                navController.navigate(Screen.ColloquiumList.route) {
                                    popUpTo(Screen.ColloquiumList.route) { inclusive = true }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                        ) {
                            Text("Назад к выбору коллоквиума")
                        }

                        Button(
                            onClick = {
                                navController.navigate(
                                    Screen.Certificate.passData(
                                        sectionName = certificateSectionName,
                                        score = score,
                                        total = questions.size
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().clickWithFeedback { },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text(stringResource(R.string.quiz_certificate_action))
                        }
                    }
                }
            } else if (questions.isNotEmpty()) {
                val question = questions[currentIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (questionVisible) 1f else 0f)
                ) {
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))

                    Text(
                        text = stringResource(R.string.quiz_question_progress, currentIndex + 1, questions.size),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))

                    if (question.type == "identification" && question.imageUrl != null) {
                        AsyncImage(
                            model = "file:///android_asset/images/${question.imageUrl}",
                            contentDescription = stringResource(R.string.widget_image_desc),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimensions.imageHeightSmall)
                                .padding(bottom = Dimensions.paddingExtraLarge),
                            onError = {
                                Log.e("ColloquiumImage", "Ошибка загрузки: ${question.imageUrl}")
                            }
                        )
                    }

                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(Dimensions.paddingXXL))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        SingleChoiceOptions(
                            options = question.options,
                            selectedOption = selectedOption,
                            isAnswered = isAnswered,
                            onOptionSelected = { index -> viewModel.selectOption(index) },
                            widthClass = widthClass,
                            questionVisible = questionVisible
                        )
                    }

                    if (isAnswered) {
                        val isLast = currentIndex == questions.size - 1
                        Button(
                            onClick = {
                                if (isLast) {
                                    coroutineScope.launch {
                                        petManager.onColloquiumCompleted()
                                    }
                                    viewModel.finishQuiz()
                                } else {
                                    viewModel.nextQuestion()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                        ) {
                            Text(if (isLast) stringResource(R.string.quiz_finish) else stringResource(R.string.quiz_next_question))
                        }
                        Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.colloquium_questions_not_found))
                }
            }
        }
    }
}