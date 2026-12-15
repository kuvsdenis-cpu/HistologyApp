package com.vet.histology.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.data.model.ElementRegistry
import com.vet.histology.manager.EvolutionProgress
import com.vet.histology.ui.components.FeedbackToast
import com.vet.histology.ui.components.PartImage
import com.vet.histology.ui.components.StageImage
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.viewmodel.PetViewModel

/**
 * Главный экран питомца HistoPet.
 * Аватар — PNG-стадия (StageImage) + overlay экипировки; Lottie — только
 * событийные анимации (кормление/игра/эволюция). Экономика: еда 🍖 из
 * обучения, кормление даёт ATP, игра даёт XP.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetScreen(navController: NavController, onBack: () -> Unit) {
    // Единый экземпляр PetManager из VetApplication
    val petManager = remember { VetApplication.petManager }
    val viewModel: PetViewModel = viewModel(factory = PetViewModel.Factory(petManager))
    val petVisuals = remember { PetVisuals(petManager) }

    val petName by viewModel.petName.collectAsState()
    val petStage by viewModel.petStage.collectAsState()
    val petExp by viewModel.petExp.collectAsState()
    val petEnergy by viewModel.petEnergy.collectAsState()
    val petMaxEnergy by viewModel.petMaxEnergy.collectAsState()
    val petFood by viewModel.petFood.collectAsState()
    val equippedParts by viewModel.equippedParts.collectAsState()
    val maxSlots by viewModel.maxSlots.collectAsState()
    val evolutionProgress by viewModel.evolutionProgress.collectAsState()
    val isGoldenSkin by viewModel.isGoldenSkinUnlocked.collectAsState()
    val currentAction by viewModel.currentAction.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        petManager.newRecipeUnlocked.collect { recipeId ->
            val recipe = petManager.getRecipeById(recipeId)
            val name = recipe?.let { ElementRegistry.name(it.result) } ?: recipeId
            snackbarHostState.showSnackbar("🔬 Новый рецепт открыт: $name!")
        }
    }
    LaunchedEffect(Unit) {
        petManager.newComponentUnlocked.collect { componentId ->
            snackbarHostState.showSnackbar("🧩 Новый элемент: ${ElementRegistry.name(componentId)}!")
        }
    }
    LaunchedEffect(Unit) {
        petManager.petEvolved.collect { newStage ->
            snackbarHostState.showSnackbar("🎉 Эволюция! ${petManager.getStageEmoji(newStage)} ${petManager.getStageName(newStage)}!")
            viewModel.setAction(PetAction.Evolve)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = if (isGoldenSkin) "👑 " else "🧬 ", fontSize = 20.sp)
                        Text(text = petName, fontWeight = FontWeight.Bold)
                        if (isGoldenSkin) {
                            Badge(containerColor = Color(0xFFFFD700), modifier = Modifier.padding(start = 4.dp)) {
                                Text("ЗОЛОТОЙ", fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
                },
                actions = {
                    // ПОДКЛЮЧЕНО: настройки питомца
                    IconButton(onClick = { navController.navigate(Screen.PetSettings.route) }) {
                        Icon(Icons.Default.Settings, "Настройки")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            PetContent(
                paddingValues, petStage, petExp, petEnergy, petMaxEnergy, petFood,
                equippedParts, maxSlots, evolutionProgress, isGoldenSkin,
                viewModel, navController, petVisuals, currentAction
            )
            toastMessage?.let { (message, icon) ->
                var toastVisible by remember { mutableStateOf(true) }
                FeedbackToast(
                    message = message, icon = icon, isVisible = toastVisible,
                    onDismiss = { toastVisible = false; viewModel.clearToast() },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
                )
            }
        }
    }
}

/** Содержимое экрана: прогресс, аватар, ресурсы, действия, инвентарь, навигация. */
@Suppress("LongParameterList")
@Composable
private fun PetContent(
    paddingValues: PaddingValues, petStage: Int, petExp: Int, petEnergy: Int, petMaxEnergy: Int,
    petFood: Int, equippedParts: Set<String>, maxSlots: Int, evolutionProgress: EvolutionProgress,
    isGoldenSkin: Boolean, viewModel: PetViewModel, navController: NavController,
    petVisuals: PetVisuals, currentAction: PetAction?
) {
    Column(
        Modifier.fillMaxSize().padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StageProgressCard(petStage, petExp, evolutionProgress, isGoldenSkin, viewModel)
        Spacer(Modifier.height(16.dp))
        PetAvatar(petStage, isGoldenSkin, viewModel, petVisuals, currentAction, petEnergy, petMaxEnergy, equippedParts)
        Spacer(Modifier.height(16.dp))
        EnergyAndSlotsRow(petEnergy, petMaxEnergy, petFood, equippedParts, maxSlots)
        Spacer(Modifier.height(16.dp))
        ActionButtonsRow(petEnergy, petMaxEnergy, petFood, viewModel, navController)
        Spacer(Modifier.height(16.dp))
        InventoryCard(equippedParts, maxSlots, navController)
        Spacer(Modifier.height(8.dp))
        LabAndStatsButtons(navController)
        Spacer(Modifier.height(8.dp))
        if (isGoldenSkin) GoldenSkinBadge()
        Spacer(Modifier.height(16.dp))
    }
}

