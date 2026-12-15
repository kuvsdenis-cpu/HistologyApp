package com.vet.histology.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

/**
 * Преобразует HTML-строку в AnnotatedString для Compose.
 * Поддерживает теги <b>, <i>, <u> и <a href="term:...">...</a>.
 */
fun parseHtmlToAnnotatedString(html: String): AnnotatedString {
    return buildAnnotatedString {
        var currentIndex = 0
        val length = html.length

        fun appendText(text: String) {
            append(text)
        }

        fun handleTag(tag: String, content: String, attributes: Map<String, String>) {
            when (tag) {
                "b" -> withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) { append(content) }
                "i" -> withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) { append(content) }
                "u" -> withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline)) { append(content) }
                "a" -> {
                    val href = attributes["href"]
                    if (href != null && href.startsWith("term:")) {
                        val term = href.removePrefix("term:")
                        // Создаем ссылку с помощью LinkAnnotation. Url
                        // UrlStyles не существует, используем стандартный конструктор
                        withLink(
                            LinkAnnotation.Url(
                                url = "term:$term"
                            )
                        ) {
                            // Добавляем стиль для ссылки отдельно
                            withStyle(
                                style = SpanStyle(
                                    color = androidx.compose.ui.graphics.Color.Blue,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append(content)
                            }
                        }
                    } else {
                        append(content)
                    }
                }
                else -> append(content)
            }
        }

        while (currentIndex < length) {
            val openTagStart = html.indexOf('<', currentIndex)
            if (openTagStart == -1) {
                appendText(html.substring(currentIndex))
                break
            }
            if (openTagStart > currentIndex) {
                appendText(html.substring(currentIndex, openTagStart))
            }
            val closeTagStart = html.indexOf('>', openTagStart)
            if (closeTagStart == -1) {
                appendText(html.substring(openTagStart))
                break
            }
            val tagWithAttrs = html.substring(openTagStart + 1, closeTagStart).trim()
            val tagName = tagWithAttrs.split(Regex("\\s+")).firstOrNull() ?: ""
            val isClosing = tagName.startsWith('/')
            val actualTag = if (isClosing) tagName.substring(1) else tagName

            val attrs = mutableMapOf<String, String>()
            if (!isClosing) {
                val attrRegex = Regex("""(\w+)="([^"]*)"""")
                attrRegex.findAll(tagWithAttrs).forEach { match ->
                    val (key, value) = match.destructured
                    attrs[key] = value
                }
            }

            val closingTag = "</$actualTag>"
            val closingIndex = html.indexOf(closingTag, closeTagStart + 1)
            if (closingIndex == -1) {
                appendText(html.substring(openTagStart))
                currentIndex = closeTagStart + 1
                continue
            }
            val content = html.substring(closeTagStart + 1, closingIndex)
            handleTag(actualTag, content, attrs)
            currentIndex = closingIndex + closingTag.length
        }
    }
}