package com.vet.histology.ui.screens.games

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlin.math.roundToInt

private val SEQUENCES = listOf(
    "Митоз" to listOf("Профаза", "Метафаза", "Анафаза", "Телофаза"),
    "Слои эпидермиса (от базальной мембраны)" to listOf(
        "Базальный слой", "Шиповатый слой", "Зернистый слой", "Блестящий слой", "Роговой слой"),
    "Нефрон (по ходу мочи)" to listOf(
        "Почечное тельце", "Проксимальный каналец", "Петля Генле", "Дистальный каналец", "Собирательная трубочка"),
    "Рефлекторная дуга" to listOf(
        "Рецептор", "Чувствительный нейрон", "Вставочный нейрон", "Двигательный нейрон", "Рабочий орган"),
    "Стенка пищеварительной трубки (изнутри)" to listOf(
        "Слизистая", "Подслизистая основа", "Мышечная оболочка", "Серозная оболочка"),
    "Сперматогенез" to listOf(
        "Сперматогонии", "Сперматоцит I порядка", "Сперматоцит II порядка", "Сперматида", "Спермий"),
    "Клеточный цикл" to listOf(
        "G1 пресинтетический", "S синтетический", "G2 постсинтетический", "M митоз"),
    "Бронхиальное дерево" to listOf(
        "Трахея", "Главные бронхи", "Долевые бронхи", "Бронхиолы", "Альвеолы"),
    "Овогенез" to listOf(
        "Овогонии", "Овоцит I порядка", "Овоцит II порядка", "Яйцеклетка"),
    "Компактное вещество кости (с поверхности)" to listOf(
        "Периост", "Наружные пластинки", "Остеоны", "Внутренние пластинки", "Эндост")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SequenceGameScreen(navController: NavController) {
    var run by remember { mutableStateOf<List<Pair<String, List<String>>>>(emptyList()) }
    var startTime by remember { mutableStateOf(System.currentTimeMillis()) }
    var idx by remember { mutableIntStateOf(0) }
    var pool by remember { mutableStateOf<List<String>>(emptyList()) }
    var placed by remember { mutableStateOf<List<String>>(emptyList()) }
    var solved by remember { mutableIntStateOf(0) }
    var msg by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }
    var draggedItem by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val petManager = VetApplication.petManager

    LaunchedEffect(Unit) {
        run = SEQUENCES.shuffled().take(5)
        pool = run[0].second.shuffled()
    }
    LaunchedEffect(finished) {
        if (finished) {
            petManager.addPetExp(solved * 12)
            val timeSec = ((System.currentTimeMillis() - startTime) / 1000).toInt()
            val bestTime = if (solved > 0) timeSec / solved else 0
            VetApplication.gameStatsManager.recordSequenceRun(solved, bestTime)
            if (solved == 5) VetApplication.achievementManager.setProgress("sq_master", 1)
            if (bestTime in 1..20) VetApplication.achievementManager.setProgress("sq_speed", 1)
            VetApplication.achievementManager.incrementProgress("sq_fan", solved)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(solved / 2 + 1)
            petManager.addPetEnergy(10)
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🧩 Гисто-пазл: собери порядок", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        if (run.isEmpty()) {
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
                Text("🏁 Раунд завершён!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Собрано последовательностей: $solved/5")
                Text("Награда: +${solved * 12} XP, +${solved / 2 + 1} 🍖, +10 ATP")
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    run = SEQUENCES.shuffled().take(5)
                    idx = 0
                    pool = run[0].second.shuffled()
                    placed = emptyList()
                    solved = 0
                    msg = null
                    finished = false
                }) { Text("Играть ещё раз") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { navController.popBackStack() }) { Text("Выйти") }
            }
            return@Scaffold
        }
        val cur = run[idx]
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text("Последовательность ${idx + 1}/${run.size}: ${cur.first}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Перетаскивай элементы в правильном порядке (или тапай)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            
            Card(
                Modifier.fillMaxWidth().heightIn(min = 80.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(10.dp)) {
                    if (placed.isEmpty()) {
                        Text("— перетащи элементы сюда —", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    placed.forEach { p ->
                        Spacer(Modifier.height(4.dp))
                        AssistChip(
                            onClick = {
                                placed = placed - p
                                pool = pool + p
                                msg = null
                            },
                            label = { Text("✔ $p") }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            
            Text("Доступные элементы (тапни или перетащи):", 
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            
            pool.forEach { p ->
                Spacer(Modifier.height(6.dp))
                Card(
                    onClick = {
                        pool = pool - p
                        placed = placed + p
                        msg = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        p,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(Modifier.height(16.dp))
            val currentMsg = msg
            if (currentMsg != null) {
                Text(currentMsg, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }
            Row {
                Button(
                    onClick = {
                        if (placed == cur.second) {
                            solved++
                            msg = null
                            if (idx + 1 >= run.size) finished = true
                            else {
                                idx++
                                pool = run[idx].second.shuffled()
                                placed = emptyList()
                            }
                        } else {
                            msg = "❌ Порядок неверный. Нажми на фишки сверху, чтобы убрать."
                        }
                    },
                    enabled = placed.size == cur.second.size
                ) { Text("Проверить") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = {
                    placed = emptyList()
                    pool = cur.second.shuffled()
                }) { Text("Сброс") }
            }
            Spacer(Modifier.height(12.dp))
            Text("Собрано: $solved", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
        }
    }
}
