package com.vet.histology.ui.screens.games

import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.VetApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ==================== ТИПЫ ====================

private enum class ObjType { ATP, MITO, NUCLEUS, RIBO, HARMFUL, SHIELD, MAGNET }

private data class FallingObj(
    val type: ObjType,
    var x: Float,
    var y: Float,
    val speed: Float,
    var angle: Float = 0f,
    var alive: Boolean = true
)

private data class Particle(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    var life: Int, val maxLife: Int,
    val color: Color, val size: Float
)

private data class Popup(
    val text: String, var x: Float, var y: Float,
    var life: Int, val color: Color
)

private val BIOMES = listOf(
    Triple("Цитоплазма", Color(0xFFE8E0F0), Color(0xFFC9B8E8)),
    Triple("Митохондриальная зона", Color(0xFF2A1B3D), Color(0xFF44318D)),
    Triple("Ядерный лабиринт", Color(0xFF1B2A4A), Color(0xFF2E4A7A)),
    Triple("Плазматическая мембрана", Color(0xFF0F2E2E), Color(0xFF1F5A5A))
)

// ==================== ЭКРАН ====================

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun RunnerScreen(navController: NavController) {
    val petManager = VetApplication.petManager
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    var objects by remember { mutableStateOf(listOf<FallingObj>()) }
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var atpCollected by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var maxCombo by remember { mutableIntStateOf(1) }
    var shieldHits by remember { mutableIntStateOf(0) }
    var invulnFrames by remember { mutableIntStateOf(0) }
    var magnetFrames by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(true) }
    var gameOver by remember { mutableStateOf(false) }
    var frameCount by remember { mutableIntStateOf(0) }
    var difficulty by remember { mutableFloatStateOf(1f) }
    var biomeIndex by remember { mutableIntStateOf(0) }
    var particles by remember { mutableStateOf(listOf<Particle>()) }
    var popups by remember { mutableStateOf(listOf<Popup>()) }
    var spawnTimer by remember { mutableIntStateOf(0) }
    var rewardDone by remember { mutableStateOf(false) }
    var frameTime by remember { mutableFloatStateOf(0f) }

    val level = 1 + frameCount / 1200

    // ===== ИГРОВОЙ ЦИКЛ =====
    LaunchedEffect(isRunning, gameOver) {
        while (isRunning && !gameOver) {
            delay(16)
            frameCount++
            frameTime += 0.05f
            difficulty = 1f + frameCount / 1800f
            biomeIndex = (frameCount / 2400) % BIOMES.size
            if (invulnFrames > 0) invulnFrames--
            if (magnetFrames > 0) magnetFrames--

            // спавн
            spawnTimer--
            if (spawnTimer <= 0) {
                spawnTimer = (34 - (difficulty * 4).toInt()).coerceAtLeast(14)
                objects = objects + makeObj(difficulty)
            }

            // движение + столкновения
            val playerY = 0.86f
            val hitR = 0.075f
            val newParts = particles.toMutableList()
            val newPops = popups.toMutableList()
            var lost = false

            objects = objects.mapNotNull { o ->
                if (!o.alive) return@mapNotNull null
                var ox = o.x
                if (magnetFrames > 0 && o.type != ObjType.HARMFUL) {
                    ox += (playerX - ox) * 0.06f
                }
                val ny = o.y + o.speed
                val hit = abs(ny - playerY) < 0.06f && abs(ox - playerX) < hitR
                when {
                    hit && o.type == ObjType.HARMFUL -> {
                        if (invulnFrames == 0) {
                            if (shieldHits > 0) {
                                shieldHits--
                                invulnFrames = 70
                                burst(newParts, ox, ny, Color(0xFF4FC3F7))
                                newPops += Popup("ЩИТ!", ox, ny, 45, Color(0xFF4FC3F7))
                            } else {
                                lost = true
                            }
                        }
                        null
                    }
                    hit -> {
                        val pts = when (o.type) {
                            ObjType.ATP -> { atpCollected++; combo++; 5 }
                            ObjType.MITO -> { combo++; 10 }
                            ObjType.NUCLEUS -> { combo++; 25 }
                            ObjType.RIBO -> { combo++; 2 }
                            ObjType.SHIELD -> { shieldHits = 2; 0 }
                            ObjType.MAGNET -> { magnetFrames = 360; 0 }
                            ObjType.HARMFUL -> 0
                        }
                        if (pts > 0) {
                            score += pts * combo
                            newPops += Popup("+$pts", ox, ny, 40, Color(0xFFFFD54F))
                            burst(newParts, ox, ny, colorFor(o.type))
                        }
                        if (o.type == ObjType.SHIELD) newPops += Popup("🛡 x2", ox, ny, 45, Color(0xFF4FC3F7))
                        if (o.type == ObjType.MAGNET) newPops += Popup("🧲", ox, ny, 45, Color(0xFF66BB6A))
                        maxCombo = maxOf(maxCombo, combo)
                        null
                    }
                    ny > 1.08f -> {
                        if (o.type != ObjType.HARMFUL && o.type != ObjType.SHIELD && o.type != ObjType.MAGNET)
                            combo = 1
                        null
                    }
                    else -> o.copy(x = ox, y = ny, angle = o.angle + 3f)
                }
            }

            if (lost) gameOver = true

            particles = newParts.mapNotNull { p ->
                val nl = p.life - 1
                if (nl <= 0) null
                else p.copy(x = p.x + p.vx, y = p.y + p.vy, vy = p.vy + 0.0012f, life = nl)
            }
            popups = newPops.mapNotNull { if (it.life <= 0) null else it.copy(y = it.y - 0.008f, life = it.life - 1) }
        }

        if (gameOver && !rewardDone) {
            rewardDone = true
            val exp = score / 2 + atpCollected * 2
            val timeSec = frameCount / 60
            scope.launch {
                petManager.addPetExp(exp)
                if (atpCollected > 0) petManager.addPetEnergy(minOf(30, atpCollected))
                VetApplication.gameStatsManager.recordRunnerGame(score, timeSec, atpCollected)
                if (timeSec >= 60) VetApplication.achievementManager.setProgress("rn_survivor", 1)
                if (atpCollected >= 50) VetApplication.achievementManager.incrementProgress("rn_collector", atpCollected)
                if (timeSec >= 180) VetApplication.achievementManager.setProgress("rn_marathon", 1)
                VetApplication.achievementManager.incrementProgress("gn_gamer", 1)
            }
        }
    }

    fun restart() {
        objects = emptyList(); particles = emptyList(); popups = emptyList()
        score = 0; atpCollected = 0; combo = 1; maxCombo = 1
        shieldHits = 0; invulnFrames = 0; magnetFrames = 0
        frameCount = 0; difficulty = 1f; spawnTimer = 20
        playerX = 0.5f; gameOver = false; isRunning = true; rewardDone = false
        frameTime = 0f
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("🏃 Органелла-раннер", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            },
            actions = {
                IconButton(onClick = { if (!gameOver) isRunning = !isRunning }) {
                    Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, "Пауза")
                }
                IconButton(onClick = { restart() }) {
                    Icon(Icons.Default.Refresh, "Заново")
                }
            }
        )
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudChip("🏆", "$score", Color(0xFFFFC107))
                HudChip("⚡", "$atpCollected", Color(0xFFFFEB3B))
                HudChip("🔥", "x$combo", Color(0xFFFF5722))
                HudChip("📊", "Ур.$level", Color(0xFF4FC3F7))
            }

            val (bName, bTop, bBot) = BIOMES[biomeIndex]
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Canvas(
                    Modifier.fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { off ->
                                playerX = (off.x / size.width).coerceIn(0.08f, 0.92f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                playerX = (change.position.x / size.width).coerceIn(0.08f, 0.92f)
                            }
                        }
                ) {
                    val w = size.width; val h = size.height
                    val shake = if (invulnFrames in 1..10) Random.nextFloat() * 6f - 3f else 0f
                    translate(shake, shake) {

                        drawRect(brush = Brush.verticalGradient(listOf(bTop, bBot)))

                        val scroll = (frameCount * 1.2f) % (h / 5f)
                        for (i in 0..6) {
                            val ly = i * (h / 5f) + scroll - h / 5f
                            drawLine(
                                color = Color.White.copy(alpha = 0.10f),
                                start = Offset(0f, ly),
                                end = Offset(w, ly + sin(ly * 0.02f) * 8f),
                                strokeWidth = 2f
                            )
                        }

                        for (i in 0..10) {
                            val bx = ((i * 137.5f + frameCount * (0.3f + i % 3 * 0.15f)) % w)
                            val by = (h - (i * 91f + frameCount * (0.6f + i % 4 * 0.2f)) % h)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.07f),
                                radius = 6f + i % 4 * 4f,
                                center = Offset(bx, by)
                            )
                        }

                        objects.forEach { o ->
                            val cx = o.x * w; val cy = o.y * h
                            when (o.type) {
                                ObjType.ATP -> drawAtp(cx, cy, 16f, o.angle)
                                ObjType.MITO -> drawMito(cx, cy, 22f, o.angle)
                                ObjType.NUCLEUS -> drawNucleus(cx, cy, 26f)
                                ObjType.RIBO -> drawRibosome(cx, cy, 8f)
                                ObjType.HARMFUL -> drawHarmful(cx, cy, 18f, o.angle)
                                ObjType.SHIELD -> drawShield(cx, cy, 18f)
                                ObjType.MAGNET -> drawMagnet(cx, cy, 16f)
                            }
                        }

                        particles.forEach { p ->
                            drawCircle(
                                color = p.color.copy(alpha = p.life.toFloat() / p.maxLife),
                                radius = p.size * (p.life.toFloat() / p.maxLife),
                                center = Offset(p.x * w, p.y * h)
                            )
                        }

                        drawPlayerCell(w * playerX, h * 0.86f, minOf(w, h) * 0.06f, shieldHits, magnetFrames, frameTime)

                        
                    }
                }

                if (!isRunning && !gameOver) {
                    OverlayBox("⏸ Пауза", "Веди клетку пальцем")
                }
                if (gameOver) {
                    OverlayBox(
                        "💥 Клетка повреждена!",
                        "Счёт: $score · АТФ: $atpCollected · Комбо: x$maxCombo"
                    ) {
                        Button(onClick = { restart() }) { Text("🔄 Ещё раз") }
                        Spacer(Modifier.width(10.dp))
                        OutlinedButton(onClick = { navController.popBackStack() }) { Text("В меню") }
                    }
                }
            }

            Text(
                "📍 $bName · Сложность: ${"%.1f".format(difficulty)}",
                Modifier.fillMaxWidth().padding(8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==================== ГЕНЕРАЦИЯ ОБЪЕКТОВ ====================

private fun makeObj(diff: Float): FallingObj {
    val r = Random.nextFloat()
    val type = when {
        r < 0.38 -> ObjType.ATP
        r < 0.58 -> ObjType.HARMFUL
        r < 0.72 -> ObjType.MITO
        r < 0.86 -> ObjType.RIBO
        r < 0.90 -> ObjType.NUCLEUS
        r < 0.95 -> ObjType.SHIELD
        else -> ObjType.MAGNET
    }
    return FallingObj(
        type = type,
        x = 0.1f + Random.nextFloat() * 0.8f,
        y = -0.08f,
        speed = (0.0045f + Random.nextFloat() * 0.003f) * diff
    )
}

private fun colorFor(t: ObjType): Color = when (t) {
    ObjType.ATP -> Color(0xFFFFD54F)
    ObjType.MITO -> Color(0xFFCE93D8)
    ObjType.NUCLEUS -> Color(0xFF64B5F6)
    ObjType.RIBO -> Color(0xFFA1887F)
    ObjType.HARMFUL -> Color(0xFFEF5350)
    ObjType.SHIELD -> Color(0xFF4FC3F7)
    ObjType.MAGNET -> Color(0xFF66BB6A)
}

private fun burst(list: MutableList<Particle>, x: Float, y: Float, c: Color) {
    for (i in 0 until 10) {
        val a = Random.nextFloat() * 2f * PI.toFloat()
        val sp = 0.004f + Random.nextFloat() * 0.01f
        list += Particle(x, y, cos(a) * sp, sin(a) * sp - 0.004f,
            30 + Random.nextInt(20), 50, c, 4f + Random.nextFloat() * 5f)
    }
}

// ==================== РИСОВАНИЕ ОБЪЕКТОВ ====================

private fun DrawScope.drawGlow(cx: Float, cy: Float, r: Float, c: Color) {
    drawCircle(c.copy(alpha = 0.18f), r * 2.1f, Offset(cx, cy))
    drawCircle(c.copy(alpha = 0.30f), r * 1.5f, Offset(cx, cy))
}

private fun DrawScope.drawAtp(cx: Float, cy: Float, r: Float, angle: Float) {
    drawGlow(cx, cy, r, Color(0xFFFFD54F))
    rotate(angle, Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF176), Color(0xFFFFB300)),
                center = Offset(cx - r * 0.3f, cy - r * 0.3f),
                radius = r * 1.6f
            ),
            radius = r, center = Offset(cx, cy)
        )
        drawCircle(Color(0xFFFF8F00), r, Offset(cx, cy), style = Stroke(2.5f))
        drawCircle(Color.White.copy(alpha = 0.85f), r * 0.22f, Offset(cx - r * 0.35f, cy - r * 0.35f))
        drawCircle(Color(0xFFE65100), r * 0.35f, Offset(cx, cy), style = Stroke(2f))
    }
}

