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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PairCard(val termId: String, val text: String, val isTerm: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairsGameScreen(navController: NavController) {
    val termIndex by VetApplication.atlasRepository.termIndex.collectAsState()
    var round by remember { mutableIntStateOf(0) }
    var startTime by remember { mutableStateOf(System.currentTimeMillis()) }
    var cards by remember { mutableStateOf<List<PairCard>>(emptyList()) }
    var flipped by remember { mutableStateOf<List<Int>>(emptyList()) }
    var matched by remember { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val petManager = VetApplication.petManager

    LaunchedEffect(termIndex, round) {
        if (cards.isEmpty() && termIndex.size >= 6) {
            val pairs = termIndex.filter { (k, d) -> k.length <= 24 && d.length in 20..70 }
                .toList().shuffled().take(6)
            cards = pairs.flatMap { (t, d) ->
                listOf(
                    PairCard(t, t, true),
                    PairCard(t, d.replace(Regex("<[^>]*>"), "").trim(), false)
                )
            }.shuffled()
        }
    }
    LaunchedEffect(matched) {
        if (cards.isNotEmpty() && matched.size == 6 && !finished) {
            finished = true
            petManager.addPetExp(maxOf(20, 70 - moves * 2))
            val timeSec = ((System.currentTimeMillis() - startTime) / 1000).toInt()
            VetApplication.gameStatsManager.recordPairsGame(timeSec, moves, moves == matched.size)
            if (timeSec <= 30) VetApplication.achievementManager.setProgress("pr_lightning", 1)
            if (moves == matched.size) VetApplication.achievementManager.setProgress("pr_flawless", 1)
            VetApplication.achievementManager.incrementProgress("pr_gm", 1)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(2)
            petManager.addPetEnergy(10)
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🃏 Пары: термин ↔ определение", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScroll(rememberScrollState()).padding(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ходы: $moves", fontWeight = FontWeight.SemiBold)
                Text("Пары: ${matched.size}/6", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            cards.indices.chunked(2).forEach { rowIdx ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowIdx.forEach { i ->
                        val card = cards[i]
                        val open = flipped.contains(i) || matched.contains(card.termId)
                        Card(
                            onClick = {
                                if (flipped.size == 2 || flipped.contains(i) || matched.contains(card.termId)) return@Card
                                val nf = flipped + i
                                flipped = nf
                                if (nf.size == 2) {
                                    moves++
                                    val a = cards[nf[0]]
                                    val b = cards[nf[1]]
                                    scope.launch {
                                        if (a.termId == b.termId && a.isTerm != b.isTerm) {
                                            delay(350)
                                            matched = matched + a.termId
                                            flipped = emptyList()
                                        } else {
                                            delay(900)
                                            flipped = emptyList()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(110.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    matched.contains(card.termId) -> MaterialTheme.colorScheme.primaryContainer
                                    open -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
                                if (open) {
                                    Text(card.text, style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center)
                                } else {
                                    Text("❓", fontSize = 28.sp)
                                }
                            }
                        }
                    }
                    if (rowIdx.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
            }
            if (finished) {
                Spacer(Modifier.height(16.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆 Все пары собраны!", fontWeight = FontWeight.Bold)
                        Text("Ходов: $moves · Награда +${maxOf(20, 70 - moves * 2)} XP, +2 🍖, +10 ATP")
                        Spacer(Modifier.height(8.dp))
                        Row {
                            Button(onClick = {
                                cards = emptyList(); matched = emptySet()
                                flipped = emptyList(); moves = 0; finished = false; round++
                            }) { Text("Ещё раз") }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(onClick = { navController.popBackStack() }) { Text("Выйти") }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
