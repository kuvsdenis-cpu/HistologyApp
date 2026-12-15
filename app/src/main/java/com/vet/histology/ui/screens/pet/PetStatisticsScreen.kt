package com.vet.histology.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication

/**
 * Статистика: питомец, обучение, алхимия — реальные данные из GamePreferences.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetStatisticsScreen(navController: NavController) {
    val petManager = remember { VetApplication.petManager }
    val gamePrefs = remember { VetApplication.gamePrefs }

    val stage by petManager.getPetStage().collectAsState(initial = 1)
    val exp by petManager.getPetExp().collectAsState(initial = 0)
    val food by petManager.getPetFood().collectAsState(initial = 0)
    val energy by petManager.getPetEnergy().collectAsState(initial = 100)
    val equipped by petManager.getEquippedParts().collectAsState(initial = emptySet())
    val viewed by gamePrefs.getGameViewedSlides().collectAsState(initial = emptySet())
    val discovered by gamePrefs.getDiscoveredRecipes().collectAsState(initial = emptySet())
    val crafts by gamePrefs.getTotalCrafts().collectAsState(initial = 0)
    val failed by gamePrefs.getTotalFailedCrafts().collectAsState(initial = 0)
    val organisms by gamePrefs.getCreatedOrganisms().collectAsState(initial = 0)
    val streak by gamePrefs.getStreakCount().collectAsState(initial = 0)
    val wisdom by gamePrefs.getWisdomQuestionsAnswered().collectAsState(initial = 0)

    val allRecipes = remember { petManager.getAllRecipesPublic() }
    val deadEndsFound = discovered.count { id -> allRecipes.find { it.id == id }?.isDeadEnd == true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📊 Статистика") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("🐾 Питомец") {
                StatRow("Стадия", "${petManager.getStageEmoji(stage)} ${petManager.getStageName(stage)}")
                StatRow("Опыт", "$exp XP")
                StatRow("Еда / энергия", "$food 🍖 / $energy ⚡")
                StatRow("Экипировано частей", "${equipped.size}")
                StatRow("Создано организмов", "$organisms")
            }
            StatCard("📚 Обучение") {
                StatRow("Просмотрено слайдов", "${viewed.size} / 86")
                StatRow("Стрик дней", "$streak")
                StatRow("Вопросов мудрости", "$wisdom")
            }
            StatCard("⚗️ Алхимия") {
                StatRow("Открыто рецептов", "${discovered.size} / ${allRecipes.size}")
                StatRow("Из них пустышек-патологий", "$deadEndsFound")
                StatRow("Успешных крафтов", "$crafts")
                StatRow("Неудачных проб", "$failed")
            }
        }
    }
}

@Composable
private fun StatCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            content()
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}