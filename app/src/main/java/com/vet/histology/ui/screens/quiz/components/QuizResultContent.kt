package com.vet.histology.ui.screens.quiz.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.Animations
import com.vet.histology.ui.utils.Dimensions
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun QuizResultContent(
    questions: List<TestQuestion>,
    score: Int,
    onRestart: () -> Unit,
    navController: NavController,
    onCertificate: () -> Unit
) {
    val total = questions.size
    val percent = if (total > 0) (score * 100 / total) else 0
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
            elevation = CardDefaults.cardElevation(Dimensions.cardElevation),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(Dimensions.paddingExtraLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.quiz_result_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.quiz_result_score, score, total),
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
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.quiz_restart))
            }

            // ===== КНОПКА НА ЭКРАН ВЫБОРА ТЕСТА =====
            Button(
                onClick = {
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.Quiz.route) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Назад к выбору теста")
            }

            Button(
                onClick = onCertificate,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Text(stringResource(R.string.quiz_certificate_action))
            }
        }
    }
}