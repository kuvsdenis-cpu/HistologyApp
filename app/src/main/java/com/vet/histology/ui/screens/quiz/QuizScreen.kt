package com.vet.histology.ui.screens.quiz

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.data.model.Subsection
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.common.LoadState
import com.vet.histology.ui.components.ErrorScreen
import com.vet.histology.ui.components.LoadingScreen
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.screens.quiz.components.*
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.ui.viewmodel.QuizDataViewModel
import com.vet.histology.ui.viewmodel.QuizSelectionViewModel
import com.vet.histology.ui.viewmodel.QuizSessionViewModel
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = VetApplication.prefs
    val quizRepository = VetApplication.quizRepository
    val atlasRepository = VetApplication.atlasRepository

    val petManager = VetApplication.petManager

    val dataViewModel: QuizDataViewModel = viewModel(
        factory = QuizDataViewModel.Factory(quizRepository, prefs)
    )
    val selectionViewModel: QuizSelectionViewModel = viewModel(
        factory = QuizSelectionViewModel.Factory(
            atlasRepository = atlasRepository
        )
    )
    val sessionViewModel: QuizSessionViewModel = viewModel(
        factory = QuizSessionViewModel.Factory(prefs)
    )

    val loadState by dataViewModel.loadState.collectAsState()
    val allQuestions by dataViewModel.allQuestions.collectAsState()
    val availableSections by selectionViewModel.availableSections.collectAsState()
    val availableDifficulties by selectionViewModel.availableDifficulties.collectAsState()
    val availableSubsections by selectionViewModel.availableSubsections.collectAsState()
    val selectedSectionId by selectionViewModel.selectedSectionId.collectAsState()
    val selectedDifficulty by selectionViewModel.selectedDifficulty.collectAsState()
    val selectedSubsectionId by selectionViewModel.selectedSubsectionId.collectAsState()

    val questions by sessionViewModel.questions.collectAsState()
    val currentIndex by sessionViewModel.currentIndex.collectAsState()
    val selectedOption by sessionViewModel.selectedOption.collectAsState()
    val selectedMultiIndices by sessionViewModel.selectedMultiIndices.collectAsState()
    val selectedOrderIndices by sessionViewModel.selectedOrderIndices.collectAsState()
    val isAnswered by sessionViewModel.isAnswered.collectAsState()
    val score by sessionViewModel.score.collectAsState()
    val showResult by sessionViewModel.showResult.collectAsState()

    val widthClass = LocalWindowWidthSizeClass.current

    LaunchedEffect(Unit) {
        if (allQuestions.isEmpty()) {
            dataViewModel.loadData()
        }
    }

    LaunchedEffect(allQuestions, selectedSectionId, selectedDifficulty, selectedSubsectionId) {
        val filtered = filterQuestions(allQuestions, selectedSectionId, selectedDifficulty, selectedSubsectionId)
        if (filtered.isNotEmpty()) {
            sessionViewModel.startQuiz(filtered)
        }
    }

    LaunchedEffect(showResult) {
        if (showResult && questions.isNotEmpty()) {
            petManager.onQuizCompleted(score)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quiz_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            selectionViewModel.resetSelection()
                            sessionViewModel.resetQuiz()
                            navController.popBackStack()
                        },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        AdaptiveContent(widthClass = widthClass, modifier = Modifier.padding(padding)) {
            when (val state = loadState) {
                is LoadState.Loading -> LoadingScreen()
                is LoadState.Error -> ErrorScreen(
                    message = state.message,
                    onRetry = { dataViewModel.retryLoading() }
                )
                is LoadState.Success -> {
                    if (selectedSectionId == null && !showResult) {
                        QuizSectionSelection(
                            sections = availableSections,
                            onSectionSelected = { sectionId ->
                                selectionViewModel.selectSection(sectionId)
                                selectionViewModel.selectSubsection(null)
                                selectionViewModel.selectDifficulty(null)
                            },
                            widthClass = widthClass
                        )
                    }
                    else if (selectedSectionId == "private_histology" && selectedSubsectionId == null && !showResult) {
                        QuizSubsectionSelection(
                            subsections = availableSubsections,
                            onSubsectionSelected = { id ->
                                selectionViewModel.selectSubsection(id)
                                selectionViewModel.selectDifficulty(null)
                            },
                            onBack = {
                                selectionViewModel.selectSection(null)
                                selectionViewModel.selectSubsection(null)
                                selectionViewModel.selectDifficulty(null)
                            },
                            widthClass = widthClass
                        )
                    }
                    else if (selectionViewModel.isSectionReady() && selectedDifficulty == null && !showResult && availableDifficulties.isNotEmpty()) {
                        QuizDifficultySelection(
                            difficulties = availableDifficulties,
                            onDifficultySelected = { diff ->
                                selectionViewModel.selectDifficulty(diff)
                            },
                            onBack = {
                                if (selectedSectionId == "private_histology") {
                                    selectionViewModel.selectSubsection(null)
                                    selectionViewModel.selectDifficulty(null)
                                } else {
                                    selectionViewModel.selectSection(null)
                                    selectionViewModel.selectSubsection(null)
                                    selectionViewModel.selectDifficulty(null)
                                }
                            },
                            selectedSectionId = selectedSectionId
                        )
                    }
                    else if (selectionViewModel.isSectionReady() && selectedDifficulty != null && !showResult) {
                        if (questions.isEmpty()) {
                            QuizEmptyState(
                                onRestart = {
                                    selectionViewModel.resetSelection()
                                    selectionViewModel.selectDifficulty(null)
                                }
                            )
                        } else {
                            QuizQuestionContent(
                                question = questions[currentIndex],
                                currentIndex = currentIndex,
                                totalQuestions = questions.size,
                                selectedOption = selectedOption,
                                selectedMultiIndices = selectedMultiIndices,
                                selectedOrderIndices = selectedOrderIndices,
                                isAnswered = isAnswered,
                                onOptionSelected = { idx -> sessionViewModel.selectOption(idx) },
                                onMultiToggled = { idx -> sessionViewModel.selectOption(idx) },
                                onMultiConfirm = { sessionViewModel.confirmMultiAnswer() },
                                onOrderChanged = { newOrder -> sessionViewModel.updateOrderIndices(newOrder) },
                                onOrderConfirm = { sessionViewModel.confirmOrderAnswer() },
                                onNext = { sessionViewModel.nextQuestion() },
                                onFinish = { sessionViewModel.finishQuiz() },
                                isLastQuestion = sessionViewModel.isLastQuestion(),
                                widthClass = widthClass
                            )
                        }
                    }
                    else if (showResult) {
                        QuizResultContent(
                            questions = questions,
                            score = score,
                            onRestart = {
                                selectionViewModel.resetSelection()
                                selectionViewModel.selectDifficulty(null)
                                sessionViewModel.restartQuiz()
                            },
                            navController = navController,
                            onCertificate = {
                                val sectionName = getSectionName(
                                    selectedSectionId,
                                    selectedSubsectionId,
                                    availableSubsections,
                                    context
                                )
                                navController.navigate(
                                    Screen.Certificate.passData(
                                        sectionName = sectionName,
                                        score = score,
                                        total = questions.size
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun filterQuestions(
    all: List<TestQuestion>,
    sectionId: String?,
    difficulty: String?,
    subsectionId: String?
): List<TestQuestion> {
    var filtered = all
    if (sectionId != null) {
        filtered = filtered.filter { it.sectionId == sectionId }
    }
    if (difficulty != null) {
        filtered = filtered.filter { it.difficulty == difficulty }
    }
    if (subsectionId != null && sectionId == "private_histology") {
        filtered = filtered.filter { it.subsectionId == subsectionId }
    }
    return filtered
}

private fun getSectionName(
    selectedSectionId: String?,
    selectedSubsectionId: String?,
    availableSubsections: List<Subsection>,
    context: Context
): String {
    return when (selectedSectionId) {
        "cytology" -> context.getString(R.string.section_cytology)
        "embryology" -> context.getString(R.string.section_embryology)
        "epithelial_tissues" -> context.getString(R.string.section_epithelial_tissues)
        "connective_tissues" -> context.getString(R.string.section_connective_tissues)
        "muscle_tissues" -> context.getString(R.string.section_muscle_tissues)
        "nervous_tissue" -> context.getString(R.string.section_nervous_tissue)
        "private_histology" -> {
            availableSubsections.find { it.id == selectedSubsectionId }?.title
                ?: context.getString(R.string.section_private_histology)
        }
        else -> selectedSectionId ?: context.getString(R.string.section_unknown)
    }
}