private fun DrawScope.drawMito(cx: Float, cy: Float, r: Float, angle: Float) {
    drawGlow(cx, cy, r, Color(0xFFBA68C8))
    rotate(angle * 0.5f, Offset(cx, cy)) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A))),
            topLeft = Offset(cx - r, cy - r * 0.55f),
            size = Size(r * 2f, r * 1.1f),
            cornerRadius = CornerRadius(r * 0.55f, r * 0.55f)
        )
        val path = Path()
        path.moveTo(cx - r * 0.7f, cy)
        for (i in 1..5) {
            path.lineTo(cx - r * 0.7f + i * r * 0.28f, if (i % 2 == 0) cy - r * 0.3f else cy + r * 0.3f)
        }
        drawPath(path, Color(0xFFE1BEE7), style = Stroke(2f, cap = StrokeCap.Round))
        drawRoundRect(
            color = Color(0xFF4A148C),
            topLeft = Offset(cx - r, cy - r * 0.55f),
            size = Size(r * 2f, r * 1.1f),
            cornerRadius = CornerRadius(r * 0.55f, r * 0.55f),
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawNucleus(cx: Float, cy: Float, r: Float) {
    drawGlow(cx, cy, r, Color(0xFF64B5F6))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF90CAF9), Color(0xFF1565C0)), Offset(cx, cy), r * 1.4f),
        radius = r, center = Offset(cx, cy)
    )
    drawCircle(Color(0xFF0D47A1), r * 0.4f, Offset(cx + r * 0.15f, cy - r * 0.1f))
    for (i in 0 until 6) {
        val a = i * PI.toFloat() / 3f
        drawCircle(Color(0xFFBBDEFB), r * 0.09f,
            Offset(cx + cos(a) * r * 0.75f, cy + sin(a) * r * 0.75f))
    }
    drawCircle(Color(0xFF0D47A1), r, Offset(cx, cy), style = Stroke(2.5f))
}

