// WidgetSettingsScreen.kt
package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.ui.viewmodel.WidgetSettingsViewModel
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetSettingsScreen(navController: NavController) {
    val context = navController.context
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository
    val sections by atlasRepository.sections.collectAsState()

    val viewModel: WidgetSettingsViewModel = viewModel(
        factory = WidgetSettingsViewModel.Factory(
            prefs = prefs,
            appContext = context.applicationContext
        )
    )

    val selectedSectionId by viewModel.selectedSectionId.collectAsState()
    val refreshInterval by viewModel.refreshInterval.collectAsState()
    val widthClass = LocalWindowWidthSizeClass.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widget_settings_title)) },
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.widget_settings_select_section), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.widget_settings_desc), style = MaterialTheme.typography.bodySmall)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickWithFeedback { viewModel.selectSection(null) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedSectionId == null,
                                    onClick = { viewModel.selectSection(null) }
                                )
                                Text(stringResource(R.string.widget_settings_all_sections), modifier = Modifier.padding(start = 8.dp))
                            }

                            sections.forEach { section ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickWithFeedback { viewModel.selectSection(section.id) }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedSectionId == section.id,
                                        onClick = { viewModel.selectSection(section.id) }
                                    )
                                    Text(section.title, modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.widget_settings_refresh_interval), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.widget_settings_refresh_desc), style = MaterialTheme.typography.bodySmall)

                            val intervals = listOf(1, 3, 6, 12, 24, 48)
                            intervals.forEach { hours ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickWithFeedback { viewModel.selectInterval(hours) }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = refreshInterval == hours,
                                        onClick = { viewModel.selectInterval(hours) }
                                    )
                                    Text(
                                        when (hours) {
                                            1 -> stringResource(R.string.widget_settings_interval_hourly)
                                            3 -> stringResource(R.string.widget_settings_interval_3h)
                                            6 -> stringResource(R.string.widget_settings_interval_6h)
                                            12 -> stringResource(R.string.widget_settings_interval_12h)
                                            24 -> stringResource(R.string.widget_settings_interval_daily)
                                            48 -> stringResource(R.string.widget_settings_interval_2days)
                                            else -> "$hours часов"
                                        },
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            viewModel.applySettings()
                            navController.popBackStack()
                        },
                        modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                    ) {
                        Text(stringResource(R.string.widget_settings_apply))
                    }
                }
            }
        }
    }
}