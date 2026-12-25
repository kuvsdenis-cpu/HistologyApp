package com.vet.histology.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ============================== МОДЕЛИ ==============================

private enum class Biome(val title: String, val topColor: Color, val bottomColor: Color, val fiberColor: Color) {
    CYTOPLASM("Цитоплазма", Color(0xFFEDE7F6), Color(0xFFD1C4E9), Color(0xFFB39DDB)),
    BLOOD("Кровь", Color(0xFFFFEBEE), Color(0xFFFFCDD2), Color(0xFFEF9A9A)),
    LYMPH("Лимфа", Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFFA5D6A7)),
    NERVOUS("Нервная ткань", Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color(0xFF90CAF9))
}

private enum class EnemyType(val emoji: String) {
    LYSOSOME("🔴"),       // летит прямо
    VIRUS("🟣"),          // зигзаг
    ANTIBODY("🟡"),       // самонаводящееся
    MACROPHAGE("🟤")      // большое, медленное
}

private enum class BonusType(val emoji: String) {
    ATP("⚡"),            // +очки
    MITOCHONDRIA("🟢"),  // неуязвимость 5 сек
    RIBOSOME("🔵"),      // щит на 1 удар
    MAGNET("🧲")          // магнит АТФ 10 сек
}

private data class GameObject(
    var x: Float,
    var y: Float,
    val type: Int,         // 0-3 враги, 4-7 бонусы
    val subtype: Int = 0,  // для зигзага: фаза
    var speed: Float = 0.012f,
    var amplitude: Float = 0f,  // для зигзага
    var homing: Boolean = false // для самонаводящихся
)

