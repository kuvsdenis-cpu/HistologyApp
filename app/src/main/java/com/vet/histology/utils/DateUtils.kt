package com.vet.histology.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private const val DEFAULT_PATTERN = "dd.MM.yyyy HH:mm"

    /**
     * Возвращает текущую дату и время в формате "dd.MM.yyyy HH:mm"
     */
    fun getCurrentDateTime(): String {
        val format = SimpleDateFormat(DEFAULT_PATTERN, Locale.getDefault())
        return format.format(Date())
    }

    /**
     * Форматирует переданную дату в указанный паттерн (по умолчанию "dd.MM.yyyy HH:mm")
     */
    fun formatDate(date: Date, pattern: String = DEFAULT_PATTERN): String {
        val format = SimpleDateFormat(pattern, Locale.getDefault())
        return format.format(date)
    }
}