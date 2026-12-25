package com.vet.histology.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object NameInput : Screen("name_input")
    object Main : Screen("main")
    object Atlas : Screen("atlas")
    object Search : Screen("search")
    object SectionList : Screen("section_list")
    object SubsectionList : Screen("subsection_list/{sectionId}") {
        fun passSectionId(sectionId: String) = "subsection_list/$sectionId"
        fun createRoute(sectionId: String) = "subsection_list/$sectionId"
    }
    object SlideList : Screen("slide_list/{sectionId}/{subsectionId}") {
        fun createRoute(sectionId: String, subsectionId: String) =
            "slide_list/$sectionId/$subsectionId"
    }
    object SlideDetail : Screen("slide_detail/{slideId}") {
        fun passId(slideId: String) = "slide_detail/$slideId"
    }
    object SlideComparison : Screen("slide_comparison/{slideId1}/{slideId2}") {
        fun passIds(slideId1: String, slideId2: String) =
            "slide_comparison/$slideId1/$slideId2"
        fun createRoute(slideId1: String, slideId2: String) =
            "slide_comparison/$slideId1/$slideId2"
    }
    object VideoDetail : Screen("video_detail/{slideId}") {
        fun passId(slideId: String) = "video_detail/$slideId"
    }
    object Quiz : Screen("quiz")
    object ColloquiumList : Screen("colloquium_list")
    object ColloquiumQuiz : Screen("colloquium_quiz/{colloquiumId}") {
        fun passColloquiumId(colloquiumId: String) = "colloquium_quiz/$colloquiumId"
    }
    object History : Screen("history")
    object Favorites : Screen("favorites")
    object CertificatesList : Screen("certificates_list")
    object Certificate : Screen("certificate/{sectionName}/{score}/{total}") {
        fun passData(sectionName: String, score: Int, total: Int) =
            "certificate/${sectionName.replace(" ", "_")}/$score/$total"
    }
    object Statistics : Screen("statistics")
    object Achievements : Screen("achievements")
    object Settings : Screen("settings")
    object WidgetSettings : Screen("widget_settings")
    object Fullscreen : Screen("fullscreen/{imageUrl}/{annotationsJson}") {
        fun passData(imageUrl: String, annotationsJson: String) =
            "fullscreen/$imageUrl/$annotationsJson"
    }
    object ColloquiumHistory : Screen("colloquium_history")
    object About : Screen("about")
    // 🎮 МИНИ-ИГРЫ HistoPet
    object MicroQuiz : Screen("micro_quiz")
    object PairsGame : Screen("pairs_game")
    object SequenceGame : Screen("sequence_game")
    object ColoringGame : Screen("coloring_game")
    object RunnerGame : Screen("runner_game")
    object JigsawPuzzle : Screen("jigsaw_puzzle")
    object Support : Screen("support")
    object Profile : Screen("profile")
    object ConceptMap : Screen("concept_map")
    object Glossary : Screen("glossary")
    object GlossaryDetail : Screen("glossary_detail/{slideId}") {
        fun passId(slideId: String) = "glossary_detail/$slideId"
    }
    object Instructions : Screen("instructions")
    object ThemeSettings : Screen("theme_settings")
    // 🧬 HISTOPET
    object Pet : Screen("pet")
    object PetLab : Screen("pet_lab")
    object PetInventory : Screen("pet_inventory")
    object PetQuests : Screen("pet_quests")
    object PetWisdom : Screen("pet_wisdom")
    object ComponentShop : Screen("component_shop")
    object PetSettings : Screen("pet_settings")
    object PetStatistics : Screen("pet_statistics")
    // 🔤 НОВОЕ: филворды
    object Filword : Screen("filword")
    // 📖 ГИСТОКВЕСТ
    object Quest : Screen("quest_menu")
    // 📚 ЛЕКЦИИ
    object LecturesList : Screen("lectures_list")
    object LectureDetail : Screen("lecture_detail/{lectureId}") {
        fun passId(id: String): String = "lecture_detail/$id"
    }
    object QuestCharacter : Screen("quest_character")
    object QuestGame : Screen("quest_game")
}