// ============================== ЭКРАН ==============================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunnerScreen(navController: NavController) {
    val petManager = VetApplication.petManager

    var objects by remember { mutableStateOf<List<GameObject>>(emptyList()) }
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var atpCollected by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var shieldHits by remember { mutableIntStateOf(0) }       // рибосомный щит
    var invulnFrames by remember { mutableIntStateOf(0) }    // митохондриальная неуязвимость
    var magnetFrames by remember { mutableIntStateOf(0) }    // магнит
    var isRunning by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var frameCount by remember { mutableIntStateOf(0) }
    var difficulty by remember { mutableIntStateOf(1) }
    var biomeIndex by remember { mutableIntStateOf(0) }
    var particles by remember { mutableStateOf<List<Triple<Float, Float, Color>>>(emptyList()) }

    val currentBiome = Biome.values()[biomeIndex % Biome.values().size]

    // ============================== ИГРОВОЙ ЦИКЛ ==============================
    LaunchedEffect(isRunning) {
        while (isRunning && !gameOver) {
            delay(16) // ~60 FPS
            frameCount++

            // Увеличение сложности каждые 30 секунд (1800 кадров)
            difficulty = 1 + (frameCount / 1800)
            // Смена биома каждые 500 очков
            biomeIndex = score / 500

            // Скорость растёт со сложностью
            val baseSpeed = 0.010f + difficulty * 0.003f

            // Двигаем объекты
            objects = objects.map { obj ->
                val newObj = obj.copy()
                newObj.y += newObj.speed + baseSpeed * 0.5f

                // Зигзаг для вирусов
                if (obj.type == 1) {
                    newObj.amplitude += 0.15f
                    newObj.x += sin(newObj.amplitude) * 0.02f
                }

                // Самонаведение для антител
                if (obj.type == 2 && obj.homing) {
                    val dx = playerX - newObj.x
                    newObj.x += dx * 0.03f
                }

                // Магнит притягивает АТФ
                if (magnetFrames > 0 && obj.type == 4) {
                    val dx = playerX - newObj.x
                    val dy = 0.85f - newObj.y
                    newObj.x += dx * 0.05f
                    newObj.y += dy * 0.05f
                }

                newObj
            }.filter { it.y < 1.1f && it.y > -0.1f }

            // Спавн врагов
            val enemyChance = 0.02f + difficulty * 0.008f
            if (Math.random() < enemyChance) {
                val type = when {
                    difficulty >= 4 && Math.random() < 0.15 -> 3 // макрофаг
                    difficulty >= 3 && Math.random() < 0.20 -> 2 // антитело
                    difficulty >= 2 && Math.random() < 0.25 -> 1 // вирус
                    else -> 0 // лизосома
                }
                objects = objects + GameObject(
                    x = Math.random().toFloat() * 0.8f + 0.1f,
                    y = -0.05f,
                    type = type,
                    speed = when (type) {
                        3 -> baseSpeed * 0.6f // макрофаг медленный
                        2 -> baseSpeed * 1.1f // антитело быстрее
                        else -> baseSpeed
                    },
                    homing = type == 2
                )
            }

            // Спавн бонусов
            val bonusChance = 0.015f - difficulty * 0.001f
            if (Math.random() < bonusChance.coerceAtLeast(0.008f)) {
                val bonusType = when {
                    Math.random() < 0.50 -> 4 // АТФ
                    Math.random() < 0.20 -> 5 // Митохондрия
                    Math.random() < 0.20 -> 6 // Рибосома
                    else -> 7 // Магнит
                }
                objects = objects + GameObject(
                    x = Math.random().toFloat() * 0.8f + 0.1f,
                    y = -0.05f,
                    type = bonusType,
                    speed = baseSpeed * 0.8f
                )
            }

            // Коллизии
            val playerRect = Rect(
                left = playerX - 0.04f,
                top = 0.81f,
                right = playerX + 0.04f,
                bottom = 0.89f
            )

            val newParticles = mutableListOf<Triple<Float, Float, Color>>()

            objects = objects.filter { obj ->
                val objRect = Rect(
                    left = obj.x - 0.03f,
                    top = obj.y - 0.03f,
                    right = obj.x + 0.03f,
                    bottom = obj.y + 0.03f
                )

                if (playerRect.overlaps(objRect)) {
                    when (obj.type) {
                        in 0..3 -> { // Враги
                            if (invulnFrames > 0) {
                                newParticles.add(Triple(obj.x, obj.y, Color(0xFF00BCD4)))
                                false
                            } else if (shieldHits > 0) {
                                shieldHits--
                                newParticles.add(Triple(obj.x, obj.y, Color(0xFF2196F3)))
                                false
                            } else {
                                gameOver = true
                                isRunning = false
                                false
                            }
                        }
                        4 -> { // АТФ
                            atpCollected++
                            combo++
                            if (combo > maxCombo) maxCombo = combo
                            val comboMultiplier = 1 + (combo / 5)
                            score += 10 * comboMultiplier
                            newParticles.add(Triple(obj.x, obj.y, Color(0xFFFFC107)))
                            false
                        }
                        5 -> { // Митохондрия
                            invulnFrames = 300 // 5 секунд
                            newParticles.add(Triple(obj.x, obj.y, Color(0xFF4CAF50)))
                            false
                        }
                        6 -> { // Рибосома
                            shieldHits++
                            newParticles.add(Triple(obj.x, obj.y, Color(0xFF2196F3)))
                            false
                        }
                        7 -> { // Магнит
                            magnetFrames = 600 // 10 секунд
                            newParticles.add(Triple(obj.x, obj.y, Color(0xFF9C27B0)))
                            false
                        }
                        else -> true
                    }
                } else {
                    true
                }
            }

            // Добавляем частицы
            if (newParticles.isNotEmpty()) {
                particles = particles + newParticles
            }

            // Устаревание частиц
            particles = particles.dropLast(maxOf(0, particles.size - 30))

            // Уменьшение таймеров
            if (invulnFrames > 0) invulnFrames--
            if (magnetFrames > 0) magnetFrames--

            // Сброс комбо если долго не собираем
            if (frameCount % 180 == 0 && combo > 0) {
                combo = 0
            }

            // Пассивные очки
            score += 1
        }
    }

    // ============================== НАГРАДА ==============================
    LaunchedEffect(gameOver) {
        if (gameOver) {
            val exp = score / 10 + atpCollected * 2 + maxCombo * 5
            petManager.addPetExp(exp)
            val timeSec = frameCount / 60
            VetApplication.gameStatsManager.recordRunnerGame(score, timeSec, atpCollected)
            if (timeSec >= 60) VetApplication.achievementManager.setProgress("rn_survivor", 1)
            if (atpCollected >= 50) VetApplication.achievementManager.setProgress("rn_collector", atpCollected)
            if (timeSec >= 180) VetApplication.achievementManager.setProgress("rn_marathon", 1)
            VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            petManager.addPetFood(atpCollected / 5 + 1)
            petManager.addPetEnergy(10)
        }
    }

    fun reset() {
        objects = emptyList()
        playerX = 0.5f
        score = 0
        atpCollected = 0
        combo = 0
        maxCombo = 0
        shieldHits = 0
        invulnFrames = 0
        magnetFrames = 0
        isRunning = false
        gameOver = false
        frameCount = 0
        difficulty = 1
        biomeIndex = 0
        particles = emptyList()
    }

    // ============================== UI ==============================
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🏃 Органелла-раннер", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            },
            actions = {
                IconButton(onClick = { if (!gameOver) isRunning = !isRunning }) {
                    Icon(
                        if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Пауза/Старт"
                    )
                }
                IconButton(onClick = { reset() }) {
                    Icon(Icons.Default.Refresh, "Перезапуск")
                }
            }
        )
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("🏆 $score", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("⚡ $atpCollected", color = Color(0xFFFFA000), fontSize = 14.sp)
                Text("🔥 x${1 + combo / 5}", color = Color(0xFFFF5722), fontSize = 14.sp)
                Text("📊 Ур.$difficulty", fontSize = 14.sp)
            }

            // Активные бонусы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                if (invulnFrames > 0) Text("🟢 ${invulnFrames / 60}с  ", fontSize = 12.sp)
                if (shieldHits > 0) Text("🔵 x$shieldHits  ", fontSize = 12.sp)
                if (magnetFrames > 0) Text("🧲 ${magnetFrames / 60}с  ", fontSize = 12.sp)
            }

            Spacer(Modifier.height(4.dp))

            // Игровое поле
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(currentBiome.topColor, currentBiome.bottomColor)
                        )
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val screenWidth = size.width
                            val deltaX = dragAmount.x / screenWidth
                            playerX = (playerX + deltaX).coerceIn(0.08f, 0.92f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Волокна фона
                    for (i in 0 until 5) {
                        val yy = size.height * (0.15f + i * 0.18f)
                        drawLine(
                            color = currentBiome.fiberColor.copy(alpha = 0.3f),
                            start = Offset(0f, yy),
                            end = Offset(size.width, yy + 15f),
                            strokeWidth = 4f
                        )
                    }

                    // Объекты
                    objects.forEach { obj ->
                        when (obj.type) {
                            0 -> drawLysosome(obj.x, obj.y)
                            1 -> drawVirus(obj.x, obj.y)
                            2 -> drawAntibody(obj.x, obj.y)
                            3 -> drawMacrophage(obj.x, obj.y)
                            4 -> drawATPBonus(obj.x, obj.y)
                            5 -> drawMitochondriaBonus(obj.x, obj.y)
                            6 -> drawRibosomeBonus(obj.x, obj.y)
                            7 -> drawMagnetBonus(obj.x, obj.y)
                        }
                    }

                    // Частицы
                    particles.forEach { (px, py, color) ->
                        drawCircle(
                            color = color.copy(alpha = 0.6f),
                            radius = 8f,
                            center = Offset(px * size.width, py * size.height)
                        )
                    }

                    // Игрок
                    drawPlayer(playerX, 0.85f, invulnFrames > 0, shieldHits > 0)
                }

                // Подсказка при старте
                if (!isRunning && !gameOver && frameCount == 0) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.9f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🏃 Органелла-раннер", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Ты — митохондрия! Веди пальцем влево-вправо.\n\n" +
                                "🔴 Лизосомы — летят прямо\n" +
                                "🟣 Вирусы — зигзагом (с уровня 2)\n" +
                                "🟡 Антитела — самонаводятся (с уровня 3)\n" +
                                "🟤 Макрофаги — большие и медленные (с уровня 4)\n\n" +
                                "⚡ АТФ — очки с комбо-множителем\n" +
                                "🟢 Митохондрия — неуязвимость 5 сек\n" +
                                "🔵 Рибосома — щит на 1 удар\n" +
                                "🧲 Магнит — притягивает АТФ 10 сек",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Нажми ▶ для старта", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Название биома
            Text(
                text = "📍 ${currentBiome.title} · Сложность: $difficulty",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Диалог game over
        if (gameOver) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("💀 Game Over!", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                text = {
                    Column {
                        Text("🏆 Очки: $score")
                        Text("⚡ АТФ собрано: $atpCollected")
                        Text("🔥 Макс. комбо: x${1 + maxCombo / 5}")
                        Text("📊 Уровень сложности: $difficulty")
                        Text("📍 Биом: ${Biome.values()[biomeIndex % Biome.values().size].name}")
                        Spacer(Modifier.height(8.dp))
                        val exp = score / 10 + atpCollected * 2 + maxCombo * 5
                        Text(
                            "Награда: +$exp XP, +${atpCollected / 5 + 1} 🍖, +10 ATP",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { reset() }) { Text("Ещё раз") }
                },
                dismissButton = {
                    TextButton(onClick = { navController.popBackStack() }) { Text("Выйти") }
                }
            )
        }
    }
}