/** Карточка стадии и прогресса эволюции. */
@Composable
private fun StageProgressCard(petStage: Int, petExp: Int, p: EvolutionProgress, isGoldenSkin: Boolean, vm: PetViewModel) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${vm.getStageEmoji(petStage)} ${vm.getStageName(petStage)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("⭐ $petExp XP", fontSize = 16.sp)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (!p.isMaxStage) p.progress else 1f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (isGoldenSkin) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                if (!p.isMaxStage) "${p.currentExp} / ${p.nextExp} XP до ${vm.getStageName(p.nextStage)}"
                else "✨ Максимальная стадия достигнута!",
                fontSize = 12.sp,
                color = if (!p.isMaxStage) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Аватар: PNG-стадия из drawable/pet/stages + overlay экипировки.
 * Крылья — ЗА стадией, остальные части — поверх. Lottie — только события.
 */
@Suppress("LongParameterList")
@Composable
private fun PetAvatar(
    petStage: Int, isGoldenSkin: Boolean, viewModel: PetViewModel, petVisuals: PetVisuals,
    currentAction: PetAction?, petEnergy: Int, petMaxEnergy: Int, equippedParts: Set<String>
) {
    val visual = petVisuals.getPetVisual(petStage, isGoldenSkin, petEnergy)
    Box(
        Modifier.size(250.dp)
            .shadow(20.dp, CircleShape, clip = false)
            .background(
                color = if (isGoldenSkin) Color(0xFFFFD700).copy(alpha = 0.2f) else visual.backgroundColor.copy(alpha = 0.3f),
                shape = CircleShape
            )
            .clickable { viewModel.setAction(PetAction.Play) },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(270.dp).clip(CircleShape).background(
            color = if (petEnergy > petMaxEnergy * 0.3f) Color.Green.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)))
        if (isGoldenSkin) {
            Box(Modifier.size(280.dp).clip(CircleShape).background(Color(0xFFFFD700).copy(alpha = 0.1f)))
        }
        // ЗАДНИЙ СЛОЙ: крылья
        if (equippedParts.contains("wings")) {
            PartImage("wings", 1, Modifier.size(240.dp).graphicsLayer { alpha = 0.65f })
        }
        // PNG-СТАДИЯ: зигота → морула → зверь → просветлённый (+ gold)
        StageImage(stage = petStage, golden = isGoldenSkin, modifier = Modifier.size(200.dp))
        // ПЕРЕДНИЙ СЛОЙ: экипированные части
        EquippedOverlay(equippedParts)
        // Lottie — только событийные анимации
        if (currentAction != null) {
            PetLottieView(visual, currentAction, Modifier.size((120 * visual.scale).dp))
        }
    }
}

