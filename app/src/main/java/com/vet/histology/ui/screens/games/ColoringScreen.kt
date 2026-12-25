package com.vet.histology.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.launch

private data class Dye(val id: String, val name: String, val color: Color)
private data class ColorItem(val name: String, val dye: String, val hint: String)
private data class ColorLevel(val title: String, val items: List<ColorItem>)

private val DYES = listOf(
    Dye("hematoxylin", "Гематоксилин", Color(0xFF5C6BC0)),
    Dye("eosin", "Эозин", Color(0xFFF48FB1)),
    Dye("sudan", "Судан III", Color(0xFFFF7043)),
    Dye("pas", "PAS-реакция", Color(0xFFEC407A)),
    Dye("orcein", "Орцеин", Color(0xFF8D6E63)),
    Dye("silver", "Импрегнация серебром", Color(0xFF616161))
)

private val LEVELS = listOf(
    ColorLevel("Клетка (гематоксилин-эозин)", listOf(
        ColorItem("Ядро", "hematoxylin", "Базофилия: ДНК/РНК кислотны, связывают основной краситель"),
        ColorItem("Цитоплазма", "eosin", "Ацидофилия: белки цитоплазмы связывают кислый краситель"),
        ColorItem("Включение гликогена", "pas", "PAS-положительно: полисахариды дают малиновую окраску")
    )),
    ColorLevel("Волокна соединительной ткани", listOf(
        ColorItem("Коллагеновые волокна", "eosin", "Ацидофильны: розовые при гематоксилин-эозине"),
        ColorItem("Эластические волокна", "orcein", "Орцеин окрашивает эластин в коричневый"),
        ColorItem("Ретикулярные волокна", "silver", "Аргирофилия: импрегнация серебром в чёрный")
    )),
    ColorLevel("Жиры и слизи", listOf(
        ColorItem("Капля жира в адипоците", "sudan", "Судан III растворяется в жире — оранжево-красный"),
        ColorItem("Слизь бокаловидной клетки", "pas", "Муцины PAS-положительны"),
        ColorItem("Ядро, оттеснённое к периферии", "hematoxylin", "Ядро всегда базофильно")
    )),
    ColorLevel("Нервная ткань", listOf(
        ColorItem("Тигроид (глыбки Ниссля)", "hematoxylin", "Зернистая ЭПС и РНК — базофилия"),
        ColorItem("Нейрофибриллы", "silver", "Импрегнация серебром по Гольджи"),
        ColorItem("Миелиновая оболочка", "silver", "Осмий и серебро дают чёрный миелин")
    )),
    ColorLevel("Хрящ и кость", listOf(
        ColorItem("Матрикс костной ткани", "eosin", "Ацидофилен: коллаген и минерализация — розовый"),
        ColorItem("Матрикс гиалинового хряща", "hematoxylin", "Базофилен: сульфатированные ГАГ"),
        ColorItem("Ядро остеоцита в лакуне", "hematoxylin", "Ядро базофильно")
    )),
    ColorLevel("Мазок крови", listOf(
        ColorItem("Эритроцит", "eosin", "Ацидофилен: гемоглобин — розовый"),
        ColorItem("Ядро лимфоцита", "hematoxylin", "Плотный хроматин — базофилия"),
        ColorItem("Гранулы базофила", "hematoxylin", "Гранулы с гепарином базофильны")
    ))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColoringScreen(navController: NavController) {
    var levelIdx by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongTried by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedDye by remember { mutableStateOf("hematoxylin") }
    var msg by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }
    var totalWrong by remember { mutableIntStateOf(0) }
    val brushStrokes = remember { mutableStateListOf<Pair<Offset, Color>>() }
    val scope = rememberCoroutineScope()
    val petManager = VetApplication.petManager

    val level = LEVELS[levelIdx]
    val totalItems = LEVELS.sumOf { it.items.size }

    LaunchedEffect(finished) {
        if (finished) {
            val exp = (totalItems * 8 - totalWrong * 3).coerceAtLeast(15)
            petManager.addPetExp(exp)
            VetApplication.gameStatsManager.recordColoringLevel(totalWrong == 0, totalItems)
            if (totalWrong == 0) VetApplication.achievementManager.setProgress("cl_perfect", 1)
            VetApplication.achievementManager.setProgress("cl_palette", 6)
            VetApplication.achievementManager.incrementProgress("cl_artist", totalItems)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(2)
            petManager.addPetEnergy(10)
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🎨 Раскраска препарата", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        if (finished) {
            val exp = (totalItems * 8 - totalWrong * 3).coerceAtLeast(15)
            Column(
                Modifier.fillMaxSize().padding(pad).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏆 Все препараты окрашены!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Ошибок за игру: $totalWrong")
                Text("Награда: +$exp XP, +2 🍖, +10 ATP")
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    levelIdx = 0
                    solved = emptySet()
                    wrongTried = emptySet()
                    msg = null
                    finished = false
                    totalWrong = 0
                }) { Text("Играть ещё раз") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { navController.popBackStack() }) { Text("Выйти") }
            }
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Уровень ${levelIdx + 1}/${LEVELS.size}: ${level.title}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Рисуй пальцем по структуре, выбрав краситель. Нажми структуру для проверки.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            val color = DYES.find { it.id == selectedDye }?.color ?: Color.Gray
                            brushStrokes.add(change.position to color)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    brushStrokes.forEach { (pos, color) ->
                        drawCircle(color = color, radius = 8f, center = pos)
                    }
                }
                if (brushStrokes.isEmpty()) {
                    Text(
                        "🖌 Рисуй здесь!",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            level.items.forEachIndexed { i, item ->
                val dye = DYES.first { it.id == item.dye }
                val isSolved = solved.contains(i)
                Spacer(Modifier.height(8.dp))
                Card(
                    onClick = {
                        if (isSolved) return@Card
                        if (selectedDye == item.dye) {
                            solved = solved + i
                            msg = "✅ ${item.name}: верно!"
                            if (solved.size == level.items.size) {
                                if (levelIdx + 1 >= LEVELS.size) finished = true
                                else {
                                    levelIdx++
                                    solved = emptySet()
                                    wrongTried = emptySet()
                                    msg = null
                                    brushStrokes.clear()
                                }
                            }
                        } else {
                            totalWrong++
                            wrongTried = wrongTried + i
                            msg = "❌ ${item.name}: неверно. Подсказка: ${item.hint}"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSolved) dye.color.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(28.dp).clip(RoundedCornerShape(6.dp))
                                .background(if (isSolved) dye.color else Color(0xFFBDBDBD))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(item.name, fontWeight = FontWeight.Medium)
                            if (isSolved) {
                                Text(dye.name, style = MaterialTheme.typography.bodySmall)
                            } else if (wrongTried.contains(i)) {
                                Text("была ошибка — вспомни гистохимию",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            msg?.let { m ->
                Text(m, style = MaterialTheme.typography.bodyMedium,
                    color = if (m.startsWith("✅")) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            Text("Палитра красителей:", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            DYES.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { dye ->
                        Card(
                            onClick = { selectedDye = dye.id },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedDye == dye.id)
                                    MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)).background(dye.color))
                                Spacer(Modifier.width(8.dp))
                                Text(dye.name, style = MaterialTheme.typography.bodySmall, fontSize = 12.sp)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
            }
            
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { brushStrokes.clear() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("🧹 Очистить холст") }
            Spacer(Modifier.height(16.dp))
        }
    }
}
