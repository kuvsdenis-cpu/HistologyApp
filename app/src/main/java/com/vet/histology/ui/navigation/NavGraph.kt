@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vet.histology.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vet.histology.data.model.Annotation
import com.vet.histology.ui.screens.*
import com.vet.histology.ui.screens.atlas.AtlasScreen
import com.vet.histology.ui.screens.pet.PetScreen
import com.vet.histology.ui.screens.pet.PetLabScreen
import com.vet.histology.ui.screens.pet.PetInventoryScreen
import com.vet.histology.ui.screens.pet.PetQuestsScreen
import com.vet.histology.ui.screens.pet.PetWisdomScreen
import com.vet.histology.ui.screens.pet.ComponentShopScreen
import com.vet.histology.ui.screens.quiz.QuizScreen
import com.vet.histology.ui.screens.settings.PetSettingsScreen
import com.vet.histology.ui.screens.stats.PetStatisticsScreen
import com.vet.histology.ui.screens.filword.FilwordScreen
import com.vet.histology.ui.screens.lectures.LecturesListScreen
import com.vet.histology.ui.screens.games.MicroQuizScreen
import com.vet.histology.ui.screens.games.PairsGameScreen
import com.vet.histology.ui.screens.games.SequenceGameScreen
import com.vet.histology.ui.screens.games.ColoringScreen
import com.vet.histology.ui.screens.games.RunnerScreen
import com.vet.histology.ui.screens.games.JigsawPuzzleScreen
import com.vet.histology.ui.screens.support.SupportScreen
import com.vet.histology.ui.screens.achievements.AchievementsScreen
import com.vet.histology.ui.screens.achievements.StatisticsScreen
import com.vet.histology.ui.screens.lectures.LectureDetailScreen
import com.vet.histology.quest.ui.QuestMenuScreen
import com.vet.histology.quest.ui.QuestCharacterScreen
import com.vet.histology.quest.ui.QuestGameScreen

