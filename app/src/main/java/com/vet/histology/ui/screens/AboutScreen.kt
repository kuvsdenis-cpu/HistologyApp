package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.vet.histology.BuildConfig
import com.vet.histology.R
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Иконка приложения
            AsyncImage(
                model = R.mipmap.ic_launcher,
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(120.dp)
            )

            // Название приложения
            Text(
                text = stringResource(R.string.about_app_name),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            // Версия
            val version = try {
                BuildConfig.VERSION_NAME
            } catch (e: Exception) {
                "1.0.0"
            }
            Text(
                text = stringResource(R.string.about_version, version),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Краткое описание
            Text(
                text = stringResource(R.string.about_short_description),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Полное описание
            Text(
                text = "Интерактивный атлас по гистологии для студентов-ветеринаров. Приложение содержит более 100 гистологических препаратов с подробными описаниями, аннотированными изображениями и возможностью добавлять собственные заметки. Включает тесты с разными типами вопросов, коллоквиумы по разделам, систему достижений, статистику прогресса и генерацию PDF-сертификатов. Поддерживает адаптивные шрифты, звуковые эффекты и тактильную обратную связь, а также интерактивную карту разделов для визуализации структуры курса. Идеально подходит для подготовки к экзаменам и коллоквиумам.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Заголовок "Основные возможности"
            Text(
                text = "Основные возможности приложения:",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )

            // Список функций
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📖 Атлас – просмотр разделов и слайдов с поиском по названиям, описаниям и заметкам, голосовой поиск, история поиска", style = MaterialTheme.typography.bodyMedium)
                    Text("🧪 Тесты – проверка знаний с выбором сложности (лёгкий, средний, сложный), типы вопросов: одиночный, множественный выбор, упорядочивание", style = MaterialTheme.typography.bodyMedium)
                    Text("🎯 Коллоквиумы – симуляция устного опроса по разделам с генерацией вопросов по слайдам", style = MaterialTheme.typography.bodyMedium)
                    Text("📊 Прогресс – отслеживание изученных слайдов и статистика по разделам с цветными индикаторами и круговыми диаграммами", style = MaterialTheme.typography.bodyMedium)
                    Text("⭐ Избранное – сохранение важных слайдов для быстрого доступа", style = MaterialTheme.typography.bodyMedium)
                    Text("📜 Сертификаты – генерация PDF-сертификатов с QR-кодом и водяным знаком, возможность открытия и шаринга", style = MaterialTheme.typography.bodyMedium)
                    Text("✏️ Заметки – добавление личных комментариев к каждому слайду с поиском по заметкам", style = MaterialTheme.typography.bodyMedium)
                    Text("🏅 Достижения – игровая мотивация с открытием бейджей за прогресс, звуковое и вибрационное сопровождение", style = MaterialTheme.typography.bodyMedium)
                    Text("🔄 Сравнение слайдов – режим сравнения двух препаратов на одном экране", style = MaterialTheme.typography.bodyMedium)
                    Text("🎥 Видеоматериалы – встроенный плеер с поддержкой полноэкранного режима, сохранение прогресса просмотра, загрузка своих видео", style = MaterialTheme.typography.bodyMedium)
                    Text("🗺️ Карта разделов – интерактивная визуализация связей между разделами гистологии", style = MaterialTheme.typography.bodyMedium)
                    Text("🔊 Звук и вибрация – тактильная обратная связь при нажатиях и разблокировке достижений", style = MaterialTheme.typography.bodyMedium)
                    Text("📱 Адаптивные шрифты – настройка размера текста под предпочтения пользователя", style = MaterialTheme.typography.bodyMedium)
                    Text("🌙 Тёмная тема – улучшенная контрастность для комфортной работы в темноте", style = MaterialTheme.typography.bodyMedium)
                    Text("📦 Виджет – отображение случайного слайда из выбранного раздела на рабочем столе", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Информация о разработчике
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_developer_label),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = stringResource(R.string.about_developer_name),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${stringResource(R.string.about_email_label)}: ${stringResource(R.string.about_email_value)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${stringResource(R.string.about_license_label)}: ${stringResource(R.string.about_license_value)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Копирайт
            Text(
                text = stringResource(R.string.about_copyright),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}