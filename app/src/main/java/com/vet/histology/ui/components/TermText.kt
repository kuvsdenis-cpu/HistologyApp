package com.vet.histology.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vet.histology.R

/**
 * Сегмент текста
 */
sealed class TextSegment {
    data class Plain(val text: String) : TextSegment()
    data class Term(val term: String, val label: String) : TextSegment()
}

/**
 * Парсит текст с HTML-тегами в сегменты
 */
fun parseTermSegments(html: String): List<TextSegment> {
    val segments = mutableListOf<TextSegment>()
    var currentIndex = 0
    val pattern = Regex("<a href=\"term:([^\"]+)\">([^<]+)</a>")
    var match = pattern.find(html, currentIndex)

    while (match != null) {
        if (match.range.first > currentIndex) {
            val plainText = html.substring(currentIndex, match.range.first)
            val cleanText = plainText.replace(Regex("<[^>]*>"), "")
            if (cleanText.isNotEmpty()) {
                segments.add(TextSegment.Plain(cleanText))
            }
        }

        val term = match.groupValues[1]
        val label = match.groupValues[2]
        segments.add(TextSegment.Term(term, label))

        currentIndex = match.range.last + 1
        match = pattern.find(html, currentIndex)
    }

    if (currentIndex < html.length) {
        val remaining = html.substring(currentIndex)
        val cleanText = remaining.replace(Regex("<[^>]*>"), "")
        if (cleanText.isNotEmpty()) {
            segments.add(TextSegment.Plain(cleanText))
        }
    }

    return segments
}

/**
 * Компонент для отображения текста с кликабельными терминами
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TermText(
    text: String,
    onTermClick: (String) -> Unit,
    fontSize: TextUnit = 16.sp,
    modifier: Modifier = Modifier
) {
    val segments = remember(text) { parseTermSegments(text) }

    if (segments.isEmpty()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = fontSize,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        return
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        segments.forEach { segment ->
            when (segment) {
                is TextSegment.Plain -> {
                    Text(
                        text = segment.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSize,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                is TextSegment.Term -> {
                    val interactionSource = remember { MutableInteractionSource() }
                    Text(
                        text = segment.label,
                        modifier = Modifier
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                onTermClick(segment.term)
                            }
                            .padding(horizontal = 0.dp),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSize,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}