@Composable
fun NavGraph(
    startDestination: String = Screen.Onboarding.route
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        }
    ) {
        composable(route = Screen.Onboarding.route) { OnboardingScreen(navController = navController) }
        composable(route = Screen.NameInput.route) { NameInputScreen(navController = navController) }
        composable(route = Screen.Main.route) { MainScreen(navController = navController) }
        composable(route = Screen.Atlas.route) { AtlasScreen(navController = navController) }
        composable(route = Screen.SectionList.route) {
            SectionListScreen(
                navController = navController,
                showBackButton = true,
                showSearchButton = true
            )
        }
        composable(
            route = Screen.SubsectionList.route,
            arguments = listOf(navArgument("sectionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sectionId = backStackEntry.arguments?.getString("sectionId") ?: ""
            SubsectionListScreen(navController = navController, sectionId = sectionId)
        }
        composable(
            route = Screen.SlideList.route,
            arguments = listOf(
                navArgument("sectionId") { type = NavType.StringType },
                navArgument("subsectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sectionId = backStackEntry.arguments?.getString("sectionId") ?: ""
            val subsectionId = backStackEntry.arguments?.getString("subsectionId") ?: ""
            SlideListScreen(navController = navController, sectionId = sectionId, subsectionId = subsectionId)
        }
        composable(
            route = Screen.SlideDetail.route,
            arguments = listOf(navArgument("slideId") { type = NavType.StringType })
        ) { backStackEntry ->
            val slideId = backStackEntry.arguments?.getString("slideId") ?: ""
            SlideDetailScreen(navController = navController, slideId = slideId)
        }
        composable(
            route = Screen.SlideComparison.route,
            arguments = listOf(
                navArgument("slideId1") { type = NavType.StringType },
                navArgument("slideId2") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val slideId1 = backStackEntry.arguments?.getString("slideId1") ?: ""
            val slideId2 = backStackEntry.arguments?.getString("slideId2") ?: ""
            SlideComparisonScreen(navController = navController, slideId1 = slideId1, slideId2 = slideId2)
        }
        composable(route = Screen.Search.route) { SearchScreen(navController = navController) }
        composable(route = Screen.Favorites.route) { FavoritesScreen(navController = navController) }
        composable(route = Screen.ConceptMap.route) { ConceptMapScreen(navController = navController) }
        composable(route = Screen.Glossary.route) { GlossaryScreen(navController = navController) }
        composable(
            route = Screen.GlossaryDetail.route,
            arguments = listOf(navArgument("slideId") { type = NavType.StringType })
        ) { backStackEntry ->
            val slideId = backStackEntry.arguments?.getString("slideId") ?: ""
            GlossaryDetailScreen(navController = navController, slideId = slideId)
        }
        composable(route = Screen.Quiz.route) { QuizScreen(navController = navController) }
        composable(route = Screen.ColloquiumList.route) { ColloquiumListScreen(navController = navController) }
        composable(
            route = Screen.ColloquiumQuiz.route,
            arguments = listOf(navArgument("colloquiumId") { type = NavType.StringType })
        ) { backStackEntry ->
            val colloquiumId = backStackEntry.arguments?.getString("colloquiumId") ?: ""
            ColloquiumQuizScreen(navController = navController, sectionIds = colloquiumId)
        }
        composable(route = Screen.ColloquiumHistory.route) { ColloquiumHistoryScreen(navController = navController) }
        composable(route = Screen.Statistics.route) { StatisticsScreen(navController = navController) }
        composable(route = Screen.Achievements.route) { AchievementsScreen(navController = navController) }
        composable(route = Screen.CertificatesList.route) { CertificatesListScreen(navController = navController) }
        composable(
            route = Screen.Certificate.route,
            arguments = listOf(
                navArgument("sectionName") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val sectionName = backStackEntry.arguments?.getString("sectionName") ?: ""
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            CertificateScreen(navController = navController, sectionName = sectionName, score = score, total = total)
        }
        composable(route = Screen.History.route) { HistoryScreen(navController = navController) }
        composable(
            route = Screen.VideoDetail.route,
            arguments = listOf(navArgument("slideId") { type = NavType.StringType })
        ) { backStackEntry ->
            val slideId = backStackEntry.arguments?.getString("slideId") ?: ""
            VideoDetailScreen(navController = navController, slideId = slideId)
        }
        composable(
            route = Screen.Fullscreen.route,
            arguments = listOf(
                navArgument("imageUrl") { type = NavType.StringType },
                navArgument("annotationsJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val imageUrl = backStackEntry.arguments?.getString("imageUrl") ?: ""
            val annotationsJson = backStackEntry.arguments?.getString("annotationsJson") ?: "[]"
            val annotations: List<Annotation> = try {
                val type = object : TypeToken<List<Annotation>>() {}.type
                Gson().fromJson(annotationsJson, type)
            } catch (_: Exception) {
                emptyList()
            }
            FullscreenScreen(navController = navController, imageUrl = imageUrl, annotations = annotations)
        }
        composable(route = Screen.Settings.route) { SettingsScreen(navController = navController) }
        composable(route = Screen.WidgetSettings.route) { WidgetSettingsScreen(navController = navController) }
        composable(route = Screen.ThemeSettings.route) { ThemeSettingsScreen(navController = navController) }
        composable(route = Screen.Profile.route) { ProfileScreen(navController = navController) }
        composable(route = Screen.About.route) { AboutScreen(navController = navController) }
        composable(route = Screen.Instructions.route) { InstructionsScreen(navController = navController) }
        composable(route = Screen.Pet.route) {
            PetScreen(navController = navController, onBack = { navController.popBackStack() })
        }
        composable(route = Screen.PetLab.route) { PetLabScreen(navController = navController) }
        composable(route = Screen.PetInventory.route) { PetInventoryScreen(navController = navController) }
        composable(route = Screen.PetQuests.route) { PetQuestsScreen(navController = navController) }
        composable(route = Screen.PetWisdom.route) { PetWisdomScreen(navController = navController) }
        composable(route = Screen.ComponentShop.route) {
            ComponentShopScreen(navController = navController, onBack = { navController.popBackStack() })
        }
        composable(route = Screen.PetSettings.route) { PetSettingsScreen(navController = navController) }
        composable(route = Screen.PetStatistics.route) { PetStatisticsScreen(navController = navController) }
        composable(route = Screen.Filword.route) { FilwordScreen(navController = navController) }
        composable(route = Screen.LecturesList.route) { LecturesListScreen(navController) }
        composable(
            route = Screen.LectureDetail.route,
            arguments = listOf(navArgument("lectureId") { type = NavType.StringType })
        ) { backStackEntry ->
            LectureDetailScreen(
                lectureId = backStackEntry.arguments?.getString("lectureId") ?: "",
                navController = navController
            )
        }
        composable(route = Screen.MicroQuiz.route) { MicroQuizScreen(navController) }
        composable(route = Screen.PairsGame.route) { PairsGameScreen(navController) }
        composable(route = Screen.SequenceGame.route) { SequenceGameScreen(navController) }
        composable(route = Screen.ColoringGame.route) { ColoringScreen(navController) }
        composable(route = Screen.RunnerGame.route) { RunnerScreen(navController) }
        composable(route = Screen.JigsawPuzzle.route) { JigsawPuzzleScreen(navController) }
        composable(route = Screen.Support.route) { SupportScreen(navController) }
        composable(route = Screen.Quest.route) { QuestMenuScreen(navController) }
        composable(route = Screen.QuestCharacter.route) { QuestCharacterScreen(navController) }
        composable(route = Screen.QuestGame.route) { QuestGameScreen(navController) }
    }
}