package com.vet.histology.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.clickWithFeedback
import kotlin.math.atan2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConceptMapScreen(navController: NavController) {
    val widthClass = LocalWindowWidthSizeClass.current
    val density = LocalDensity.current

    val sections = listOf(
        "cytology" to "Цитология",
        "embryology" to "Эмбриология",
        "epithelial_tissues" to "Эпителиальные ткани",
        "connective_tissues" to "Соединительные ткани",
        "muscle_tissues" to "Мышечные ткани",
        "nervous_tissue" to "Нервная ткань",
        "private_histology" to "Частная гистология"
    )

    val connections = listOf(
        "cytology" to "embryology",
        "cytology" to "epithelial_tissues",
        "epithelial_tissues" to "connective_tissues",
        "connective_tissues" to "muscle_tissues",
        "connective_tissues" to "nervous_tissue",
        "embryology" to "private_histology",
        "epithelial_tissues" to "private_histology",
        "connective_tissues" to "private_histology",
        "muscle_tissues" to "private_histology",
        "nervous_tissue" to "private_histology"
    )

    val colors = listOf(
        Color(0xFF4CAF50),
        Color(0xFF2196F3),
        Color(0xFFFF9800),
        Color(0xFF9C27B0),
        Color(0xFFF44336),
        Color(0xFF00BCD4),
        Color(0xFF795548)
    )

    val positions = mapOf(
        "cytology" to Offset(0.15f, 0.3f),
        "embryology" to Offset(0.3f, 0.55f),
        "epithelial_tissues" to Offset(0.45f, 0.2f),
        "connective_tissues" to Offset(0.6f, 0.45f),
        "muscle_tissues" to Offset(0.75f, 0.25f),
        "nervous_tissue" to Offset(0.85f, 0.6f),
        "private_histology" to Offset(0.5f, 0.8f)
    )

    var canvasSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val nodeRadius = 56.dp
    val fontSize = 14.sp

    // Вычисляем реальные координаты узлов (в пикселях)
    val nodeCenters = remember(canvasSize) {
        if (canvasSize.width == 0 || canvasSize.height == 0) {
            emptyMap()
        } else {
            val width = canvasSize.width.toFloat()
            val height = canvasSize.height.toFloat()
            positions.mapValues { (_, relPos) ->
                Offset(relPos.x * width, relPos.y * height)
            }
        }
    }

    fun handleTap(sectionId: String) {
        navController.navigate(Screen.SubsectionList.passSectionId(sectionId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Карта разделов") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        AdaptiveContent(
            widthClass = widthClass,
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coordinates ->
                        canvasSize = coordinates.size
                    }
            ) {
                // Canvas для рисования линий и кругов (без текста)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (canvasSize.width == 0) return@Canvas
                    val width = canvasSize.width.toFloat()
                    val height = canvasSize.height.toFloat()
                    val radiusPx = with(density) { nodeRadius.toPx() }

                    // Рисуем связи
                    connections.forEach { (from, to) ->
                        val fromPos = positions[from] ?: return@forEach
                        val toPos = positions[to] ?: return@forEach
                        val start = Offset(fromPos.x * width, fromPos.y * height)
                        val end = Offset(toPos.x * width, toPos.y * height)
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.5f),
                            start = start,
                            end = end,
                            strokeWidth = 4f
                        )
                        val angle = atan2(end.y - start.y, end.x - start.x)
                        val arrowLength = 16f
                        val arrowAngle = 0.5f
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.5f),
                            start = end,
                            end = end - Offset(arrowLength * kotlin.math.cos(angle - arrowAngle), arrowLength * kotlin.math.sin(angle - arrowAngle)),
                            strokeWidth = 4f
                        )
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.5f),
                            start = end,
                            end = end - Offset(arrowLength * kotlin.math.cos(angle + arrowAngle), arrowLength * kotlin.math.sin(angle + arrowAngle)),
                            strokeWidth = 4f
                        )
                    }

                    // Рисуем круги (фон для узлов)
                    sections.forEachIndexed { index, (id, _) ->
                        val pos = positions[id] ?: return@forEachIndexed
                        val center = Offset(pos.x * width, pos.y * height)
                        val color = colors[index % colors.size]

                        drawCircle(
                            color = color.copy(alpha = 0.8f),
                            radius = radiusPx - 6f,
                            center = center
                        )
                        drawCircle(
                            color = Color.White,
                            radius = radiusPx,
                            center = center,
                            style = Stroke(width = 3f)
                        )
                    }
                }

                // Поверх Canvas размещаем кликабельные текстовые узлы
                sections.forEachIndexed { index, (id, title) ->
                    val center = nodeCenters[id] ?: return@forEachIndexed
                    Box(
                        modifier = Modifier
                            .offset(
                                x = with(density) { (center.x - nodeRadius.toPx() / 2).toDp() },
                                y = with(density) { (center.y - nodeRadius.toPx() / 2).toDp() }
                            )
                            .size(nodeRadius)
                            .clickWithFeedback { handleTap(id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }

                // Подсказка внизу
                Text(
                    text = "Нажмите на узел, чтобы перейти к разделу",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
    }
}