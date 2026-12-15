package com.vet.histology.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Унифицированный компонент списка в стиле главного экрана.
 * Используется во всех экранах приложения для единообразия дизайна
 */
@Composable
fun UnifiedListItem(
    // Основные параметры
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,

    // Иконка
    icon: ImageVector? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    iconBackgroundAlpha: Float = 0.12f,
    iconEmoji: String? = null,

    // Дополнительный текст
    subtitle: String? = null,
    subtitleMaxLines: Int = 1,
    trailingText: String? = null,

    // Прогресс
    showProgress: Boolean = false,
    progress: Float = 0f,
    progressLabel: String? = null,
    progressColor: Color? = null,

    // Индикаторы статуса
    isViewed: Boolean = false,
    isFavorite: Boolean = false,
    statusColor: Color? = null,
    statusText: String? = null,

    // Кастомизация
    height: Int = 72,
    cornerRadius: Int = 14,
    showArrow: Boolean = true,
    enabled: Boolean = true,
    elevation: Float = 2f,

    // Дополнительный контент
    startContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 400f
        ),
        label = "unified_list_item_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                enabled = enabled
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.6f,
                    stiffness = 400f
                )
            ),
        shape = RoundedCornerShape(cornerRadius.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (enabled) elevation.dp else 0.dp,
            pressedElevation = if (enabled) (elevation + 4).dp else 0.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Дополнительный контент слева
            if (startContent != null) {
                startContent()
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Иконка (векторная или эмодзи)
            if (icon != null || iconEmoji != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (iconColor != Color.Transparent)
                                iconColor.copy(alpha = iconBackgroundAlpha)
                            else
                                Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon != null) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (iconEmoji != null) {
                        Text(
                            text = iconEmoji,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            // Текстовая часть
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (enabled)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    // Индикатор просмотра
                    if (isViewed) {
                        Text(
                            text = "✅",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Индикатор избранного
                    if (isFavorite) {
                        Text(
                            text = "⭐",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Цветной индикатор статуса
                    if (statusColor != null) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor)
                        )
                    }

                    // Текст статуса
                    if (statusText != null) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor ?: MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Подзаголовок
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = subtitleMaxLines
                    )
                }

                // Прогресс
                if (showProgress) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = progressColor ?: iconColor,
                            trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )
                        if (progressLabel != null) {
                            Text(
                                text = progressLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Текст справа
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Дополнительный контент в конце
            if (endContent != null) {
                endContent()
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Стрелка
            if (showArrow && enabled) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ===== СПЕЦИАЛИЗИРОВАННЫЕ ВАРИАНТЫ =====

/**
 * Элемент для списка разделов
 */
@Composable
fun UnifiedSectionItem(
    title: String,
    progress: Float,
    viewedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconEmoji: String? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    isCompleted: Boolean = false
) {
    UnifiedListItem(
        title = title,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        iconEmoji = iconEmoji,
        iconColor = iconColor,
        showProgress = true,
        progress = progress,
        progressLabel = if (totalCount > 0) "$viewedCount/$totalCount" else null,
        progressColor = if (progress >= 1f) Color(0xFF4CAF50) else iconColor,
        subtitle = if (isCompleted) "✅ Раздел изучен" else null,
        subtitleMaxLines = 1
    )
}

/**
 * Элемент для списка подразделов
 */
@Composable
fun UnifiedSubsectionItem(
    title: String,
    progress: Float,
    viewedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconEmoji: String? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary
) {
    UnifiedListItem(
        title = title,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        iconEmoji = iconEmoji,
        iconColor = iconColor,
        showProgress = true,
        progress = progress,
        progressLabel = if (totalCount > 0) "$viewedCount/$totalCount" else null,
        subtitle = if (progress >= 1f) "✅ Подраздел изучен" else null,
        subtitleMaxLines = 1
    )
}

/**
 * Элемент для списка слайдов
 */
@Composable
fun UnifiedSlideItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isViewed: Boolean = false,
    isFavorite: Boolean = false,
    icon: ImageVector? = null,
    iconEmoji: String? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    trailingText: String? = null,
    showPreview: Boolean = false
) {
    UnifiedListItem(
        title = title,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        iconEmoji = iconEmoji,
        iconColor = iconColor,
        subtitle = subtitle,
        isViewed = isViewed,
        isFavorite = isFavorite,
        trailingText = trailingText,
        height = if (showPreview) 80 else 72
    )
}

// Удалены неиспользуемые функции:
// - UnifiedQuizItem
// - UnifiedCertificateItem
// - UnifiedHistoryItem
// - UnifiedAchievementItem