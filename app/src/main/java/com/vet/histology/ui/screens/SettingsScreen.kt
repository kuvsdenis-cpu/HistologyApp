package com.vet.histology.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.BuildConfig
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.auth.AuthManager
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.viewmodel.SettingsViewModel
import com.vet.histology.utils.ReminderScheduler
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = VetApplication.prefs
    val userName by prefs.user.getUserNameFlow().collectAsState(initial = "")

    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(prefs)
    )

    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val fontScale by viewModel.fontScale.collectAsState()
    val isSoundEnabled by viewModel.isSoundEnabled.collectAsState()

    val isReminderEnabled by viewModel.isReminderEnabled.collectAsState()
    val isAchievementNotificationEnabled by viewModel.isAchievementNotificationEnabled.collectAsState()
    val isUpdateNotificationEnabled by viewModel.isUpdateNotificationEnabled.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }

    val authManager = remember { AuthManager(context) }
    val isLoggedIn = authManager.isLoggedIn()
    val listState = rememberLazyListState()

    val appVersion = try {
        BuildConfig.VERSION_NAME
    } catch (_: Exception) {
        "1.0.0"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ===== 1. ВНЕШНИЙ ВИД =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_appearance),
                    icon = Icons.Default.Palette
                ) {
                    SettingsRow(
                        icon = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                        title = stringResource(R.string.settings_dark_theme),
                        trailing = {
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { viewModel.setDarkTheme(it) },
                                modifier = Modifier.clickWithFeedback { }
                            )
                        }
                    )

                    HorizontalDivider()

                    SettingsRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.settings_theme_scheme),
                        subtitle = stringResource(R.string.settings_theme_scheme_desc),
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { navController.navigate(Screen.ThemeSettings.route) }
                    )

                    HorizontalDivider()

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        val fontLabel = when (fontScale) {
                            0.85f -> stringResource(R.string.settings_font_small)
                            1.0f -> stringResource(R.string.settings_font_medium)
                            1.15f -> stringResource(R.string.settings_font_large)
                            else -> stringResource(R.string.settings_font_medium)
                        }

                        SettingsRow(
                            icon = Icons.Default.TextFields,
                            title = stringResource(R.string.settings_font_size),
                            trailing = {
                                Text(
                                    text = fontLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = fontScale == 0.85f,
                                onClick = { viewModel.setFontScale(0.85f) },
                                label = { Text("A") },
                                modifier = Modifier.weight(1f).clickWithFeedback { }
                            )
                            FilterChip(
                                selected = fontScale == 1.0f,
                                onClick = { viewModel.setFontScale(1.0f) },
                                label = { Text("A", style = MaterialTheme.typography.titleMedium) },
                                modifier = Modifier.weight(1f).clickWithFeedback { }
                            )
                            FilterChip(
                                selected = fontScale == 1.15f,
                                onClick = { viewModel.setFontScale(1.15f) },
                                label = { Text("A", style = MaterialTheme.typography.headlineSmall) },
                                modifier = Modifier.weight(1f).clickWithFeedback { }
                            )
                        }
                    }
                }
            }

            // ===== 2. ЗВУК =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_sound),
                    icon = Icons.AutoMirrored.Filled.VolumeUp
                ) {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = stringResource(R.string.settings_sound_effects),
                        subtitle = stringResource(R.string.settings_sound_desc),
                        trailing = {
                            Switch(
                                checked = isSoundEnabled,
                                onCheckedChange = { viewModel.setSoundEnabled(it) },
                                modifier = Modifier.clickWithFeedback { }
                            )
                        }
                    )
                }
            }

            // ===== 3. УВЕДОМЛЕНИЯ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_notifications),
                    icon = Icons.Default.Notifications
                ) {
                    SettingsRow(
                        icon = Icons.Default.NotificationsActive,
                        title = stringResource(R.string.settings_reminders),
                        subtitle = stringResource(R.string.settings_reminders_desc),
                        trailing = {
                            Switch(
                                checked = isReminderEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.setReminderEnabled(enabled)
                                    if (enabled) {
                                        ReminderScheduler.scheduleReminder(context)
                                    } else {
                                        ReminderScheduler.cancelReminder(context)
                                    }
                                },
                                modifier = Modifier.clickWithFeedback { }
                            )
                        }
                    )

                    HorizontalDivider()

                    SettingsRow(
                        icon = Icons.Default.Star,
                        title = stringResource(R.string.settings_achievements_notifications),
                        subtitle = stringResource(R.string.settings_achievements_desc),
                        trailing = {
                            Switch(
                                checked = isAchievementNotificationEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.setAchievementNotificationEnabled(enabled)
                                },
                                modifier = Modifier.clickWithFeedback { }
                            )
                        }
                    )

                    HorizontalDivider()

                    SettingsRow(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.settings_updates_notifications),
                        subtitle = stringResource(R.string.settings_updates_desc),
                        trailing = {
                            Switch(
                                checked = isUpdateNotificationEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.setUpdateNotificationEnabled(enabled)
                                },
                                modifier = Modifier.clickWithFeedback { }
                            )
                        }
                    )
                }
            }

            // ===== 4. ПРОФИЛЬ И ДАННЫЕ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_profile_data),
                    icon = Icons.Default.Person
                ) {
                    SettingsRow(
                        icon = Icons.Default.Badge,
                        title = stringResource(R.string.settings_name),
                        subtitle = userName.takeIf { it.isNotBlank() } ?: stringResource(R.string.settings_name_not_specified),
                        trailing = null
                    )

                    HorizontalDivider()

                    SettingsRow(
                        icon = Icons.Default.Person,
                        title = if (isLoggedIn) stringResource(R.string.settings_sync_profile) else stringResource(R.string.settings_login_yandex),
                        subtitle = if (isLoggedIn) stringResource(R.string.settings_sync_active) else stringResource(R.string.settings_login_desc),
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { navController.navigate(Screen.Profile.route) }
                    )
                }
            }

            // ===== 5. ВИДЖЕТ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_widget),
                    icon = Icons.Default.Widgets
                ) {
                    SettingsRow(
                        icon = Icons.Default.Widgets,
                        title = stringResource(R.string.settings_widget),
                        subtitle = stringResource(R.string.widget_settings_desc),
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { navController.navigate(Screen.WidgetSettings.route) }
                    )
                }
            }

            // ===== 6. ИНСТРУКЦИЯ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_help),
                    icon = Icons.AutoMirrored.Outlined.Help
                ) {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Outlined.Help,
                        title = stringResource(R.string.settings_instructions),
                        subtitle = stringResource(R.string.settings_instructions_desc),
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { navController.navigate(Screen.Instructions.route) }
                    )
                }
            }

            // ===== 7. О ПРИЛОЖЕНИИ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_about),
                    icon = Icons.Default.Info
                ) {
                    SettingsRow(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.settings_about),
                        subtitle = stringResource(R.string.settings_version, appVersion),
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { navController.navigate(Screen.About.route) }
                    )
                }
            }

            // ===== 8. ОПАСНЫЕ ДЕЙСТВИЯ =====
            item {
                SettingsCard(
                    title = stringResource(R.string.settings_dangerous_actions),
                    icon = Icons.Default.Warning,
                    isDangerous = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_clear_progress),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = stringResource(R.string.settings_clear_progress_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { showClearDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickWithFeedback { }
                        ) {
                            Text(stringResource(R.string.settings_clear_progress_button))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showClearDialog) {
        var clearViewed by remember { mutableStateOf(true) }
        var clearFavorites by remember { mutableStateOf(true) }
        var clearNotes by remember { mutableStateOf(true) }
        var clearQuiz by remember { mutableStateOf(true) }
        var clearColloquium by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.settings_clear_dialog_title)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.settings_clear_dialog_select),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = clearViewed,
                            onCheckedChange = { clearViewed = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.clickWithFeedback { }
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_viewed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = clearFavorites,
                            onCheckedChange = { clearFavorites = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.clickWithFeedback { }
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_favorites),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = clearNotes,
                            onCheckedChange = { clearNotes = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.clickWithFeedback { }
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_notes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = clearQuiz,
                            onCheckedChange = { clearQuiz = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.clickWithFeedback { }
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_quiz),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = clearColloquium,
                            onCheckedChange = { clearColloquium = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.clickWithFeedback { }
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_colloquium),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (clearViewed) prefs.progress.clearViewedSlides()
                            if (clearFavorites) prefs.progress.clearFavorites()
                            if (clearNotes) prefs.progress.clearNotes()
                            if (clearQuiz) {
                                prefs.quiz.clearQuizHistory()
                                prefs.quiz.clearCachedQuestions()
                            }
                            if (clearColloquium) prefs.quiz.clearColloquiumHistory()
                            val message = context.getString(R.string.settings_progress_cleared)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Text(stringResource(R.string.settings_clear_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearDialog = false },
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Text(stringResource(R.string.settings_clear_dialog_cancel))
                }
            }
        )
    }
}

// ===== ВСПОМОГАТЕЛЬНЫЕ КОМПОНЕНТЫ =====

@Composable
fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDangerous: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDangerous)
                MaterialTheme.colorScheme.errorContainer
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDangerous) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDangerous) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            content()
        }
    }
}

@Composable
fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit = {},
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickWithFeedback(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = titleColor,
            modifier = Modifier.size(24.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        trailing?.invoke()
    }
}