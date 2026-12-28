package com.vet.histology.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.components.ImageGallery
import com.vet.histology.ui.components.TermBottomSheet
import com.vet.histology.ui.components.TermText
import com.vet.histology.ui.components.ZoomableImageWithAnnotations
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.utils.AdaptiveContent
import com.vet.histology.ui.utils.Animations
import com.vet.histology.ui.utils.Dimensions
import com.vet.histology.ui.utils.LocalWindowWidthSizeClass
import com.vet.histology.ui.viewmodel.SlideDetailViewModel
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds
import java.io.File
import java.io.FileOutputStream
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme

private val IO_DISPATCHER = Dispatchers.IO
private val MAIN_DISPATCHER = Dispatchers.Main

/**
 * Экран детального просмотра слайда.
 * Отображает изображения, видео, описание и заметки.
 *
 * @param navController Контроллер навигации
 * @param slideId ID слайда для отображения
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun SlideDetailScreen(
    navController: NavController,
    slideId: String
) {
    // Обработка специальных слайдов
    if (slideId == "glossary_launcher_slide") {
        LaunchedEffect(Unit) {
            navController.navigate(Screen.Glossary.route) {
                popUpTo(Screen.SlideDetail.passId(slideId)) { inclusive = true }
            }
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (slideId.startsWith("glossary_")) {
        LaunchedEffect(Unit) {
            navController.navigate(Screen.GlossaryDetail.passId(slideId)) {
                popUpTo(Screen.SlideDetail.passId(slideId)) { inclusive = true }
            }
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val context = LocalContext.current
    val prefs = VetApplication.prefs
    val atlasRepository = VetApplication.atlasRepository
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val viewModel: SlideDetailViewModel = viewModel(
        factory = SlideDetailViewModel.Factory(prefs)
    )

    val petManager = VetApplication.petManager

    val widthClass = LocalWindowWidthSizeClass.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val view = LocalView.current

    var showNoteDialog by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    var userImages by remember { mutableStateOf<List<String>>(emptyList()) }

    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var isVideoVisible by rememberSaveable { mutableStateOf(false) }

    var showTermBottomSheet by remember { mutableStateOf(false) }
    var selectedTerm by remember { mutableStateOf("") }
    var selectedTermDefinition by remember { mutableStateOf("") }

    LaunchedEffect(slideId) {
        viewModel.loadSlide(slideId)
        val notes = prefs.progress.getAllNotes()
        noteText = notes[slideId] ?: ""
        userImages = prefs.progress.getUserImages(slideId)
        Log.d("SlideDetail", "Загружены изображения для слайда $slideId")

        // ИСПРАВЛЕНО: передаём slideId для выдачи компонента и награды
        petManager.onSlideViewed(slideId)

        // Отмечаем слайд просмотренным (для статистики/золотого скина)
        prefs.progress.markSlideViewed(slideId)
    }

    val slide by viewModel.slide.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    val noDescriptionText = stringResource(R.string.slide_detail_no_description)
    val shareTitle = stringResource(R.string.share_slide_title)

    var currentPage by remember { mutableIntStateOf(0) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(slide) {
        if (slide != null) {
            contentVisible = false
            delay(100.milliseconds)
            contentVisible = true
        }
    }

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

    if (slide == null) {
        ShowSlideNotFound(navController, slideId)
        return
    }

    slide?.let { s ->
        val rawDescription = atlasRepository.getSlideDescription(slideId) ?: noDescriptionText
        val annotatedText = atlasRepository.addHyperlinksToText(rawDescription)

        /**
         * Обработка клика по термину для показа определения.
         */
        fun handleTermClick(term: String) {
            val definition = atlasRepository.getTermDefinition(term)
            if (definition != null) {
                selectedTerm = term
                selectedTermDefinition = definition
                showTermBottomSheet = true
            } else {
                val message = context.getString(R.string.term_not_found, term)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }

        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let { selectedUri ->
                coroutineScope.launch(IO_DISPATCHER) {
                    try {
                        val fileName = "user_img_${System.currentTimeMillis()}.jpg"
                        val outputFile = File(context.filesDir, "user_images/$slideId")
                        outputFile.mkdirs()
                        val destFile = File(outputFile, fileName)

                        context.contentResolver.openInputStream(selectedUri)?.use { input ->
                            FileOutputStream(destFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        prefs.progress.addUserImage(slideId, destFile.absolutePath)
                        withContext(MAIN_DISPATCHER) {
                            userImages = prefs.progress.getUserImages(slideId)
                            val message = context.getString(R.string.image_added)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(MAIN_DISPATCHER) {
                            val message = context.getString(R.string.image_save_error)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        /**
         * Поделиться изображением слайда.
         */
        fun shareSlideImage(imageUrl: String, shareTitle: String) {
            coroutineScope.launch(IO_DISPATCHER) {
                try {
                    val bitmap = withContext(IO_DISPATCHER) {
                        val mediaSource = com.vet.histology.data.repository.CloudContentRepository.resolveMediaPath(context, imageUrl)
                        val inputStream = when (mediaSource) {
                            is File -> mediaSource.inputStream()
                            is String -> {
                                val assetPath = mediaSource.removePrefix("file:///android_asset/")
                                context.assets.open(assetPath)
                            }
                            else -> throw IllegalArgumentException("Неизвестный тип источника: $mediaSource")
                        }
                        BitmapFactory.decodeStream(inputStream)
                    }
                    if (bitmap == null) {
                        withContext(MAIN_DISPATCHER) {
                            val message = context.getString(R.string.image_share_error)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                        return@launch
                    }
                    val cacheDir = context.cacheDir
                    val tempFile = File(cacheDir, "shared_slide_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(tempFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        out.flush()
                    }
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.file_provider",
                        tempFile
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, "Посмотрите этот препарат из атласа гистологии!")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    withContext(MAIN_DISPATCHER) {
                        context.startActivity(Intent.createChooser(shareIntent, shareTitle))
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(MAIN_DISPATCHER) {
                        val message = context.getString(R.string.error_unknown)
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Scaffold(
            topBar = {
                if (!isFullscreen) {
                    SlideDetailTopBar(
                        title = s.title,
                        slideId = slideId,
                        videoUrl = s.videoUrl,
                        isFavorite = isFavorite,
                        currentPage = currentPage,
                        images = s.images,
                        isVideoVisible = isVideoVisible,
                        onBackClick = { navController.popBackStack() },
                        onVideoClick = { isVideoVisible = !isVideoVisible },
                        onAddPhoto = { imagePickerLauncher.launch("image/*") },
                        onShare = { imageUrl ->
                            if (imageUrl != null) {
                                shareSlideImage(imageUrl, shareTitle)
                            } else {
                                Toast.makeText(context, "Нет изображения для отправки", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onNoteClick = { showNoteDialog = true },
                        onFavoriteClick = { viewModel.toggleFavorite() },
                        onFullscreenClick = { isFullscreen = true }
                    )
                }
            }
        ) { padding ->
            AdaptiveContent(
                widthClass = widthClass,
                modifier = Modifier.padding(padding)
            ) {
                SlideDetailContent(
                    isFullscreen = isFullscreen,
                    isVideoVisible = isVideoVisible,
                    slide = s,
                    userImages = userImages,
                    currentPage = currentPage,
                    contentVisible = contentVisible,
                    annotatedText = annotatedText,
                    widthClass = widthClass,
                    isLandscape = isLandscape,
                    onPageChanged = { index -> currentPage = index },
                    onFullscreenExit = { isFullscreen = false },
                    onTermClick = { term -> handleTermClick(term) },
                    context = context,
                    lifecycleOwner = lifecycleOwner,
                    prefs = prefs
                )
            }
        }

        if (showNoteDialog) {
            NoteDialog(
                noteText = noteText,
                onNoteChange = { noteText = it },
                onSave = {
                    coroutineScope.launch {
                        viewModel.saveNote(noteText)
                    }
                    showNoteDialog = false
                },
                onDismiss = { showNoteDialog = false }
            )
        }
    }

    if (showTermBottomSheet && selectedTermDefinition.isNotEmpty()) {
        TermBottomSheet(
            term = selectedTerm,
            definition = selectedTermDefinition,
            onDismiss = { showTermBottomSheet = false }
        )
    }
}

/**
 * Экран "Слайд не найден".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowSlideNotFound(
    navController: NavController,
    slideId: String
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Слайд не найден") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Слайд с ID '$slideId' не найден",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Возможно, он был удалён или перемещён",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Верхняя панель слайда с кнопками действий.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlideDetailTopBar(
    title: String,
    slideId: String,
    videoUrl: String?,
    isFavorite: Boolean,
    currentPage: Int,
    images: List<com.vet.histology.data.model.ImageData>,
    isVideoVisible: Boolean,
    onBackClick: () -> Unit,
    onVideoClick: () -> Unit,
    onAddPhoto: () -> Unit,
    onShare: (String?) -> Unit,
    onNoteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onFullscreenClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (videoUrl != null) {
                    IconButton(
                        onClick = onVideoClick,
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(
                            imageVector = if (isVideoVisible) Icons.Default.Close else Icons.Default.PlayArrow,
                            contentDescription = if (isVideoVisible)
                                stringResource(R.string.close_video)
                            else stringResource(R.string.watch_video)
                        )
                    }
                }
                IconButton(
                    onClick = onAddPhoto,
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = stringResource(R.string.add_photo))
                }
                IconButton(
                    onClick = {
                        val currentImage = images.getOrNull(currentPage)
                        onShare(currentImage?.url)
                    },
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.share_slide))
                }
                IconButton(
                    onClick = onNoteClick,
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = stringResource(R.string.slide_detail_note_title))
                }
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .clickWithFeedback { }
                        .animateContentSize(animationSpec = spring())
                ) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(R.string.favorites_title),
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onFullscreenClick,
                    modifier = Modifier.clickWithFeedback { }
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = stringResource(R.string.slide_detail_fullscreen))
                }
            }
        }
    }
}

/**
 * Основное содержимое слайда.
 */
@Composable
private fun SlideDetailContent(
    isFullscreen: Boolean,
    isVideoVisible: Boolean,
    slide: com.vet.histology.data.model.Slide,
    userImages: List<String>,
    currentPage: Int,
    contentVisible: Boolean,
    annotatedText: String,
    widthClass: WindowWidthSizeClass,
    isLandscape: Boolean,
    onPageChanged: (Int) -> Unit,
    onFullscreenExit: () -> Unit,
    onTermClick: (String) -> Unit,
    context: android.content.Context,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    prefs: com.vet.histology.data.datastore.PreferencesManager
) {
    if (isFullscreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            val currentImage = slide.images.getOrNull(currentPage)
            if (currentImage != null) {
                ZoomableImageWithAnnotations(
                    imageUrl = currentImage.url,
                    annotations = currentImage.annotations,
                    modifier = Modifier.fillMaxSize()
                )
            }
            IconButton(
                onClick = onFullscreenExit,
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
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            val imageHeight = when {
                isLandscape -> Dimensions.imageHeightLandscape
                widthClass == WindowWidthSizeClass.Expanded -> Dimensions.imageHeightXL
                widthClass == WindowWidthSizeClass.Medium -> Dimensions.imageHeightLarge
                else -> Dimensions.imageHeightMedium
            }

            val totalImages = slide.images.size + userImages.size

            if (totalImages > 0) {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = Animations.fadeIn + Animations.scaleIn,
                    exit = Animations.fadeOut
                ) {
                    ImageGallery(
                        originalImages = slide.images,
                        userImages = userImages,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(imageHeight),
                        onPageChanged = onPageChanged
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(Dimensions.paddingExtraLarge))
            }

            if (isVideoVisible && slide.videoUrl != null) {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = Animations.fadeIn + Animations.slideIn,
                    exit = Animations.fadeOut
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimensions.paddingExtraLarge)
                            .animateContentSize(animationSpec = Animations.defaultTween),
                        elevation = CardDefaults.cardElevation(Dimensions.cardElevation)
                    ) {
                        Column {
                            val exoPlayer = remember {
                                    // скачать видео в фоне, если ещё нет
                                    kotlinx.coroutines.GlobalScope.launch(
                                        kotlinx.coroutines.Dispatchers.IO
                                    ) {
                                        com.vet.histology.data.repository.CloudContentRepository
                                            .ensureFile(context, slide.videoUrl)
                                    }

                                ExoPlayer.Builder(context).build().apply {
                                    try {
                                        val localFile = com.vet.histology.data.repository.CloudContentRepository
                                            .localFile(context, slide.videoUrl)
                                        val uri = if (localFile != null) {
                                            Uri.fromFile(localFile)
                                        } else {
                                            Uri.parse("https://storage.yandexcloud.net/histology-content/${slide.videoUrl}")
                                        }
                                        setMediaItem(MediaItem.fromUri(uri))
                                        prepare()
                                        Log.d("SlideDetailVideo", "Видео загружено: ${slide.videoUrl}")
                                    } catch (e: Exception) {
                                        Log.e("SlideDetailVideo", "Ошибка загрузки видео: ${e.message}")
                                        Toast.makeText(context, "Не удалось загрузить видео", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }

                            LaunchedEffect(slide.id) {
                                val savedPosition = prefs.progress.getVideoPosition(slide.id)
                                if (savedPosition > 0) {
                                    exoPlayer.seekTo(savedPosition)
                                }
                            }

                            LaunchedEffect(slide.id) {
                                while (true) {
                                    delay(5000L)
                                    if (exoPlayer.isPlaying) {
                                        val position = exoPlayer.currentPosition
                                        if (position > 0) {
                                            prefs.progress.saveVideoPosition(slide.id, position)
                                        }
                                    }
                                }
                            }

                            DisposableEffect(slide.id) {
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
                                    exoPlayer.release()
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        PlayerView(ctx).apply {
                                            player = exoPlayer
                                            useController = true
                                            layoutParams = android.view.ViewGroup.LayoutParams(
                                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.TopEnd
                            ) {
                                IconButton(
                                    onClick = {
                                        exoPlayer.pause()
                                    },
                                    modifier = Modifier.clickWithFeedback { }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_video))
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = contentVisible,
                enter = Animations.fadeIn + Animations.slideIn,
                exit = Animations.fadeOut
            ) {
                val fontSize = when (widthClass) {
                    WindowWidthSizeClass.Expanded -> 22.sp
                    WindowWidthSizeClass.Medium -> 20.sp
                    else -> Dimensions.fontSizeBody
                }

                val sections = remember(annotatedText) {
                    annotatedText.split("\\n\\n".toRegex()).filter { it.isNotBlank() }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimensions.paddingExtraLarge),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    sections.forEach { sectionText ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(animationSpec = Animations.defaultTween),
                            elevation = CardDefaults.cardElevation(Dimensions.cardElevation)
                        ) {
                            TermText(
                                text = sectionText,
                                onTermClick = onTermClick,
                                fontSize = fontSize,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Dimensions.paddingExtraLarge)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Диалог для создания и редактирования заметок.
 */
@Composable
private fun NoteDialog(
    noteText: String,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.slide_detail_note_title)) },
        text = {
            OutlinedTextField(
                value = noteText,
                onValueChange = onNoteChange,
                placeholder = { Text(stringResource(R.string.slide_detail_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        },
        confirmButton = {
            Button(
                onClick = onSave,
                modifier = Modifier.clickWithFeedback { }
            ) {
                Text(stringResource(R.string.slide_detail_save_note))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.clickWithFeedback { }
            ) {
                Text(stringResource(R.string.slide_detail_cancel))
            }
        }
    )
}