package com.vet.histology.data.repository

import com.google.gson.reflect.TypeToken
import com.vet.histology.data.model.Section
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.data.model.TheoryQuestion
import com.vet.histology.utils.QuestionGenerator

class QuizRepository(
    private val jsonLoader: AssetJsonLoader
) {

    fun getTestQuestions(): List<TestQuestion> {
        val type = object : TypeToken<List<TestQuestion>>() {}.type
        val questions: List<TestQuestion> = jsonLoader.loadJsonList("test_questions.json", type)
        // Если поле type пустое или отсутствует, устанавливаем "single"
        return questions.map { question ->
            if (question.type.isNullOrEmpty()) {
                question.copy(type = "single")
            } else {
                question
            }
        }
    }

    fun loadTheoryQuestions(): List<TheoryQuestion> {
        val type = object : TypeToken<List<TheoryQuestion>>() {}.type
        return jsonLoader.loadJsonList("theory_questions.json", type)
    }

    /**
     * Генерирует все вопросы для викторины, используя данные разделов и теоретические вопросы.
     * Это обёртка над QuestionGenerator.generateAllQuestions.
     */
    fun generateAllQuestions(
        sections: List<Section>,
        theoryQuestions: List<TheoryQuestion>
    ): List<TestQuestion> {
        return QuestionGenerator.generateAllQuestions(sections, theoryQuestions)
    }
}