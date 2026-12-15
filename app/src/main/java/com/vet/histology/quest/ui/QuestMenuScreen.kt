package com.vet.histology.quest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.quest.viewmodel.QuestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestMenuScreen(navController: NavController, vm: QuestViewModel = viewModel()) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("📖 ГистоКвест", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            }
        )
    }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Тайны старой лаборатории",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Сезон 1", style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(28.dp))
            if (vm.saved != null) {
                Button(onClick = { vm.continueGame(); navController.navigate("quest_game") },
                    Modifier.fillMaxWidth()) { Text("▶ Продолжить") }
                Spacer(Modifier.height(10.dp))
            }
            Button(onClick = { navController.navigate("quest_character") },
                Modifier.fillMaxWidth()) { Text(if (vm.saved == null) "Начать путь" else "Новая игра") }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { navController.popBackStack() },
                Modifier.fillMaxWidth()) { Text("На главный экран") }
            if (vm.saved != null) {
                Spacer(Modifier.height(20.dp))
                Text("Концовок найдено: ${vm.saved?.endings?.size ?: 0}",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
