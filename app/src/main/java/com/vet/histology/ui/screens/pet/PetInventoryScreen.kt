package com.vet.histology.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import com.vet.histology.data.model.CraftConstants
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.viewmodel.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetInventoryScreen(
    navController: NavController
) {
    val context = LocalContext.current

    // === СОЗДАЁМ PetManager и PetViewModel ВРУЧНУЮ ===
    val petManager = remember { PetManager(context, VetApplication.gamePrefs) }
    val viewModel: PetViewModel = viewModel(
        factory = PetViewModel.Factory(petManager)
    )

    val inventory by viewModel.inventory.collectAsState()
    val equippedParts by viewModel.equippedParts.collectAsState()
    val maxSlots by viewModel.maxSlots.collectAsState()

    val categorizedInventory = inventory.entries.groupBy {
        getCategory(it.key)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🎒 Инвентарь",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ Экипировано: ${equippedParts.size}/$maxSlots",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Слотов: $maxSlots",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (equippedParts.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            equippedParts.take(8).forEach { partId ->
                                PartSlot(
                                    partId = partId,
                                    isEquipped = true,
                                    onUnequip = { viewModel.unequipPart(partId) }
                                )
                            }
                            if (equippedParts.size > 8) {
                                Text(
                                    text = "+${equippedParts.size - 8}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Нет экипированных частей",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (inventory.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📦",
                        fontSize = 64.sp
                    )
                    Text(
                        text = "Инвентарь пуст",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Создавай части тела в лаборатории!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorizedInventory.forEach { (category, items) ->
                        item {
                            Text(
                                text = category,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        items(items) { (partId, count) ->
                            InventoryItem(
                                partId = partId,
                                count = count,
                                isEquipped = equippedParts.contains(partId),
                                onEquip = { viewModel.equipPart(partId) },
                                onUnequip = { viewModel.unequipPart(partId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartSlot(
    partId: String,
    isEquipped: Boolean,
    onUnequip: () -> Unit
) {
    Card(
        modifier = Modifier
            .size(48.dp)
            .clickable { onUnequip() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = CraftConstants.RESULT_EMOJIS[partId] ?: "🧩",
                fontSize = 24.sp
            )
        }
    }
}

@Composable
fun InventoryItem(
    partId: String,
    count: Int,
    isEquipped: Boolean,
    onEquip: () -> Unit,
    onUnequip: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isEquipped)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = CraftConstants.RESULT_EMOJIS[partId] ?: "🧩",
                    fontSize = 28.sp
                )

                Column {
                    Text(
                        text = CraftConstants.RESULT_NAMES[partId] ?: partId,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "x$count",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEquipped) {
                    OutlinedButton(
                        onClick = onUnequip,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Снять", fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = onEquip,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Надеть", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

fun getCategory(partId: String): String {
    return when (partId) {
        in listOf("eye", "eyes", "brain") -> "👁️ Голова"
        in listOf("heart", "blood_vessel") -> "❤️ Внутренние органы"
        in listOf("skin", "clawed_paw", "claws") -> "🧴 Покровы"
        in listOf("limb", "leg", "arm") -> "🦵 Конечности"
        in listOf("wings", "wing") -> "🦋 Крылья"
        in listOf("tail", "head", "body", "full_organism") -> "🧬 Целое"
        else -> "📦 Другое"
    }
}