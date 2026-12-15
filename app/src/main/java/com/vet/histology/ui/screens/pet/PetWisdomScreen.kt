package com.vet.histology.ui.screens.pet

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.manager.WisdomManager
import com.vet.histology.ui.viewmodel.WisdomViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetWisdomScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val wisdomManager = remember { WisdomManager(context, VetApplication.gamePrefs) }
    val viewModel: WisdomViewModel = viewModel(
        factory = WisdomViewModel.Factory(wisdomManager)
    )

    val currentFact by viewModel.currentFact.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val answeredCount by viewModel.answeredCount.collectAsState()

    var showAnswer by remember { mutableStateOf(false) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var isCorrect by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadFacts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🧠 Мудрость питомца", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.nextFact() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Новый факт")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            // Карточка питомца
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    var pulse by remember { mutableStateOf(1f) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            pulse = 1.1f
                            delay(500.milliseconds)
                            pulse = 1f
                            delay(500.milliseconds)
                        }
                    }

                    AnimatedContent(
                        targetState = currentFact?.id,
                        transitionSpec = { fadeIn() + scaleIn() togetherWith fadeOut() + scaleOut() }
                    ) { _ ->
                        Text(
                            text = "🦉",
                            fontSize = 64.sp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🧠 Твой питомец хочет поделиться мудростью!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center
                    )
                    if (answeredCount > 0) {
                        Text(
                            text = "Вопросов отвечено: $answeredCount",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            val fact = currentFact
            if (fact != null) {
                // Факт
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "📖 ${fact.text}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Источник: ${fact.source}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (fact.sourceUrl != null) {
                                TextButton(
                                    onClick = { /* Открыть URL */ },
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("🔗", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }

                // Вопрос
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "❓ Проверь себя:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = fact.question ?: "Что ты запомнил из этого факта?",
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (!showAnswer) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                fact.options?.forEach { option ->
                                    Button(
                                        onClick = {
                                            val correct = option == fact.correctAnswer
                                            selectedAnswer = option
                                            isCorrect = correct
                                            showAnswer = true
                                            showResult = true
                                            if (correct) viewModel.onCorrectAnswer()
                                            scope.launch {
                                                delay(1500.milliseconds)
                                                showResult = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selectedAnswer == option && showResult) {
                                                if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)
                                            } else {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            }
                                        )
                                    ) {
                                        Text(
                                            text = option,
                                            color = if (selectedAnswer == option && showResult) Color.White
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (showAnswer) {
                            AnimatedVisibility(
                                visible = showAnswer,
                                enter = fadeIn() + scaleIn(),
                                exit = fadeOut() + scaleOut()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isCorrect) {
                                        Text(
                                            text = "✅ Правильно! +20 XP!",
                                            fontSize = 18.sp,
                                            color = Color(0xFF4CAF50),
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = "❌ Неправильно. Правильный ответ: ${fact.correctAnswer ?: ""}",
                                            fontSize = 16.sp,
                                            color = Color(0xFFF44336)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            showAnswer = false
                                            selectedAnswer = null
                                            showResult = false
                                            viewModel.nextFact()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Следующий факт")
                                    }
                                }
                            }
                        }
                    }
                }

                // Статистика
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📊", fontSize = 24.sp)
                            Text("$answeredCount", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("отвечено", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📚", fontSize = 64.sp)
                        Text(
                            "Нет фактов для отображения",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { viewModel.loadFacts() }, modifier = Modifier.padding(top = 16.dp)) {
                            Text("Загрузить")
                        }
                    }
                }
            }
        }
    }
}