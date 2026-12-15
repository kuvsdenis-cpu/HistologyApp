package com.vet.histology.utils

import com.vet.histology.data.model.Section
import com.vet.histology.data.model.Slide
import com.vet.histology.data.model.TestQuestion
import com.vet.histology.data.model.TheoryQuestion
import com.vet.histology.data.model.TheoryQuestionType

object QuestionGenerator {

    fun generateAllQuestions(
        sections: List<Section>,
        theoryQuestions: List<TheoryQuestion>
    ): List<TestQuestion> {
        val allQuestions = mutableListOf<TestQuestion>()

        for (section in sections) {
            val slides = section.subsections.flatMap { it.slides }
            if (slides.isEmpty()) continue

            if (section.id == "private_histology") {
                // Сначала соберём все теоретические вопросы для раздела (без привязки к подразделу)
                val theoryForSection = theoryQuestions.filter { it.sectionId == section.id }
                // Преобразуем их в TestQuestion с subsectionId = null
                val theoreticalQuestions = theoryForSection.map { convertTheory(it, null) }

                // Для каждого подраздела генерируем identification и дополнительные вопросы
                for (subsection in section.subsections) {
                    val subsectionSlides = subsection.slides
                    if (subsectionSlides.isEmpty()) continue

                    for (difficulty in listOf("easy", "medium", "hard")) {
                        val levelQuestions = generateQuestionsForSubsection(
                            sectionId = section.id,
                            subsectionId = subsection.id,
                            slides = subsectionSlides,
                            difficulty = difficulty,
                            theoryQuestions = emptyList() // не добавляем теорию в подраздел
                        )
                        allQuestions.addAll(levelQuestions)
                    }
                }
                // Добавляем теоретические вопросы один раз для всего раздела (после всех подразделов)
                allQuestions.addAll(theoreticalQuestions)
            } else {
                // Для остальных разделов генерируем на уровне раздела
                for (difficulty in listOf("easy", "medium", "hard")) {
                    val levelQuestions = generateQuestionsForLevel(
                        sectionId = section.id,
                        subsectionId = null,
                        slides = slides,
                        difficulty = difficulty,
                        theoryQuestions = theoryQuestions.filter {
                            it.sectionId == section.id && it.difficulty == difficulty
                        }
                    )
                    allQuestions.addAll(levelQuestions)
                }
            }
        }

        return allQuestions.shuffled()
    }

    private fun generateQuestionsForLevel(
        sectionId: String,
        subsectionId: String?,
        slides: List<Slide>,
        difficulty: String,
        theoryQuestions: List<TheoryQuestion>
    ): List<TestQuestion> {
        val result = mutableListOf<TestQuestion>()
        val shuffledSlides = slides.shuffled()
        val allTitles = slides.map { it.title }

        // 1. Identification
        val idSlide = shuffledSlides.firstOrNull()
        if (idSlide != null) {
            val options = allTitles.filter { it != idSlide.title }.shuffled().take(3).toMutableList()
            options.add(idSlide.title)
            options.shuffle()
            result.add(
                TestQuestion(
                    id = "id_${sectionId}_${difficulty}_0",
                    sectionId = sectionId,
                    question = "Какой препарат изображён на фотографии?",
                    options = options,
                    correctIndex = options.indexOf(idSlide.title),
                    difficulty = difficulty,
                    slideId = idSlide.id,
                    imageUrl = idSlide.images.firstOrNull()?.url,
                    type = "identification",
                    subsectionId = subsectionId
                )
            )
        }

        // 2. Теоретические вопросы
        fun convertTheory(q: TheoryQuestion): TestQuestion {
            return TestQuestion(
                id = q.id,
                sectionId = q.sectionId,
                question = q.question,
                options = q.options,
                correctIndex = if (q.type == TheoryQuestionType.SINGLE_CHOICE) q.correctAnswers.firstOrNull() ?: -1 else -1,
                correctIndices = q.correctAnswers,
                difficulty = q.difficulty,
                slideId = null,
                imageUrl = null,
                type = when (q.type) {
                    TheoryQuestionType.SINGLE_CHOICE -> "single"
                    TheoryQuestionType.MULTI_CHOICE -> "multi"
                    TheoryQuestionType.ORDERING -> "order"
                },
                subsectionId = subsectionId
            )
        }

        val singleTheory = theoryQuestions.filter { it.type == TheoryQuestionType.SINGLE_CHOICE }
        val multiTheory = theoryQuestions.filter { it.type == TheoryQuestionType.MULTI_CHOICE }
        val orderTheory = theoryQuestions.filter { it.type == TheoryQuestionType.ORDERING }

        result.addAll(singleTheory.take(5).map { convertTheory(it) })
        result.addAll(multiTheory.take(5).map { convertTheory(it) })
        result.addAll(orderTheory.take(4).map { convertTheory(it) })

        // Дополняем до 15
        val currentCount = result.size
        val needed = 15 - currentCount
        if (needed > 0) {
            repeat(needed) { i ->
                val slide = shuffledSlides[i % shuffledSlides.size]
                val otherTitles = allTitles.filter { it != slide.title }.shuffled().take(3)
                val options = otherTitles.toMutableList()
                options.add(slide.title)
                options.shuffle()
                result.add(
                    TestQuestion(
                        id = "gen_single_${sectionId}_${difficulty}_$i",
                        sectionId = sectionId,
                        question = "Какой препарат относится к этому разделу?",
                        options = options,
                        correctIndex = options.indexOf(slide.title),
                        difficulty = difficulty,
                        slideId = slide.id,
                        imageUrl = null,
                        type = "single",
                        subsectionId = subsectionId
                    )
                )
            }
        }

        return result
    }

    private fun generateQuestionsForSubsection(
        sectionId: String,
        subsectionId: String,
        slides: List<Slide>,
        difficulty: String,
        theoryQuestions: List<TheoryQuestion>
    ): List<TestQuestion> {
        return generateQuestionsForLevel(sectionId, subsectionId, slides, difficulty, theoryQuestions)
    }

    private fun convertTheory(q: TheoryQuestion, subsectionId: String?): TestQuestion {
        return TestQuestion(
            id = q.id,
            sectionId = q.sectionId,
            question = q.question,
            options = q.options,
            correctIndex = if (q.type == TheoryQuestionType.SINGLE_CHOICE) q.correctAnswers.firstOrNull() ?: -1 else -1,
            correctIndices = q.correctAnswers,
            difficulty = q.difficulty,
            slideId = null,
            imageUrl = null,
            type = when (q.type) {
                TheoryQuestionType.SINGLE_CHOICE -> "single"
                TheoryQuestionType.MULTI_CHOICE -> "multi"
                TheoryQuestionType.ORDERING -> "order"
            },
            subsectionId = subsectionId
        )
    }
}