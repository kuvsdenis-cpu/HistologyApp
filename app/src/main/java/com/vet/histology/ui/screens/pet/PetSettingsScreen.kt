package com.vet.histology.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Настройки питомца: имя, время напоминания, сброс игры, о приложении.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSettingsScreen(navController: NavController) {
    val petManager = remember { VetApplication.petManager }
    val gamePrefs = remember { VetApplication.gamePrefs }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var notifTime by remember { mutableStateOf("09:00") }
    var showResetDialog by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        name = petManager.getPetName().first()
        notifTime = gamePrefs.getNotificationTime().first()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("⚙️ Настройки") },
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
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Имя питомца") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notifTime, onValueChange = { notifTime = it },
                label = { Text("Время напоминания (ЧЧ:ММ)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                scope.launch {
                    petManager.setPetName(name.trim().ifEmpty { "Клеточка" })
                    gamePrefs.setNotificationTime(notifTime.trim().ifEmpty { "09:00" })
                    snackbar.showSnackbar("✅ Сохранено")
                }
            }) { Text("Сохранить") }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("🔄 Сбросить игру") }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                "HistoPet · алхимия гистологии\nИерархия: блоки → клетки → ткани → органы → организм",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сбросить игру?") },
            text = { Text("Весь прогресс питомца, Книга открытий и экипировка будут удалены. Действие необратимо.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    scope.launch {
                        petManager.resetGame()
                        snackbar.showSnackbar("🔄 Игра сброшена")
                    }
                }) { Text("Сбросить") }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Отмена") } }
        )
    }
}