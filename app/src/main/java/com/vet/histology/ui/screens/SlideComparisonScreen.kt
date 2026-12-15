package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.data.model.Slide
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlideComparisonScreen(
    navController: NavController,
    slideId1: String,
    slideId2: String
) {
    val atlasRepository = VetApplication.atlasRepository
    val slide1 = atlasRepository.getSlideById(slideId1)
    val slide2 = atlasRepository.getSlideById(slideId2)

    val widthClass = LocalWindowWidthSizeClass.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сравнение слайдов") },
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
            if (slide1 == null || slide2 == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Один из слайдов не найден")
                }
                return@AdaptiveContent
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Слайд 1 из 2",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                ComparisonSlideCard(
                    slide = slide1,
                    title = "Слайд 1",
                    onRemove = {
                        navController.popBackStack()
                    },
                    showRemoveButton = true
                )

                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Слайд 2 из 2",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                ComparisonSlideCard(
                    slide = slide2,
                    title = "Слайд 2",
                    onRemove = {
                        navController.popBackStack()
                    },
                    showRemoveButton = true
                )

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickWithFeedback { }
                ) {
                    Text("Назад к списку")
                }
            }
        }
    }
}

@Composable
private fun ComparisonSlideCard(
    slide: Slide,
    title: String,
    onRemove: () -> Unit,
    showRemoveButton: Boolean = true
) {
    val description = VetApplication.atlasRepository.getSlideDescription(slide.id)
        ?: "Описание отсутствует"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clickWithFeedback { },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (showRemoveButton) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Убрать из сравнения",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = slide.title,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (slide.images.isNotEmpty()) {
                AsyncImage(
                    model = "file:///android_asset/images/${slide.images.first().url}",
                    contentDescription = slide.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(bottom = 8.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет изображения", style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}