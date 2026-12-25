package com.vet.histology.ui.screens.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MqQuestion(
    val prompt: String,
    val options: List<String>,
    val correct: Int,
    val key: String
)

private fun clean(s: String) = s.replace(Regex("<[^>]*>"), "").trim()

private fun buildMqQuestions(terms: Map<String, String>): List<MqQuestion> {
    val pool = terms.filter { (k, d) -> d.length in 40..220 && k.length <= 40 }.toList()
    if (pool.size < 8) return emptyList()
    return pool.shuffled().take(10).map { (term, def) ->
        val ct = clean(term)
        val cd = clean(def)
        if (cd.length <= 200) {
            val dummies = pool.filter { it.first != term }.shuffled().take(3).map { clean(it.first) }
            val opts = (listOf(ct) + dummies).shuffled()
            MqQuestion(cd, opts, opts.indexOf(ct), term)
        } else {
            val dummies = pool.filter { it.first != term }.shuffled().take(3).map { clean(it.second) }
            val opts = (listOf(cd) + dummies).shuffled()
            MqQuestion("Что это такое: $ct?", opts, opts.indexOf(cd), term)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicroQuizScreen(navController: NavController) {
    val termIndex by VetApplication.atlasRepository.termIndex.collectAsState()
    var queue by remember { mutableStateOf<List<MqQuestion>>(emptyList()) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val petManager = VetApplication.petManager

    LaunchedEffect(termIndex) {
        if (queue.isEmpty() && termIndex.size >= 8) queue = buildMqQuestions(termIndex)
    }
    LaunchedEffect(finished) {
        if (finished) {
            petManager.addPetExp(score * 3)
            VetApplication.gameStatsManager.recordMicroQuizRound(score, queue.size)
            if (score == queue.size) VetApplication.achievementManager.setProgress("mq_perfect", 1)
            VetApplication.achievementManager.incrementProgress("mq_master", score)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(2)
            petManager.addPetEnergy(10)
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🎯 Микро-тест", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        if (queue.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        if (finished) {
            Column(
                Modifier.fillMaxSize().padding(pad).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏁 Финиш!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Правильных ответов: $score", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("Награда питомцу: +${score * 3} XP, +2 🍖, +10 ATP")
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    queue = buildMqQuestions(termIndex); idx = 0; score = 0; picked = -1; finished = false
                }) { Text("Играть ещё раз") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { navController.popBackStack() }) { Text("Выйти") }
            }
            return@Scaffold
        }
        val q = queue.getOrNull(idx)
        if (q == null) {
            finished = true
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Вопрос ${idx + 1}/${queue.size}", fontWeight = FontWeight.SemiBold)
                Text("✅ $score", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Text(q.prompt, Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge, lineHeight = 22.sp)
            }
            q.options.forEachIndexed { i, opt ->
                val color = when {
                    picked == -1 -> MaterialTheme.colorScheme.surface
                    i == q.correct -> MaterialTheme.colorScheme.primaryContainer
                    i == picked -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                Spacer(Modifier.height(8.dp))
                Card(
                    onClick = {
                        if (picked != -1) return@Card
                        picked = i
                        if (i == q.correct) score++
                        scope.launch {
                            delay(900)
                            if (i != q.correct) queue = queue + q
                            idx++
                            picked = -1
                            if (idx >= queue.size) finished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = color)
                ) {
                    Text(opt, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
