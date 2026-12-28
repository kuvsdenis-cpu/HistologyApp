package com.vet.histology.manager

import android.content.Context
import com.vet.histology.data.datastore.GamePreferences
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import com.vet.histology.data.repository.CloudContentRepository

class WisdomManager(
    private val context: Context,
    private val gamePrefs: GamePreferences
) {

    data class Fact(
        val id: String,
        val text: String,
        val source: String,
        val sourceUrl: String? = null,
        val question: String? = null,
        val options: List<String>? = null,
        val correctAnswer: String? = null
    )

    suspend fun loadFacts(): List<Fact> {
        val facts = mutableListOf<Fact>()
        try {
            val jsonString = com.vet.histology.data.repository.CloudContentRepository.localFile(context, "pet_facts.dat")?.readText() ?: context.assets.open("pet_facts.dat").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val jsonArray = jsonObject.getJSONArray("facts")

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getString("id")
                val text = obj.getString("text")
                val source = obj.getString("source")
                val sourceUrl = obj.optString("sourceUrl", null)

                val question = generateQuestion(text)
                val options = generateOptions(text)
                val correctAnswer = options.firstOrNull()

                facts.add(
                    Fact(
                        id = id,
                        text = text,
                        source = source,
                        sourceUrl = sourceUrl,
                        question = question,
                        options = options,
                        correctAnswer = correctAnswer
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return facts
    }

    private fun generateQuestion(text: String): String {
        return when {
            text.contains("сердце") -> "Сколько раз в день бьётся сердце?"
            text.contains("клеток") -> "Сколько триллионов клеток в теле человека?"
            text.contains("нейроны") -> "С какой скоростью передают сигналы нейроны?"
            text.contains("кожа") -> "Какова площадь кожи человека?"
            text.contains("кости") -> "Как часто обновляются кости?"
            text.contains("мозг") -> "Сколько нейронов в мозге человека?"
            text.contains("глаз") -> "Сколько цветов различает глаз?"
            text.contains("скелет") -> "Из скольких костей состоит скелет?"
            text.contains("кровь") -> "Сколько процентов массы тела составляет кровь?"
            else -> "Что ты запомнил из этого факта?"
        }
    }

    private fun generateOptions(text: String): List<String> {
        return when {
            text.contains("сердце") -> listOf("100 000", "50 000", "200 000", "1 000 000")
            text.contains("клеток") -> listOf("37 триллионов", "50 триллионов", "20 триллионов", "100 триллионов")
            text.contains("нейроны") -> listOf("120 м/с", "50 м/с", "200 м/с", "300 м/с")
            text.contains("кожа") -> listOf("2 м²", "1 м²", "3 м²", "5 м²")
            text.contains("кости") -> listOf("7-10 лет", "1-2 года", "3-5 лет", "20 лет")
            text.contains("мозг") -> listOf("86 миллиардов", "50 миллиардов", "100 миллиардов", "200 миллиардов")
            text.contains("глаз") -> listOf("10 миллионов", "1 миллион", "100 миллионов", "1 миллиард")
            text.contains("скелет") -> listOf("206", "150", "250", "300")
            text.contains("кровь") -> listOf("7-8%", "3-4%", "10-12%", "15-20%")
            else -> listOf("Верно", "Неверно", "Не знаю", "Сомневаюсь")
        }
    }

    suspend fun incrementAnsweredCount() {
        gamePrefs.incrementWisdomQuestionsAnswered()
    }

    suspend fun getAnsweredCount(): Int {
        return gamePrefs.getWisdomQuestionsAnswered().first()
    }

    suspend fun markFactShown(factId: String) {
        gamePrefs.markWisdomFactShown(factId)
    }

    suspend fun getFactsShown(): Set<String> {
        return gamePrefs.getWisdomFactsShown().first()
    }
}