/** Раскладка экипированных частей по позициям на питомце. */
@Composable
private fun BoxScope.EquippedOverlay(equipped: Set<String>) {
    @Composable
    fun slot(part: String, align: Alignment, size: Int, dx: Int = 0, dy: Int = 0) {
        if (equipped.contains(part)) {
            PartImage(
                partType = part, rarity = 1,
                modifier = Modifier.align(align).size(size.dp).offset(dx.dp, dy.dp)
            )
        }
    }
    slot("head", Alignment.TopCenter, 78, dy = -12)
    slot("eyes", Alignment.TopCenter, 56, dy = 30)
    slot("brain", Alignment.TopStart, 60, dx = 8, dy = 10)
    slot("heart", Alignment.CenterStart, 60, dx = 14)
    slot("body", Alignment.BottomCenter, 88, dy = 8)
    slot("limbs", Alignment.BottomStart, 66, dx = 6, dy = -6)
    slot("claws", Alignment.BottomEnd, 56, dx = -6, dy = -6)
    slot("tail", Alignment.CenterEnd, 66, dx = -4)
}

/** Индикаторы еды, энергии и слотов экипировки. */
@Composable
private fun EnergyAndSlotsRow(petEnergy: Int, petMaxEnergy: Int, petFood: Int, equippedParts: Set<String>, maxSlots: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Restaurant, "Еда", tint = if (petFood > 0) Color(0xFFFF9800) else Color(0xFFF44336))
        Text("$petFood 🍖", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp, end = 16.dp))
        Icon(Icons.Default.Bolt, "Энергия", tint = if (petEnergy > petMaxEnergy * 0.3f) Color(0xFF4CAF50) else Color(0xFFF44336))
        Text("$petEnergy / $petMaxEnergy ATP", fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
        Spacer(Modifier.width(24.dp))
        Row {
            repeat(maxSlots) { index ->
                Box(Modifier.size(24.dp).padding(2.dp).background(
                    color = if (index < equippedParts.size) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.3f),
                    shape = CircleShape))
            }
        }
    }
}

/** Кнопки действий: покормить, играть, квесты. */
@Composable
private fun ActionButtonsRow(petEnergy: Int, petMaxEnergy: Int, petFood: Int, viewModel: PetViewModel, navController: NavController) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        ActionButton(Icons.Default.Favorite, "Покормить", enabled = petFood > 0 && petEnergy < petMaxEnergy) { viewModel.feedPet() }
        ActionButton(Icons.Default.Games, "Играть", enabled = petEnergy > 10) { viewModel.playWithPet() }
        ActionButton(Icons.Default.CheckCircle, "Квесты") { navController.navigate(Screen.PetQuests.route) }
    }
}

/** Карточка инвентаря с превью экипированных частей. */
@Composable
private fun InventoryCard(equippedParts: Set<String>, maxSlots: Int, navController: NavController) {
    Card(
        Modifier.fillMaxWidth().clickable { navController.navigate(Screen.PetInventory.route) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("🎒 Экипировка: ${equippedParts.size}/$maxSlots", fontWeight = FontWeight.Medium)
            if (equippedParts.isNotEmpty()) {
                Row {
                    equippedParts.take(3).forEach { part ->
                        PartImage(part, 1, Modifier.size(28.dp).padding(horizontal = 2.dp))
                    }
                    if (equippedParts.size > 3) Text("+${equippedParts.size - 3}", fontSize = 12.sp)
                }
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, "Перейти в инвентарь")
        }
    }
}

/** Кнопки лаборатории и статистики (подключены). */
@Composable
private fun LabAndStatsButtons(navController: NavController) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { navController.navigate(Screen.PetLab.route) }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.Science, "Лаборатория", Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp)); Text("Лаборатория")
        }
        OutlinedButton(onClick = { navController.navigate(Screen.PetStatistics.route) }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.BarChart, "Статистика", Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp)); Text("Статистика")
        }
    }
}

/** Бейдж золотого скина. */
@Composable
private fun GoldenSkinBadge() {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD700).copy(alpha = 0.2f)), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("👑", fontSize = 20.sp)
            Text("Золотой скин активирован!", fontWeight = FontWeight.Bold, color = Color(0xFFB8860B), modifier = Modifier.padding(start = 8.dp))
        }
    }
}

/** Кнопка действия с подписью. */
@Composable
fun ActionButton(icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(56.dp)) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(28.dp))
        }
        Text(label, fontSize = 12.sp, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Действия питомца для событийных Lottie-анимаций. */
sealed class PetAction {
    object Feed : PetAction()
    object Play : PetAction()
    object Evolve : PetAction()
}