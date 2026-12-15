package com.vet.histology.data.model

enum class TheoryQuestionType {
    SINGLE_CHOICE,
    MULTI_CHOICE,
    ORDERING
}

data class TheoryQuestion(
    val id: String,
    val sectionId: String,
    val type: TheoryQuestionType,
    val difficulty: String, // "easy", "medium", "hard"
    val question: String,
    val options: List<String>,
    val correctAnswers: List<Int> // индексы правильных ответов (для SINGLE – один индекс, для MULTI – несколько, для ORDERING – порядок индексов)
)