package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Help
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructionsScreen(navController: NavController) {
    val widthClass = LocalWindowWidthSizeClass.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.instructions_title)) },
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.instructions_welcome),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.instructions_welcome_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Collections,
                        title = stringResource(R.string.instructions_atlas_title),
                        steps = listOf(
                            stringResource(R.string.instructions_atlas_desc)
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = "🔗 Термины",
                        steps = listOf(
                            "В описаниях слайдов выделены термины синим цветом",
                            "Нажмите на выделенный термин — откроется всплывающая подсказка",
                            "Все термины собраны в разделе \"Словарь терминов\""
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.EditNote,
                        title = "✏️ Заметки",
                        steps = listOf(
                            "Нажмите на иконку ✏️ на экране слайда",
                            "Введите текст заметки и сохраните",
                            "Заметки сохраняются и доступны при повторном открытии слайда"
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Favorite,
                        title = "⭐ Избранное",
                        steps = listOf(
                            "Нажмите на иконку ❤️ на экране слайда",
                            "Слайд сохранится в раздел \"Избранное\"",
                            "Быстрый доступ к важным препаратам"
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Quiz,
                        title = stringResource(R.string.instructions_quiz_title),
                        steps = listOf(
                            stringResource(R.string.instructions_quiz_desc)
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.People,
                        title = stringResource(R.string.instructions_colloquium_title),
                        steps = listOf(
                            stringResource(R.string.instructions_colloquium_desc)
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Star,
                        title = "🏅 Достижения",
                        steps = listOf(
                            "Зарабатывайте бейджи за прогресс",
                            "Отслеживайте свои успехи",
                            "Игровая мотивация для изучения"
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Verified,
                        title = stringResource(R.string.instructions_certificates_title),
                        steps = listOf(
                            stringResource(R.string.instructions_certificates_desc)
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Search,
                        title = "🔍 Поиск",
                        steps = listOf(
                            "Нажмите на иконку 🔍 на главном экране",
                            "Поиск по названиям слайдов и заметкам",
                            "Голосовой поиск для быстрого доступа"
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.Settings,
                        title = "⚙️ Настройки",
                        steps = listOf(
                            "Тёмная тема для комфортной работы",
                            "Адаптивный размер шрифта",
                            "Звук и вибрация при нажатиях"
                        )
                    )
                }

                item {
                    InstructionSection(
                        icon = Icons.Outlined.BarChart,
                        title = stringResource(R.string.instructions_progress_title),
                        steps = listOf(
                            stringResource(R.string.instructions_progress_desc)
                        )
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.instructions_tips_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.instructions_tips_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun InstructionSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    steps: List<String>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickWithFeedback { },
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            steps.forEach { step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}