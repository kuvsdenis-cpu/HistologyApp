package com.vet.histology.quest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.quest.model.QuestCharacter
import com.vet.histology.quest.viewmodel.QuestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestCharacterScreen(navController: NavController, vm: QuestViewModel = viewModel()) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Выбор героя") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            Card(
                onClick = { vm.newGame(QuestCharacter.MIRA); navController.navigate("quest_game") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("🌸 Мира", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Студентка 2 курса. Вдумчивая, замечает детали.")
                    Text("Бонус: подсказка питомца бесплатна 1 раз в сцену",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(
                onClick = { vm.newGame(QuestCharacter.MARK); navController.navigate("quest_game") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("⚡ Марк", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Практикующий ветврач. Действует первым.")
                    Text("Бонус: дополнительный выбор в критических сценах",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(
                onClick = { vm.newGame(QuestCharacter.ASYA); navController.navigate("quest_game") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("🔍 Ася", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Внучка профессора Селиванова. Знает лабораторию.")
                    Text("Бонус: старт с 5 элементами, чаще видит тайники",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
