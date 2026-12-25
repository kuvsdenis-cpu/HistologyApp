import os

ROOT = os.path.dirname(os.path.abspath(__file__))
MAIN = os.path.join(ROOT, "app", "src", "main", "java", "com", "vet", "histology",
                    "ui", "screens", "MainScreen.kt")

FULL_CONTENT = r'''package com.vet.histology.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.components.ShimmerList
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.Animations
import com.vet.histology.ui.utils.Dimensions
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository
    val isLoading by atlasRepository.isLoading.collectAsState()
    val loadError by atlasRepository.loadError.collectAsState()
    val widthClass = LocalWindowWidthSizeClass.current

    var viewedCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    var progressVisible by remember { mutableStateOf(false) }

    LaunchedEffect(totalCount) {
        if (totalCount > 0) {
            delay(300.milliseconds)
            progressVisible = true
        }
    }

    LaunchedEffect(Unit) {
        if (atlasRepository.sections.value.isEmpty() && loadError == null) {
            atlasRepository.loadDataAsync()
        }
    }

    LaunchedEffect(Unit) {
        prefs.progress.getViewedSlidesFlow().collect { viewed ->
            viewedCount = viewed.size
            totalCount = atlasRepository.getAllSlides().size
        }
    }

    LaunchedEffect(Unit) {
        totalCount = atlasRepository.getAllSlides().size
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { navController.navigate(Screen.Search.route) },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = stringResource(R.string.search_description)
                        )
                    }
                }
            }
        }
    ) { padding ->
        AdaptiveContent(
            widthClass = widthClass,
            modifier = Modifier.padding(padding)
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ShimmerList()
                    }
                }
                loadError != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.main_error_loading),
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = loadError ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    atlasRepository.loadDataAsync(force = true)
                                }
                            },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Text(stringResource(R.string.main_retry))
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(Dimensions.paddingExtraLarge),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (totalCount > 0) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (progressVisible) 1f else 0f)
                                    .animateContentSize(animationSpec = Animations.defaultTween),
                                elevation = CardDefaults.cardElevation(Dimensions.cardElevation),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(Dimensions.paddingExtraLarge),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.main_progress_label,
                                            viewedCount,
                                            totalCount
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
                                    LinearProgressIndicator(
                                        progress = { if (totalCount > 0) viewedCount.toFloat() / totalCount else 0f },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(Dimensions.paddingMedium))
                        }

                        // 💜 КНОПКА ПОДДЕРЖКИ С WEBVIEW (iframe ЮMoney)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(animationSpec = Animations.defaultTween),
                            elevation = CardDefaults.cardElevation(4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(Dimensions.paddingExtraLarge),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFF9C27B0),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "Поддержать проект",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "Помогите развивать приложение",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                AndroidView(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp),
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            webViewClient = WebViewClient()
                                            val htmlContent = """
                                                <!DOCTYPE html>
                                                <html>
                                                <head>
                                                    <meta charset="UTF-8">
                                                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                                    <style>
                                                        body { margin: 0; padding: 0; display: flex; justify-content: center; align-items: center; }
                                                    </style>
                                                </head>
                                                <body>
                                                    <iframe src="https://yoomoney.ru/quickpay/fundraise/button?billNumber=1MACPA651PD.261221&"
                                                            width="330"
                                                            height="50"
                                                            frameborder="0"
                                                            allowtransparency="true"
                                                            scrolling="no">
                                                    </iframe>
                                                </body>
                                                </html>
                                            """.trimIndent()
                                            loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                                        }
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(Dimensions.paddingMedium))

                        MainSection(
                            title = stringResource(R.string.main_section_training),
                            buttons = listOf(
                                MainButtonData(
                                    text = stringResource(R.string.main_button_atlas),
                                    route = Screen.SectionList.route,
                                    color = Color(0xFF4CAF50)
                                ),
                                MainButtonData(
                                    text = "📚 Лекции",
                                    route = Screen.LecturesList.route,
                                    color = Color(0xFF3F51B5)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_favorites),
                                    route = Screen.Favorites.route,
                                    color = Color(0xFFE91E63)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_concept_map),
                                    route = Screen.ConceptMap.route,
                                    color = Color(0xFF3F51B5)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_glossary),
                                    route = Screen.Glossary.route,
                                    color = Color(0xFF9C27B0)
                                )
                            ),
                            onButtonClick = { navController.navigate(it.route) }
                        )

                        MainSection(
                            title = stringResource(R.string.main_section_testing),
                            buttons = listOf(
                                MainButtonData(
                                    text = stringResource(R.string.main_button_quiz),
                                    route = Screen.Quiz.route,
                                    color = Color(0xFF2196F3)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_colloquium),
                                    route = Screen.ColloquiumList.route,
                                    color = Color(0xFFFF9800)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_history),
                                    route = Screen.History.route,
                                    color = Color(0xFF9C27B0)
                                )
                            ),
                            onButtonClick = { navController.navigate(it.route) }
                        )

                        MainSection(
                            title = stringResource(R.string.main_section_progress),
                            buttons = listOf(
                                MainButtonData(
                                    text = stringResource(R.string.main_button_statistics),
                                    route = Screen.Statistics.route,
                                    color = Color(0xFF607D8B)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_achievements),
                                    route = Screen.Achievements.route,
                                    color = Color(0xFFFFC107)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_certificates),
                                    route = Screen.CertificatesList.route,
                                    color = Color(0xFF00BCD4)
                                ),
                                MainButtonData(
                                    text = stringResource(R.string.main_button_settings),
                                    route = Screen.Settings.route,
                                    color = Color(0xFF795548)
                                )
                            ),
                            onButtonClick = { navController.navigate(it.route) }
                        )

                        MainSection(
                            title = "🧬 HistoPet",
                            buttons = listOf(
                                MainButtonData(
                                    text = "🐾 Мой питомец",
                                    icon = Icons.Outlined.Favorite,
                                    route = Screen.Pet.route,
                                    color = Color(0xFF9C27B0)
                                ),
                                MainButtonData(
                                    text = "🔤 Филворды",
                                    route = Screen.Filword.route,
                                    color = Color(0xFF009688)
                                ),
                                MainButtonData(
                                    text = "📖 ГистоКвест",
                                    route = Screen.Quest.route,
                                    color = Color(0xFF673AB7)
                                ),
                                MainButtonData(
                                    text = "📖 Квест: Глава 2",
                                    route = Screen.QuestChapter2.route,
                                    color = Color(0xFF512DA8)
                                ),
                                MainButtonData(
                                    text = "📖 Квест: Глава 3",
                                    route = Screen.QuestChapter3.route,
                                    color = Color(0xFF303F9F)
                                ),
                                MainButtonData(
                                    text = "🎯 Микро-тест",
                                    route = Screen.MicroQuiz.route,
                                    color = Color(0xFFE91E63)
                                ),
                                MainButtonData(
                                    text = "🃏 Пары",
                                    route = Screen.PairsGame.route,
                                    color = Color(0xFF00BCD4)
                                ),
                                MainButtonData(
                                    text = "🧩 Гисто-пазл",
                                    route = Screen.SequenceGame.route,
                                    color = Color(0xFFFF5722)
                                ),
                                MainButtonData(
                                    text = "🎨 Раскраска",
                                    route = Screen.ColoringGame.route,
                                    color = Color(0xFFAB47BC)
                                ),
                                MainButtonData(
                                    text = "🏃 Раннер",
                                    route = Screen.RunnerGame.route,
                                    color = Color(0xFF26A69A)
                                ),
                                MainButtonData(
                                    text = "🧩 Классический пазл",
                                    route = Screen.JigsawPuzzle.route,
                                    color = Color(0xFF8E24AA)
                                )
                            ),
                            onButtonClick = { navController.navigate(it.route) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MainSection(
    title: String,
    buttons: List<MainButtonData>,
    onButtonClick: (MainButtonData) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        val columns = when (LocalWindowWidthSizeClass.current) {
            WindowWidthSizeClass.Expanded -> 3
            WindowWidthSizeClass.Medium -> 2
            else -> 1
        }
        val rows = buttons.chunked(columns)
        for (row in rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (data in row) {
                    MainButton(
                        data = data,
                        onClick = { onButtonClick(data) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class MainButtonData(
    val text: String,
    val icon: ImageVector? = null,
    val route: String,
    val color: Color
)

@Composable
private fun MainButton(
    data: MainButtonData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 400f
        ),
        label = "button_scale"
    )
    Card(
        modifier = modifier
            .height(72.dp)
            .scale(scale)
            .clickWithFeedback(onClick = onClick)
            .animateContentSize(animationSpec = Animations.defaultTween),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 6.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            if (data.icon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(data.color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        data.icon,
                        contentDescription = null,
                        tint = data.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            } else {
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = data.text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
'''

os.makedirs(os.path.dirname(MAIN), exist_ok=True)

with open(MAIN, "w", encoding="utf-8") as f:
    f.write(FULL_CONTENT)

print("✅ MainScreen.kt полностью перезаписан")
print("\nСтруктура файла:")
print("  1. Прогресс-бар изучения атласа")
print("  2. 💜 Кнопка «Поддержать проект» с WebView (iframe ЮMoney)")
print("  3. 📚 Обучение (атлас, лекции, избранное, карта, глоссарий)")
print("  4. 📝 Тестирование (квиз, коллоквиум, история)")
print("  5. 📊 Прогресс (статистика, достижения, сертификаты, настройки)")
print("  6. 🧬 HistoPet (питомец + 11 игровых кнопок)")
print("\nДальше: .\\gradlew assembleDebug")