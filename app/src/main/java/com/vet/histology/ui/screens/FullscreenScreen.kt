package com.vet.histology.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.data.model.Annotation
import com.vet.histology.ui.components.ZoomableImageWithAnnotations
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullscreenScreen(
    navController: NavController,
    imageUrl: String,
    annotations: List<Annotation>
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.slide_detail_fullscreen)) },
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
        ZoomableImageWithAnnotations(
            imageUrl = imageUrl,
            annotations = annotations,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}