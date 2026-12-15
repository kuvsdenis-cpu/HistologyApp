package com.vet.histology.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.Animations
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColloquiumListScreen(navController: NavController) {
    val coroutineScope = rememberCoroutineScope()

    val colloquiums: List<Pair<String, String>> = listOf(
        "Коллоквиум 1: Цитология и Эмбриология" to "cytology,embryology",
        "Коллоквиум 2: Общая гистология" to "epithelial_tissues,connective_tissues,muscle_tissues,nervous_tissue",
        "Коллоквиум 3: Частная гистология" to "private_histology"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.colloquium_title)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = colloquiums,
                key = { index, _ -> index }
            ) { index, pair ->
                val (title, sectionIds) = pair
                val delayTime = index * 50L
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(delayTime.milliseconds)
                    visible = true
                }

                val scale = remember { Animatable(1f) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale.value)
                        .alpha(if (visible) 1f else 0f)
                        .animateContentSize(animationSpec = Animations.defaultTween)
                        .clickWithFeedback {
                            coroutineScope.launch {
                                scale.animateTo(0.95f, animationSpec = spring())
                                delay(100.milliseconds)
                                scale.animateTo(1f, animationSpec = spring())
                            }
                            navController.navigate(Screen.ColloquiumQuiz.passColloquiumId(sectionIds))
                        },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}