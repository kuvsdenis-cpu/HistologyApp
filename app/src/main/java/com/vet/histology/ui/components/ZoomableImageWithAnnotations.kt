package com.vet.histology.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vet.histology.data.model.Annotation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun ZoomableImageWithAnnotations(
    imageUrl: String,
    annotations: List<Annotation>,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }

    var tooltipAnnotation by remember { mutableStateOf<Annotation?>(null) }
    var tooltipOffset by remember { mutableStateOf(Offset.Zero) }
    var isTooltipVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Индикатор масштаба (показываем в углу)
    val scalePercent = (scale * 100).toInt()

    // Анимация пульсации точек
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    fun hideTooltipAfterDelay() {
        scope.launch {
            delay(3000)
            isTooltipVisible = false
            tooltipAnnotation = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures(
                    onGesture = { _, pan, zoom, _ ->
                        if (isTooltipVisible) {
                            isTooltipVisible = false
                            tooltipAnnotation = null
                        }
                        val newScale = (scale * zoom).coerceIn(1f, 5f)
                        val maxOffsetX = (imageSize.width * (newScale - 1)) / 2
                        val maxOffsetY = (imageSize.height * (newScale - 1)) / 2
                        offsetX = (offsetX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                        offsetY = (offsetY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                        scale = newScale
                    }
                )
            }
            .pointerInput(annotations, imageSize, scale, offsetX, offsetY) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val position = event.changes.firstOrNull()?.position ?: continue
                        if (event.changes.firstOrNull()?.pressed == true) {
                            val imageX = (position.x - offsetX) / scale
                            val imageY = (position.y - offsetY) / scale

                            val hitAnnotation = annotations.firstOrNull { annotation ->
                                val xPx = annotation.xPercent * imageSize.width
                                val yPx = annotation.yPercent * imageSize.height
                                val radius = 35f / scale
                                val dx = imageX - xPx
                                val dy = imageY - yPx
                                sqrt(dx * dx + dy * dy) < radius
                            }

                            if (hitAnnotation != null) {
                                tooltipAnnotation = hitAnnotation
                                tooltipOffset = Offset(
                                    (hitAnnotation.xPercent * imageSize.width) * scale + offsetX,
                                    (hitAnnotation.yPercent * imageSize.height) * scale + offsetY
                                )
                                isTooltipVisible = true
                                hideTooltipAfterDelay()
                            }
                        }
                    }
                }
            }
    ) {
        // Изображение
        AsyncImage(
            model = "file:///android_asset/images/$imageUrl",
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                }
                .onGloballyPositioned { coordinates ->
                    imageSize = coordinates.size
                }
        )

        // Аннотации с пульсацией и каскадным появлением
        annotations.forEachIndexed { index, annotation ->
            val xPx = (annotation.xPercent * imageSize.width)
            val yPx = (annotation.yPercent * imageSize.height)

            val sizePx = 30f * pulseScale

            // Каскадное появление точек
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = 300,
                        delayMillis = index * 50
                    )
                ) + scaleIn(
                    initialScale = 0.5f,
                    animationSpec = spring(
                        dampingRatio = 0.6f,
                        stiffness = 300f
                    )
                )
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                        .size(with(density) { sizePx.toDp() })
                        .shadow(
                            elevation = 8.dp,
                            shape = CircleShape,
                            clip = false
                        )
                        .clip(CircleShape)
                        .background(
                            color = Color.Red.copy(alpha = 0.9f),
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            color = Color.White,
                            shape = CircleShape
                        )
                        .pointerInput(Unit) {
                            // Обработка клика по точке
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    if (event.changes.firstOrNull()?.pressed == true) {
                                        tooltipAnnotation = annotation
                                        tooltipOffset = Offset(
                                            (annotation.xPercent * imageSize.width) * scale + offsetX,
                                            (annotation.yPercent * imageSize.height) * scale + offsetY
                                        )
                                        isTooltipVisible = true
                                        hideTooltipAfterDelay()
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = annotation.label.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // ===== СТИЛЬНЫЙ ТУЛТИП С ТРЕУГОЛЬНИКОМ =====
        if (isTooltipVisible && tooltipAnnotation != null) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(200)) +
                        scaleIn(initialScale = 0.8f, animationSpec = spring()),
                exit = fadeOut(animationSpec = tween(200))
            ) {
                // Определяем позицию тултипа (смещаем вправо и вверх от точки)
                val tooltipX = tooltipOffset.x + 20f
                val tooltipY = tooltipOffset.y - 30f

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                tooltipX.roundToInt(),
                                tooltipY.roundToInt()
                            )
                        }
                ) {
                    // Треугольник (указатель)
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(2.dp)
                            )
                            .graphicsLayer(rotationZ = 45f)
                            .offset(x = 4.dp, y = 16.dp)
                    )

                    // Основной контейнер тултипа
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 4.dp,
                        shadowElevation = 6.dp,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = tooltipAnnotation!!.label,
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // ===== ИНДИКАТОР МАСШТАБА =====
        if (scale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Иконка лупы (опционально)
                    Text(
                        text = "🔍",
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${scalePercent}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // ===== ПОДСКАЗКА ДЛЯ ПОЛЬЗОВАТЕЛЯ =====
        if (annotations.isNotEmpty() && !isTooltipVisible && scale <= 1.05f) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(1000)),
                exit = fadeOut(animationSpec = tween(500))
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "👆 Нажмите на красную точку для подсказки",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}