package com.vet.histology.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.SoundUtils
import com.vet.histology.utils.HapticUtils
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(navController: NavController) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = VetApplication.prefs

    val petManager = VetApplication.petManager

    val unlockedAchievements by prefs.achievements.getAchievementsFlow().collectAsState(initial = emptySet())
    val viewedSlides by prefs.progress.getViewedSlidesFlow().collectAsState(initial = emptySet())
    val favorites by prefs.progress.getFavoritesFlow().collectAsState(initial = emptySet())
    val certificates by prefs.certificates.getCertificatesFlow().collectAsState(initial = emptyList())
    val colloquiumHistory by prefs.quiz.getColloquiumHistoryFlow().collectAsState(initial = emptyList())
    val testHistory by prefs.quiz.getTestHistoryFlow().collectAsState(initial = emptyList())

    var allNotes by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(Unit) { allNotes = prefs.progress.getAllNotes() }

    val sections = remember { VetApplication.atlasRepository.sections.value }
    val totalSections = sections.size
    val completedSections = remember(viewedSlides, sections) {
        sections.count { section ->
            val slideIds = section.subsections.flatMap { it.slides.map { slide -> slide.id } }
            slideIds.all { viewedSlides.contains(it) }
        }
    }

    val isSoundEnabled by prefs.theme.getSoundEnabledFlow().collectAsState(initial = true)
    val isVibrationEnabled by prefs.theme.getVibrationEnabledFlow().collectAsState(initial = true)

    var previousAchievements by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(unlockedAchievements) {
        val newAchievements = unlockedAchievements - previousAchievements
        if (newAchievements.isNotEmpty()) {
            newAchievements.forEach { achievementId ->
                petManager.onAchievementUnlocked()
            }
        }
        previousAchievements = unlockedAchievements
    }

    val allAchievements = remember(
        viewedSlides,
        testHistory,
        colloquiumHistory,
        certificates,
        favorites,
        allNotes,
        completedSections,
        totalSections,
        unlockedAchievements
    ) {
        listOf(
            AchievementWithProgress(
                id = "first_slide",
                name = "Первый шаг",
                description = "Просмотрите первый слайд",
                icon = "👣",
                current = viewedSlides.size.coerceAtLeast(0),
                target = 1,
                unlocked = unlockedAchievements.contains("first_slide")
            ),
            AchievementWithProgress(
                id = "slides_10",
                name = "Любознательный",
                description = "Изучите 10 слайдов",
                icon = "🔍",
                current = viewedSlides.size,
                target = 10,
                unlocked = unlockedAchievements.contains("slides_10")
            ),
            AchievementWithProgress(
                id = "slides_25",
                name = "Начинающий гистолог",
                description = "Изучите 25 слайдов",
                icon = "📚",
                current = viewedSlides.size,
                target = 25,
                unlocked = unlockedAchievements.contains("slides_25")
            ),
            AchievementWithProgress(
                id = "slides_50",
                name = "Продвинутый студент",
                description = "Изучите 50 слайдов",
                icon = "🎓",
                current = viewedSlides.size,
                target = 50,
                unlocked = unlockedAchievements.contains("slides_50")
            ),
            AchievementWithProgress(
                id = "slides_100",
                name = "Эксперт",
                description = "Изучите 100 слайдов",
                icon = "🏆",
                current = viewedSlides.size,
                target = 100,
                unlocked = unlockedAchievements.contains("slides_100")
            ),
            AchievementWithProgress(
                id = "first_test",
                name = "Первая попытка",
                description = "Пройдите свой первый тест",
                icon = "📝",
                current = testHistory.size,
                target = 1,
                unlocked = unlockedAchievements.contains("first_test")
            ),
            AchievementWithProgress(
                id = "test_perfect",
                name = "Отличник",
                description = "Пройдите тест на 100%",
                icon = "🌟",
                current = testHistory.count { it.score == it.total && it.total > 0 },
                target = 1,
                unlocked = unlockedAchievements.contains("test_perfect")
            ),
            AchievementWithProgress(
                id = "first_colloquium",
                name = "Первый коллоквиум",
                description = "Пройдите свой первый коллоквиум",
                icon = "🎯",
                current = colloquiumHistory.size,
                target = 1,
                unlocked = unlockedAchievements.contains("first_colloquium")
            ),
            AchievementWithProgress(
                id = "colloquium_perfect",
                name = "Гуру коллоквиумов",
                description = "Пройдите коллоквиум на 100%",
                icon = "💯",
                current = colloquiumHistory.count { it.score == it.total && it.total > 0 },
                target = 1,
                unlocked = unlockedAchievements.contains("colloquium_perfect")
            ),
            AchievementWithProgress(
                id = "first_certificate",
                name = "Первый сертификат",
                description = "Получите свой первый сертификат",
                icon = "📜",
                current = certificates.size,
                target = 1,
                unlocked = unlockedAchievements.contains("first_certificate")
            ),
            AchievementWithProgress(
                id = "certificates_3",
                name = "Коллекционер",
                description = "Получите 3 сертификата",
                icon = "🗂️",
                current = certificates.size,
                target = 3,
                unlocked = unlockedAchievements.contains("certificates_3")
            ),
            AchievementWithProgress(
                id = "certificates_10",
                name = "Легенда",
                description = "Получите 10 сертификатов",
                icon = "🏅",
                current = certificates.size,
                target = 10,
                unlocked = unlockedAchievements.contains("certificates_10")
            ),
            AchievementWithProgress(
                id = "first_favorite",
                name = "Избранное",
                description = "Добавьте первый слайд в избранное",
                icon = "❤️",
                current = favorites.size,
                target = 1,
                unlocked = unlockedAchievements.contains("first_favorite")
            ),
            AchievementWithProgress(
                id = "favorites_5",
                name = "Любитель",
                description = "Добавьте 5 слайдов в избранное",
                icon = "⭐",
                current = favorites.size,
                target = 5,
                unlocked = unlockedAchievements.contains("favorites_5")
            ),
            AchievementWithProgress(
                id = "first_note",
                name = "Заметки",
                description = "Добавьте первую заметку",
                icon = "✏️",
                current = allNotes.size,
                target = 1,
                unlocked = unlockedAchievements.contains("first_note")
            ),
            AchievementWithProgress(
                id = "notes_10",
                name = "Писатель",
                description = "Добавьте 10 заметок",
                icon = "📓",
                current = allNotes.size,
                target = 10,
                unlocked = unlockedAchievements.contains("notes_10")
            ),
            AchievementWithProgress(
                id = "section_complete",
                name = "Мастер раздела",
                description = "Изучите все слайды одного раздела",
                icon = "🏅",
                current = completedSections,
                target = 1,
                unlocked = unlockedAchievements.any { it.startsWith("section_complete_") }
            ),
            AchievementWithProgress(
                id = "all_sections",
                name = "Покоритель гистологии",
                description = "Изучите все разделы",
                icon = "👑",
                current = completedSections,
                target = totalSections.coerceAtLeast(1),
                unlocked = unlockedAchievements.contains("all_sections")
            ),
            AchievementWithProgress(
                id = "all_tests",
                name = "Тестомастер",
                description = "Пройдите 10 тестов",
                icon = "✅",
                current = testHistory.size,
                target = 10,
                unlocked = unlockedAchievements.contains("all_tests")
            ),
            AchievementWithProgress(
                id = "all_colloquiums",
                name = "Коллоквиум-босс",
                description = "Пройдите все 3 коллоквиума",
                icon = "🔥",
                current = colloquiumHistory.size,
                target = 3,
                unlocked = unlockedAchievements.contains("all_colloquiums")
            )
        )
    }

    val widthClass = LocalWindowWidthSizeClass.current
    val unlockedCount = unlockedAchievements.size
    val totalCount = allAchievements.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.achievements_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        AdaptiveContent(
            widthClass = widthClass,
            modifier = Modifier.padding(padding)
        ) {
            Column {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.achievements_progress, unlockedCount, totalCount),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        LinearProgressIndicator(
                            progress = { if (totalCount > 0) unlockedCount.toFloat() / totalCount else 0f },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (unlockedCount == totalCount) Color.Green else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = allAchievements,
                        key = { it.id }
                    ) { achievement ->
                        AchievementItem(
                            achievement = achievement,
                            isSoundEnabled = isSoundEnabled,
                            isVibrationEnabled = isVibrationEnabled
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementItem(
    achievement: AchievementWithProgress,
    isSoundEnabled: Boolean,
    isVibrationEnabled: Boolean
) {
    val context = LocalContext.current
    val view = LocalView.current

    val progress = if (achievement.target > 0) {
        (achievement.current.toFloat() / achievement.target).coerceIn(0f, 1f)
    } else {
        0f
    }
    val isUnlocked = achievement.unlocked
    val percent = (progress * 100).toInt()

    var animationPlayed by remember(isUnlocked) { mutableStateOf(false) }

    LaunchedEffect(isUnlocked) {
        if (isUnlocked && !animationPlayed) {
            if (isSoundEnabled) {
                SoundUtils.playAchievementUnlock(context)
            }
            if (isVibrationEnabled) {
                HapticUtils.performAchievementUnlock(view)
            }
            animationPlayed = true
        }
    }

    val progressColor = when {
        isUnlocked -> Color.Green
        percent >= 50 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(isUnlocked) {
        if (isUnlocked) {
            isVisible = false
            delay(100.milliseconds)
            isVisible = true
        } else {
            isVisible = true
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = if (isVisible && isUnlocked) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 300f
        )
    )

    val animatedAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(300)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .scale(animatedScale)
            .alpha(animatedAlpha)
            .clickWithFeedback { },
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = achievement.icon,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.width(40.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = achievement.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isUnlocked) "✅" else "🔒",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        color = progressColor,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                    Text(
                        text = if (isUnlocked) "100%" else "$percent%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) Color.Green else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isUnlocked) {
                    Text(
                        text = "${achievement.current} / ${achievement.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class AchievementWithProgress(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val current: Int,
    val target: Int,
    val unlocked: Boolean
)