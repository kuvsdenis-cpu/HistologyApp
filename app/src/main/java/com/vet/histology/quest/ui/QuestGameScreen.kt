package com.vet.histology.quest.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.quest.model.QuestBranch
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.quest.model.QuestState
import com.vet.histology.quest.viewmodel.QuestViewModel
import com.vet.histology.data.repository.CloudContentRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestGameScreen(navController: NavController, vm: QuestViewModel = viewModel()) {
    val node by vm.node.collectAsState()
    val state by vm.state.collectAsState()
    val mirror by vm.mirror.collectAsState()
    val petName by vm.petName.collectAsState()
    val petEmoji by vm.petEmoji.collectAsState()

    LaunchedEffect(Unit) { vm.ensureStarted() }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("${state.branch.ruTitle()} · $petName $petEmoji", fontSize = 13.sp) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "В меню")
                }
            }
        )
    }) { pad ->
        val n = node
        if (n == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            StatsBar(state)
            Spacer(Modifier.height(12.dp))
            if (n.image.isNotEmpty()) {
                QuestImage(n.image)
                Spacer(Modifier.height(12.dp))
            }
            Text(n.text, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp)
            mirror?.let { m ->
                Spacer(Modifier.height(10.dp))
                Card(Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(m, Modifier.padding(12.dp), fontStyle = FontStyle.Italic,
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            n.choices.forEach { choice ->
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { vm.choose(choice) },
                    enabled = vm.isAvailable(choice),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(choice.text, Modifier.padding(vertical = 4.dp)) }
                val lockedByAtlas = !vm.isAvailable(choice) &&
                        (choice.atlasSlide != null || choice.atlasSection != null)
                if (lockedByAtlas) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            choice.atlasSlide?.let { navController.navigate(Screen.SlideDetail.passId(it)) }
                                ?: choice.atlasSection?.let { navController.navigate(Screen.SubsectionList.passSectionId(it)) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("🔬 Замок профессора: посмотри препарат в атласе") }
                }
            }
            if (n.ending != null) {
                Spacer(Modifier.height(16.dp))
                Card(Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(n.ending.ruEnding(), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        if (vm.hasNextChapter) {
                            Button(onClick = { vm.goNextChapter() }) { Text("➡ Следующая глава") }
                            Spacer(Modifier.height(8.dp))
                        }
                        OutlinedButton(onClick = {
                            navController.navigate("quest_menu") {
                                popUpTo("quest_menu") { inclusive = true }
                            }
                        }) { Text("В меню квеста") }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatsBar(state: QuestState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatChip("⏱ ${state.time}")
        StatChip("🧠 ${state.knowledge}")
        StatChip("🐾 ${state.petStamina}")
        StatChip("⚗ ${state.elements.size}")
    }
}

@Composable
private fun StatChip(text: String) {
    Surface(shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun QuestImage(name: String) {
    val context = LocalContext.current
    val bitmap = remember(name) {
        runCatching {
            val localFile = com.vet.histology.data.repository.CloudContentRepository.localFile(context, "images/quest/$name.webp")
                val bitmap = if (localFile != null) {
                    BitmapFactory.decodeFile(localFile.absolutePath)
                } else {
                    context.assets.open("images/quest/$name.webp").use { BitmapFactory.decodeStream(it) }
                }
                bitmap
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap = bitmap.asImageBitmap(), contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop)
    } else {
        Box(Modifier.fillMaxWidth().height(220.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center) {
            Text("🖼 $name", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun QuestBranch.ruTitle() = when (this) {
    QuestBranch.SCHOLAR -> "🔬 Путь Исследователя"
    QuestBranch.SHADOW -> "🌑 Путь Тени"
    QuestBranch.HEART -> "🤝 Путь Сердца"
    QuestBranch.ALCHEMIST -> "⚗ Путь Алхимика"
    QuestBranch.UNKNOWN -> "📖 ГистоКвест"
}

private fun String.ruEnding() = when (this) {
    "prologue_complete" -> "🏁 Концовка: Путь начинается"
    "under_surveillance" -> "👁 Концовка: Под надзором"
    else -> "🏁 Глава завершена"
}
