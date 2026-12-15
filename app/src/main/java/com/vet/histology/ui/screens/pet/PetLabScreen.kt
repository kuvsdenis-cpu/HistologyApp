package com.vet.histology.ui.screens.pet

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.data.model.CraftRecipe
import com.vet.histology.data.model.ElementRegistry
import com.vet.histology.ui.components.ElementChip
import com.vet.histology.ui.components.ElementImage
import com.vet.histology.ui.navigation.Screen
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items

/**
 * АЛХИМИЯ: сетка элементов → котёл (2–4) → «Создать».
 * Книга открытий: все рецепты, неоткрытые = «???».
 * Подсказка — 150 ATP (отдельная кнопка). Задания — «Великая сборка».
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PetLabScreen(navController: NavController) {
    val petManager = remember { VetApplication.petManager }
    val scope = rememberCoroutineScope()

    val available by petManager.getUnlockedComponents().collectAsState(initial = emptySet())
    val discovered by petManager.getDiscoveredRecipes().collectAsState(initial = emptySet())
    val energy by petManager.getPetEnergy().collectAsState(initial = 100)
    val inventory by petManager.getInventory().collectAsState(initial = emptyMap())

    var cauldron by remember { mutableStateOf<List<String>>(emptyList()) }
    var tab by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); message = null } }

    // Восстановление L1-элементов за уже просмотренные слайды
    LaunchedEffect(Unit) { petManager.syncElementsFromViewedSlides() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("⚗️ Лаборатория алхимии") },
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
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            Text("⚡ $energy ATP · Открыто рецептов: ${discovered.size} · Элементов: ${available.size}", fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            TabRow(selectedTabIndex = tab) {
                Tab(tab == 0, onClick = { tab = 0 }, text = { Text("Котёл") })
                Tab(tab == 1, onClick = { tab = 1 }, text = { Text("Книга открытий") })
            }
            if (tab == 0) {
                // ВЕСЬ контент вкладки — в скролле, сетка не-lazy (гарантированно видна)
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (i in 0..3) {
                                    val id = cauldron.getOrNull(i)
                                    Box(
                                        Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.background)
                                            .clickable {
                                                if (id != null) cauldron = cauldron - id
                                                else message = "👇 Тапай элементы в сетке ниже — они полетят в котёл"
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (id != null) ElementImage(id, ElementRegistry.name(id), Modifier.size(56.dp))
                                        else Text("+", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val res = petManager.tryCombine(cauldron)
                                            message = res.message
                                            if (res.success) cauldron = emptyList()
                                        }
                                    },
                                    enabled = cauldron.size in 2..4,
                                    modifier = Modifier.weight(1f)
                                ) { Text("Создать (−15 ATP)") }
                                TextButton(onClick = { cauldron = emptyList() }) { Text("Очистить") }
                            }
                            Spacer(Modifier.height(4.dp))
                            // Подсказка — отдельной строкой, всегда видна
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        message = petManager.buyHint() ?: "💡 Подсказок пока нет (нужны доступные ингредиенты)"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("💡 Подсказка (−150 ATP)") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp)) {
                            Text("🏆 Великая сборка", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            QuestRow("👁️ Собери глаз (орган)", inventory.containsKey("eye") || inventory.containsKey("eyes"))
                            QuestRow("❤️ Собери сердце (орган)", inventory.containsKey("heart"))
                            QuestRow("👤 Собери голову (часть)", inventory.containsKey("head"))
                            QuestRow("✨ Создай полноценный организм", inventory.containsKey("full_organism"))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (available.isEmpty()) {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Котлу нечего варить: нет элементов.", fontWeight = FontWeight.Bold)
                                Text("Каждый просмотренный слайд атласа даёт блок L1 (ядро, митохондрия, коллаген…). Из них в котле собираются клетки → ткани → органы.", fontSize = 13.sp)
                                Button(onClick = { navController.navigate(Screen.Atlas.route) }) { Text("📖 Открыть атлас") }
                            }
                        }
                    } else {
                        Text("Элементы: ${available.size} (тап — в котёл, долгий тап — термин):", fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        // НЕ-LAZY СЕТКА: строки по 4 чипа, рендерится всегда
                        available.sortedBy { ElementRegistry.level(it) }.chunked(4).forEach { rowItems ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { id ->
                                    ElementChip(
                                        id = id,
                                        modifier = Modifier.weight(1f),
                                        selected = cauldron.contains(id),
                                        onClick = {
                                            if (!cauldron.contains(id) && cauldron.size < 4) cauldron = cauldron + id
                                            else message = "Котёл полон (максимум 4) или элемент уже внутри"
                                        },
                                        onLongClick = {
                                            message = "📖 ${ElementRegistry.name(id)} · ${ElementRegistry.levelName(ElementRegistry.level(id))}"
                                        }
                                    )
                                }
                                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else {
                val recipes = remember { petManager.getAllRecipesPublic() }
                androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize()) {
                    items(recipes.sortedBy { it.tier }) { r ->
                        RecipeRow(r, discovered.contains(r.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestRow(text: String, done: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(if (done) "✅" else "○", fontSize = 14.sp)
        Text(text, fontSize = 13.sp,
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun RecipeRow(r: CraftRecipe, discovered: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (discovered) {
            Text(r.ingredients.joinToString(" + ") { ElementRegistry.name(it) },
                fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(" → ", fontSize = 12.sp)
            ElementImage(r.result, ElementRegistry.name(r.result), Modifier.size(28.dp))
        } else {
            Text("??? — экспериментируй (тир ${r.tier})", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(" → ???", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}