// ============================== ОТРИСОВКА ==============================

private fun DrawScope.drawPlayer(x: Float, y: Float, invuln: Boolean, shield: Boolean) {
    val px = x * size.width
    val py = y * size.height

    // Аура неуязвимости
    if (invuln) {
        drawCircle(
            color = Color(0xFF4CAF50).copy(alpha = 0.25f),
            radius = 55f,
            center = Offset(px, py)
        )
        drawCircle(
            color = Color(0xFF4CAF50),
            radius = 55f,
            center = Offset(px, py),
            style = Stroke(width = 3f)
        )
    }

    // Щит рибосомы
    if (shield) {
        drawCircle(
            color = Color(0xFF2196F3).copy(alpha = 0.2f),
            radius = 48f,
            center = Offset(px, py)
        )
        drawCircle(
            color = Color(0xFF2196F3),
            radius = 48f,
            center = Offset(px, py),
            style = Stroke(width = 2f)
        )
    }

    // Тело митохондрии
    drawOval(
        color = Color(0xFF7B1FA2),
        topLeft = Offset(px - 40f, py - 25f),
        size = Size(80f, 50f)
    )
    drawOval(
        color = Color(0xFF9C27B0),
        topLeft = Offset(px - 35f, py - 20f),
        size = Size(70f, 40f)
    )

    // Кристы
    for (i in -1..1) {
        drawLine(
            color = Color(0xFF4A148C),
            start = Offset(px + i * 20f, py - 15f),
            end = Offset(px + i * 20f, py + 15f),
            strokeWidth = 4f
        )
    }
}

