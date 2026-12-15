package com.vet.histology.ui.screens

import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    navController: NavController,
    slideId: String
) {
    val context = LocalContext.current
    val view = LocalView.current
    val atlasRepository = VetApplication.atlasRepository
    val prefs = VetApplication.prefs
    val coroutineScope = rememberCoroutineScope()

    val slide = remember(slideId) { atlasRepository.getSlideById(slideId) }
    var userVideos by remember { mutableStateOf(emptyList<String>()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }

    val isDarkTheme = isSystemInDarkTheme()

    LaunchedEffect(isFullscreen, isDarkTheme) {
        val window = (view.context as androidx.activity.ComponentActivity).window
        val insetsController = WindowCompat.getInsetsController(window, view)
        if (isFullscreen) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        } else {
            WindowCompat.setDecorFitsSystemWindows(window, true)
            insetsController.isAppearanceLightStatusBars = !isDarkTheme
            insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            slide?.videoUrl?.let { url ->
                try {
                    val uri = Uri.parse("asset:///$url")
                    val mediaItem = MediaItem.fromUri(uri)
                    setMediaItem(mediaItem)
                    prepare()
                    Log.d("VideoDetail", "Видео загружено: $url")
                } catch (e: Exception) {
                    Log.e("VideoDetail", "Ошибка загрузки видео: ${e.message}")
                    val message = context.getString(R.string.video_loading)
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(slideId) {
        val savedPosition = prefs.progress.getVideoPosition(slideId)
        if (savedPosition > 0) {
            exoPlayer.seekTo(savedPosition)
            currentPosition = savedPosition
        }
    }

    LaunchedEffect(slideId) {
        while (true) {
            delay(5000L)
            if (exoPlayer.isPlaying) {
                val position = exoPlayer.currentPosition
                if (position > 0) {
                    prefs.progress.saveVideoPosition(slideId, position)
                    currentPosition = position
                }
            }
        }
    }

    DisposableEffect(slideId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    coroutineScope.launch {
                        val position = exoPlayer.currentPosition
                        if (position > 0) {
                            prefs.progress.saveVideoPosition(slideId, position)
                        }
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                Lifecycle.Event.ON_DESTROY -> exoPlayer.release()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                try {
                    val fileName = "user_video_${System.currentTimeMillis()}.mp4"
                    val outputFile = File(context.filesDir, "user_videos/$slideId")
                    outputFile.mkdirs()
                    val destFile = File(outputFile, fileName)

                    context.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    prefs.progress.addUserVideo(slideId, destFile.absolutePath)
                    userVideos = prefs.progress.getUserVideos(slideId)
                    exoPlayer.setMediaItem(MediaItem.fromUri(Uri.fromFile(destFile)))
                    exoPlayer.prepare()
                    exoPlayer.play()
                    Toast.makeText(context, "Видео добавлено", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    val message = context.getString(R.string.video_save_error)
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(slideId) {
        userVideos = prefs.progress.getUserVideos(slideId)
    }

    Scaffold(
        topBar = {
            if (!isFullscreen) {
                TopAppBar(
                    title = { Text(slide?.title ?: stringResource(R.string.video_detail_title)) },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { isFullscreen = true },
                            modifier = Modifier.clickWithFeedback { }
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = stringResource(R.string.slide_detail_fullscreen))
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isFullscreen) PaddingValues(0.dp) else padding)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                },
                modifier = if (isFullscreen) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(16.dp)
                }
            )

            if (isFullscreen) {
                IconButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .clickWithFeedback { }
                ) {
                    Icon(
                        Icons.Default.FullscreenExit,
                        contentDescription = stringResource(R.string.exit_fullscreen),
                        tint = Color.White
                    )
                }
            }

            if (!isFullscreen) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    slide?.let {
                        val description = atlasRepository.getSlideDescription(slide.id)
                        if (!description.isNullOrEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Text(
                                    text = description,
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    Button(
                        onClick = { videoPickerLauncher.launch("video/*") },
                        modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                    ) {
                        Text(stringResource(R.string.video_upload))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (userVideos.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.your_videos_label),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        userVideos.forEach { path ->
                            Text(
                                text = File(path).name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickWithFeedback {
                                        val uri = Uri.fromFile(File(path))
                                        exoPlayer.setMediaItem(MediaItem.fromUri(uri))
                                        exoPlayer.prepare()
                                        exoPlayer.play()
                                    }
                                    .padding(8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.video_position_label, currentPosition / 1000),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}