package com.vet.histology.widget

import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.widget.RemoteViews
import com.vet.histology.R
import com.vet.histology.VetApplication
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds
import com.vet.histology.data.repository.CloudContentRepository

class WidgetUpdateService : Service() {

    private var serviceHandler: Handler? = null

    override fun onCreate() {
        super.onCreate()
        val thread = HandlerThread("WidgetUpdateService", android.os.Process.THREAD_PRIORITY_BACKGROUND)
        thread.start()
        serviceHandler = Handler(thread.looper)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceHandler?.post {
            updateWidget()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun updateWidget() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = VetApplication.prefs
                val atlasRepository = VetApplication.atlasRepository

                // Если данные ещё не загружены, загружаем и ждём
                if (atlasRepository.sections.value.isEmpty()) {
                    atlasRepository.loadDataAsync(force = false)
                    // Ждём загрузки с таймаутом 5 секунд
                    withTimeoutOrNull(5000) {
                        atlasRepository.sections.first { it.isNotEmpty() }
                    }
                }

                val selectedSectionId = prefs.widget.getWidgetSectionFlow().first()

                val filteredSlides = if (selectedSectionId != null) {
                    atlasRepository.getSlidesFromSection(selectedSectionId)
                } else {
                    atlasRepository.getAllSlides()
                }

                val randomSlide = filteredSlides.randomOrNull()
                val imageUrl = randomSlide?.images?.firstOrNull()?.url

                if (imageUrl != null) {
                    withContext(Dispatchers.Main) {
                        try {
                            val appWidgetManager = AppWidgetManager.getInstance(this@WidgetUpdateService)
                            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                                ComponentName(this@WidgetUpdateService, SlideWidgetProvider::class.java)
                            )

                            if (appWidgetIds.isNotEmpty()) {
                                val views = RemoteViews(packageName, R.layout.widget_layout)

                                val localFile = com.vet.histology.data.repository.CloudContentRepository.localFile(this@WidgetUpdateService, "images/$imageUrl")
                val inputStream = if (localFile != null) {
                    localFile.inputStream()
                } else {
                    assets.open("images/$imageUrl")
                }
                                val options = BitmapFactory.Options().apply {
                                    inSampleSize = 2
                                }
                                val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                                if (bitmap != null) {
                                    views.setImageViewBitmap(R.id.widget_image, bitmap)
                                    views.setTextViewText(R.id.widget_title, randomSlide?.title ?: "")
                                } else {
                                    views.setImageViewResource(R.id.widget_image, R.mipmap.ic_launcher)
                                    views.setTextViewText(R.id.widget_title, "Нет изображения")
                                }
                                appWidgetManager.updateAppWidget(appWidgetIds, views)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            // fallback
                            val appWidgetManager = AppWidgetManager.getInstance(this@WidgetUpdateService)
                            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                                ComponentName(this@WidgetUpdateService, SlideWidgetProvider::class.java)
                            )
                            if (appWidgetIds.isNotEmpty()) {
                                val views = RemoteViews(packageName, R.layout.widget_layout)
                                views.setImageViewResource(R.id.widget_image, R.mipmap.ic_launcher)
                                views.setTextViewText(R.id.widget_title, "Ошибка загрузки")
                                appWidgetManager.updateAppWidget(appWidgetIds, views)
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        val appWidgetManager = AppWidgetManager.getInstance(this@WidgetUpdateService)
                        val appWidgetIds = appWidgetManager.getAppWidgetIds(
                            ComponentName(this@WidgetUpdateService, SlideWidgetProvider::class.java)
                        )
                        if (appWidgetIds.isNotEmpty()) {
                            val views = RemoteViews(packageName, R.layout.widget_layout)
                            views.setImageViewResource(R.id.widget_image, R.mipmap.ic_launcher)
                            views.setTextViewText(R.id.widget_title, "Нет слайдов")
                            appWidgetManager.updateAppWidget(appWidgetIds, views)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    companion object {
        fun updateWidget(context: Context) {
            val intent = Intent(context, WidgetUpdateService::class.java)
            context.startService(intent)
        }
    }
}