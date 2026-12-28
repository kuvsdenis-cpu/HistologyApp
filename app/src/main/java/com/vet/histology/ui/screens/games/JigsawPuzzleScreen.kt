package com.vet.histology.ui.screens.games

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import com.vet.histology.data.repository.CloudContentRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JigsawPuzzleScreen(navController: NavController) {
    val context = LocalContext.current
    val petManager = VetApplication.petManager

    var gridSize by remember { mutableIntStateOf(4) }
    var currentImageFile by remember { mutableStateOf("") }
    var pieces by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    var positions by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedPiece by remember { mutableIntStateOf(-1) }
    var showDialog by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }

    fun loadNewPuzzle(grid: Int) {
        try {
            val files = context.assets.list("images")
                ?.filter { it.endsWith(".jpg") || it.endsWith(".png") }
                ?.toList() ?: emptyList()
            if (files.isEmpty()) return

            val file = files.random()
            currentImageFile = file
            val localFile = com.vet.histology.data.repository.CloudContentRepository.localFile(context, "images/$file")
                val stream = if (localFile != null) {
                    localFile.inputStream()
                } else {
                    context.assets.open("images/$file")
                }
            val bmp = BitmapFactory.decodeStream(stream)
            stream.close()

            val side = min(bmp.width, bmp.height)
            val x = (bmp.width - side) / 2
            val y = (bmp.height - side) / 2
            val square = android.graphics.Bitmap.createBitmap(bmp, x, y, side, side)

            val fragSize = side / grid
            val frags = mutableListOf<android.graphics.Bitmap>()
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val frag = android.graphics.Bitmap.createBitmap(
                        square, c * fragSize, r * fragSize, fragSize, fragSize
                    )
                    frags.add(frag)
                }
            }
            pieces = frags
            val shuffled = (0 until frags.size).shuffled()
            // Проверяем, что не решено сразу
            if (shuffled.withIndex().all { (i, v) -> i == v }) {
                positions = shuffled.reversed()
            } else {
                positions = shuffled
            }
            selectedPiece = -1
            moves = 0
        } catch (e: Exception) {
            android.util.Log.e("JigsawPuzzle", "Error loading puzzle", e)
        }
    }

    LaunchedEffect(Unit) {
        if (pieces.isEmpty()) loadNewPuzzle(gridSize)
    }

    LaunchedEffect(gridSize) {
        loadNewPuzzle(gridSize)
    }

    val isSolved = positions.isNotEmpty() && positions.withIndex().all { (i, v) -> i == v }

    LaunchedEffect(isSolved) {
        if (isSolved && pieces.isNotEmpty()) {
            showDialog = true
            val expReward = when (gridSize) {
                4 -> 50
                5 -> 100
                6 -> 150
                else -> 30
            }
            petManager.addPetExp(expReward)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(2)
            petManager.addPetEnergy(10)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Классический пазл") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { loadNewPuzzle(gridSize) }) {
                        Icon(Icons.Default.Refresh, "Новый пазл")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Слайд: ${currentImageFile.substringBeforeLast(".")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "Размер: ${gridSize}×${gridSize}",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = "Ходов: $moves",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(4 to "Лёгкий", 5 to "Средний", 6 to "Сложный").forEach { (size, label) ->
                    androidx.compose.material3.FilterChip(
                        selected = gridSize == size,
                        onClick = { gridSize = size },
                        label = { Text("$size×$size", style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(4.dp)
            ) {
                if (pieces.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridSize),
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = false,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        itemsIndexed(positions) { index, fragmentId ->
                            val isSelected = selectedPiece == index
                            val isCorrect = index == fragmentId
                            
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (isCorrect && !isSolved) 2.dp else 0.dp,
                                        color = if (isCorrect && !isSolved) Color(0xFF4CAF50) else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable(enabled = !isSolved) {
                                        if (selectedPiece == -1) {
                                            selectedPiece = index
                                        } else if (selectedPiece == index) {
                                            selectedPiece = -1
                                        } else {
                                            val newPos = positions.toMutableList()
                                            val temp = newPos[selectedPiece]
                                            newPos[selectedPiece] = newPos[index]
                                            newPos[index] = temp
                                            positions = newPos
                                            selectedPiece = -1
                                            moves++
                                        }
                                    }
                            ) {
                                Image(
                                    bitmap = pieces[fragmentId].asImageBitmap(),
                                    contentDescription = "Фрагмент ${fragmentId + 1}",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Как играть:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("1. Тапни на первый фрагмент (подсветится)", style = MaterialTheme.typography.bodySmall)
                    Text("2. Тапни на второй, чтобы поменять их местами", style = MaterialTheme.typography.bodySmall)
                    Text("3. Зелёная рамка = фрагмент на своём месте", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4CAF50))
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = {
                    Text("🎉 Пазл собран!", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                },
                text = {
                    Column {
                        Text("Отличная работа!")
                        Spacer(Modifier.height(8.dp))
                        Text("Размер: ${gridSize}×${gridSize}")
                        Text("Ходов: $moves")
                        Spacer(Modifier.height(8.dp))
                        val expReward = when (gridSize) {
                            4 -> 50
                            5 -> 100
                            6 -> 150
                            else -> 30
                        }
                        Text(
                            "Награда: +$expReward опыта, +2 🍖, +10 ATP",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        showDialog = false
                        loadNewPuzzle(gridSize)
                    }) {
                        Text("Ещё раз")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Выйти")
                    }
                }
            )
        }
    }
}
