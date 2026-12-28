package com.vet.histology.ui.screens.filword

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.ui.viewmodel.FilwordViewModel
import com.vet.histology.utils.FilwordPuzzle
import com.vet.histology.data.repository.CloudContentRepository

private val GREEN = Color(0xFF4CAF50)
private val GOLD = Color(0xFFFFD700)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilwordScreen(navController: NavController) {
    val vm: FilwordViewModel = viewModel(factory = FilwordViewModel.factory(remember { VetApplication.petManager }))
    val context = LocalContext.current
    val puzzle by vm.puzzle.collectAsState()
    val found by vm.found.collectAsState()
    val selection by vm.selection.collectAsState()
    val lastDef by vm.lastDef.collectAsState()
    val done by vm.done.collectAsState()
    var diff by remember { mutableStateOf(1) }

    LaunchedEffect(Unit) {
        val json = try {
            context.assets.open("glossary.json").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            com.vet.histology.data.repository.CloudContentRepository.localFile(context, "glossary.dat")?.readText() ?: context.assets.open("glossary.dat").bufferedReader().use { it.readText() }
        }
        vm.start(json, diff)
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🔤 Филворд", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
    }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Лёгкий" to 0, "Средний" to 1, "Сложный" to 2).forEach { (label, d) ->
                    OutlinedButton(
                        onClick = { diff = d; vm.setDifficulty(d) },
                        enabled = diff != d
                    ) { Text(label, fontSize = 13.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
            puzzle?.let { pz ->
                Text("Найдено: ${found.size} / ${pz.placements.size}", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                FilwordGrid(pz, foundCells(pz, found), selection.toSet(), vm)
                Spacer(Modifier.height(16.dp))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    pz.placements.forEach { p ->
                        val isFound = found.contains(p.term.word)
                        Text(
                            text = p.term.display.uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (isFound) TextDecoration.LineThrough else null,
                            color = if (isFound) GREEN else MaterialTheme.colorScheme.onSurface
                        )
                        if (isFound) {
                            Text(p.term.definition, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                lastDef?.let { def ->
                    Spacer(Modifier.height(12.dp))
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Text(def, Modifier.padding(12.dp), fontSize = 13.sp)
                    }
                }
                if (done) {
                    Spacer(Modifier.height(12.dp))
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = GOLD.copy(alpha = 0.2f))
                    ) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎉 Пройден! +3 🍖 +20 ATP +15 XP", fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { vm.newPuzzle() }) { Text("Ещё один") }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun foundCells(pz: FilwordPuzzle, found: Set<String>): Set<Pair<Int, Int>> =
    pz.placements.filter { found.contains(it.term.word) }.flatMap { it.cells }.toSet()

@Composable
private fun FilwordGrid(
    pz: FilwordPuzzle,
    foundCells: Set<Pair<Int, Int>>,
    sel: Set<Pair<Int, Int>>,
    vm: FilwordViewModel
) {
    BoxWithConstraints {
        val maxCell: Dp = if (pz.size <= 8) 42.dp else if (pz.size <= 10) 36.dp else 30.dp
        val cell: Dp = minOf(maxCell, maxWidth / pz.size)
        val fs = (cell.value * 0.45f).sp
        Box(
            Modifier
                .size(cell * pz.size)
                .pointerInput(pz.size, cell) {
                    val px = cell.toPx()
                    fun at(x: Float, y: Float): Pair<Int, Int>? {
                        val c = (x / px).toInt(); val r = (y / px).toInt()
                        return if (r in 0 until pz.size && c in 0 until pz.size) r to c else null
                    }
                    detectDragGestures(
                        onDragStart = { o -> at(o.x, o.y)?.let { vm.onCellDown(it.first, it.second) } },
                        onDrag = { ch, _ -> at(ch.position.x, ch.position.y)?.let { vm.onCellEnter(it.first, it.second) } },
                        onDragEnd = { vm.onCellUp() },
                        onDragCancel = { vm.onCellUp() }
                    )
                }
        ) {
            Column(Modifier.fillMaxSize()) {
                for (r in 0 until pz.size) {
                    Row(Modifier.fillMaxWidth()) {
                        for (c in 0 until pz.size) {
                            val p = r to c
                            val bg = when {
                                sel.contains(p) -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                foundCells.contains(p) -> GREEN.copy(alpha = 0.4f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Box(
                                Modifier.size(cell).padding(1.dp).background(bg, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(pz.grid[r][c].toString(), fontSize = fs, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