private fun DrawScope.drawRibosome(cx: Float, cy: Float, r: Float) {
    drawCircle(Color(0xFF8D6E63), r, Offset(cx, cy))
    drawCircle(Color(0xFFD7CCC8), r * 0.45f, Offset(cx - r * 0.25f, cy - r * 0.25f))
}

private fun DrawScope.drawHarmful(cx: Float, cy: Float, r: Float, angle: Float) {
    drawGlow(cx, cy, r, Color(0xFFEF5350))
    val spikes = 9
    val path = Path()
    for (i in 0..spikes * 2) {
        val a = PI.toFloat() * i / spikes + angle * PI.toFloat() / 180f
        val rr = if (i % 2 == 0) r else r * 0.62f
        val px = cx + cos(a) * rr; val py = cy + sin(a) * rr
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, Brush.radialGradient(listOf(Color(0xFFE57373), Color(0xB30000)), Offset(cx, cy), r * 1.3f))
    drawCircle(Color.White, r * 0.18f, Offset(cx - r * 0.3f, cy - r * 0.1f))
    drawCircle(Color.White, r * 0.18f, Offset(cx + r * 0.3f, cy - r * 0.1f))
    drawCircle(Color(0xFF4A0000), r * 0.08f, Offset(cx - r * 0.28f, cy - r * 0.08f))
    drawCircle(Color(0xFF4A0000), r * 0.08f, Offset(cx + r * 0.32f, cy - r * 0.08f))
    val mouth = Path().apply {
        moveTo(cx - r * 0.35f, cy + r * 0.35f)
        quadraticTo(cx, cy + r * 0.1f, cx + r * 0.35f, cy + r * 0.35f)
    }
    drawPath(mouth, Color(0xFF4A0000), style = Stroke(2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawShield(cx: Float, cy: Float, r: Float) {
    drawGlow(cx, cy, r, Color(0xFF4FC3F7))
    val hex = Path()
    for (i in 0 until 6) {
        val a = PI.toFloat() / 3f * i - PI.toFloat() / 6f
        val px = cx + cos(a) * r; val py = cy + sin(a) * r
        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
    }
    hex.close()
    drawPath(hex, Color(0xFF0288D1))
    drawPath(hex, Color(0xFFB3E5FC), style = Stroke(2.5f))
    drawCircle(Color(0xFFE1F5FE), r * 0.28f, Offset(cx, cy))
}

private fun DrawScope.drawMagnet(cx: Float, cy: Float, r: Float) {
    drawGlow(cx, cy, r, Color(0xFF66BB6A))
    drawArc(
        color = Color(0xFF43A047),
        startAngle = 180f, sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r, cy - r * 0.5f),
        size = Size(r * 2f, r * 1.6f),
        style = Stroke(r * 0.55f, cap = StrokeCap.Round)
    )
    drawRect(Color(0xFFE53935), Offset(cx - r, cy + r * 0.15f), Size(r * 0.5f, r * 0.75f))
    drawRect(Color(0xFFE53935), Offset(cx + r * 0.5f, cy + r * 0.15f), Size(r * 0.5f, r * 0.75f))
}

// ==================== ИГРОК ====================

private fun DrawScope.drawPlayerCell(cx: Float, cy: Float, r: Float, shieldHits: Int, magnetFrames: Int, frameTime: Float) {
    if (shieldHits > 0) {
        drawCircle(Color(0xFF4FC3F7).copy(alpha = 0.25f), r * 1.9f, Offset(cx, cy))
        drawCircle(Color(0xFF4FC3F7).copy(alpha = 0.6f), r * 1.5f, Offset(cx, cy), style = Stroke(3f))
    }
    if (magnetFrames > 0) {
        drawCircle(Color(0xFF66BB6A).copy(alpha = 0.35f), r * 1.7f, Offset(cx, cy), style = Stroke(2.5f))
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFF8BBD0), Color(0xFFEC407A)), Offset(cx, cy), r * 1.5f),
        radius = r, center = Offset(cx, cy)
    )
    drawCircle(Color(0xFFAD1457), r, Offset(cx, cy), style = Stroke(3f))
    drawCircle(Color(0xFF6A1B9A).copy(alpha = 0.7f), r * 0.42f, Offset(cx, cy - r * 0.1f))
    for (i in 0 until 8) {
        val a = PI.toFloat() * 2f / 8f * i + sin(frameTime) * 0.2f
        val x1 = cx + cos(a) * r; val y1 = cy + sin(a) * r
        val x2 = cx + cos(a) * (r + 7f + sin(frameTime * 3f + i) * 3f)
        val y2 = cy + sin(a) * (r + 7f + sin(frameTime * 3f + i) * 3f)
        drawLine(Color(0xFFF48FB1), Offset(x1, y1), Offset(x2, y2), 2.5f, StrokeCap.Round)
    }
    drawCircle(Color.White, r * 0.2f, Offset(cx - r * 0.32f, cy - r * 0.15f))
    drawCircle(Color.White, r * 0.2f, Offset(cx + r * 0.32f, cy - r * 0.15f))
    drawCircle(Color(0xFF212121), r * 0.09f, Offset(cx - r * 0.28f, cy - r * 0.12f))
    drawCircle(Color(0xFF212121), r * 0.09f, Offset(cx + r * 0.36f, cy - r * 0.12f))
    val smile = Path().apply {
        moveTo(cx - r * 0.25f, cy + r * 0.3f)
        quadraticTo(cx, cy + r * 0.55f, cx + r * 0.25f, cy + r * 0.3f)
    }
    drawPath(smile, Color(0xFF880E4F), style = Stroke(2f, cap = StrokeCap.Round))
}

// ==================== UI-МЕЛОЧИ ====================

@Composable
private fun HudChip(icon: String, value: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(value, fontWeight = FontWeight.Bold, color = color, fontSize = 14.sp)
        }
    }
}

@Composable
private fun OverlayBox(
    title: String,
    subtitle: String,
    buttons: (@Composable () -> Unit)? = null
) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                if (buttons != null) {
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { buttons() }
                }
            }
        }
    }
}