private fun DrawScope.drawLysosome(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFFD32F2F), 25f, Offset(px, py))
    drawCircle(Color(0xFFB71C1C), 15f, Offset(px, py))
    drawCircle(Color(0xFFFFCDD2), 6f, Offset(px - 8f, py - 8f))
}

private fun DrawScope.drawVirus(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFF7B1FA2), 22f, Offset(px, py))
    // Шипы
    for (i in 0 until 8) {
        val angle = i * 45 * Math.PI / 180
        val sx = px + cos(angle).toFloat() * 22f
        val sy = py + sin(angle).toFloat() * 22f
        drawLine(
            color = Color(0xFF9C27B0),
            start = Offset(px, py),
            end = Offset(sx, sy),
            strokeWidth = 3f
        )
        drawCircle(Color(0xFFCE93D8), 4f, Offset(sx, sy))
    }
}

private fun DrawScope.drawAntibody(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    // Y-образная форма
    drawLine(Color(0xFFF57F17), Offset(px, py + 15f), Offset(px, py), strokeWidth = 6f)
    drawLine(Color(0xFFF57F17), Offset(px, py), Offset(px - 12f, py - 15f), strokeWidth = 6f)
    drawLine(Color(0xFFF57F17), Offset(px, py), Offset(px + 12f, py - 15f), strokeWidth = 6f)
    drawCircle(Color(0xFFFFEB3B), 8f, Offset(px - 12f, py - 15f))
    drawCircle(Color(0xFFFFEB3B), 8f, Offset(px + 12f, py - 15f))
}

private fun DrawScope.drawMacrophage(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFF795548), 35f, Offset(px, py))
    drawCircle(Color(0xFF5D4037), 25f, Offset(px, py))
    // Псевдоподии
    for (i in 0 until 5) {
        val angle = i * 72 * Math.PI / 180
        val sx = px + cos(angle).toFloat() * 35f
        val sy = py + sin(angle).toFloat() * 35f
        drawCircle(Color(0xFF8D6E63), 8f, Offset(sx, sy))
    }
}

private fun DrawScope.drawATPBonus(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFFFFC107), 18f, Offset(px, py))
    drawCircle(Color(0xFFFFF176), 10f, Offset(px, py))
    drawCircle(Color(0xFFFFF9C4), 4f, Offset(px, py))
}

private fun DrawScope.drawMitochondriaBonus(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawOval(Color(0xFF4CAF50), Offset(px - 20f, py - 12f), Size(40f, 24f))
    drawOval(Color(0xFF66BB6A), Offset(px - 16f, py - 8f), Size(32f, 16f))
    drawLine(Color(0xFF2E7D32), Offset(px - 8f, py - 6f), Offset(px - 8f, py + 6f), strokeWidth = 2f)
    drawLine(Color(0xFF2E7D32), Offset(px + 8f, py - 6f), Offset(px + 8f, py + 6f), strokeWidth = 2f)
}

private fun DrawScope.drawRibosomeBonus(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFF2196F3), 16f, Offset(px, py))
    drawCircle(Color(0xFF64B5F6), 10f, Offset(px, py))
    drawCircle(Color(0xFFBBDEFB), 5f, Offset(px, py))
}

private fun DrawScope.drawMagnetBonus(x: Float, y: Float) {
    val px = x * size.width
    val py = y * size.height
    drawCircle(Color(0xFF9C27B0), 16f, Offset(px, py))
    // Подкова магнита
    drawArc(
        color = Color(0xFFE1BEE7),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(px - 10f, py - 10f),
        size = Size(20f, 20f),
        style = Stroke(width = 4f)
    )
}
