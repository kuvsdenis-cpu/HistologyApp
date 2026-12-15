package com.vet.histology.utils

import com.vet.histology.data.datastore.CertificateRecord
import com.vet.histology.data.datastore.ColloquiumResult
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.datastore.TestResult
import com.vet.histology.data.model.Section
import kotlinx.coroutines.flow.first

class AchievementManager(
    private val prefs: PreferencesManager
) {

    suspend fun checkSlideViewed(viewedSlides: Set<String>, sections: List<Section>) {
        // ===== ДОСТИЖЕНИЕ ЗА ПЕРВЫЙ СЛАЙД =====
        if (viewedSlides.size == 1) {
            prefs.achievements.unlockAchievement("first_slide")
        }

        // ===== ДОСТИЖЕНИЯ ЗА КОЛИЧЕСТВО СЛАЙДОВ =====
        when (viewedSlides.size) {
            10 -> prefs.achievements.unlockAchievement("slides_10")
            25 -> prefs.achievements.unlockAchievement("slides_25")
            50 -> prefs.achievements.unlockAchievement("slides_50")
            100 -> prefs.achievements.unlockAchievement("slides_100")
        }

        // ===== ИСПРАВЛЕНО: достижение за КАЖДЫЙ завершённый раздел =====
        val sectionsGroups = sections.map { section ->
            section.id to section.subsections.flatMap { sub -> sub.slides.map { slide -> slide.id } }
        }
        for ((sectionId, slideIds) in sectionsGroups) {
            if (viewedSlides.containsAll(slideIds)) {
                prefs.achievements.unlockAchievement("section_complete_$sectionId")
            }
        }

        // ===== ДОСТИЖЕНИЕ ЗА ВСЕ РАЗДЕЛЫ =====
        val allSlides = sectionsGroups.flatMap { it.second }
        if (viewedSlides.containsAll(allSlides)) {
            prefs.achievements.unlockAchievement("all_sections")
        }
    }

    suspend fun checkQuizCompleted(correct: Int, total: Int) {
        if (correct > 0) {
            prefs.achievements.unlockAchievement("first_test")
        }
        if (correct == total && total > 0) {
            prefs.achievements.unlockAchievement("test_perfect")
        }
    }

    suspend fun checkColloquiumCompleted(correct: Int, total: Int) {
        if (correct > 0) {
            prefs.achievements.unlockAchievement("first_colloquium")
        }
        if (correct == total && total > 0) {
            prefs.achievements.unlockAchievement("colloquium_perfect")
        }
    }

    suspend fun checkCertificates(certificates: List<CertificateRecord>) {
        if (certificates.isNotEmpty()) {
            prefs.achievements.unlockAchievement("first_certificate")
        }
        if (certificates.size >= 3) {
            prefs.achievements.unlockAchievement("certificates_3")
        }
        if (certificates.size >= 10) {
            prefs.achievements.unlockAchievement("certificates_10")
        }
    }

    suspend fun checkFavorites(favorites: Set<String>) {
        if (favorites.size == 1) {
            prefs.achievements.unlockAchievement("first_favorite")
        }
        if (favorites.size == 5) {
            prefs.achievements.unlockAchievement("favorites_5")
        }
    }

    suspend fun checkNotes(notes: Map<String, String>) {
        if (notes.size == 1) {
            prefs.achievements.unlockAchievement("first_note")
        }
        if (notes.size == 10) {
            prefs.achievements.unlockAchievement("notes_10")
        }
    }
}