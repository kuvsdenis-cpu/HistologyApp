package com.vet.histology

import android.app.Application
import android.annotation.SuppressLint
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.util.DebugLogger
import com.vet.histology.auth.AuthManager
import com.vet.histology.data.datastore.GamePreferences
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.repository.AssetJsonLoader
import com.vet.histology.data.repository.AtlasRepository
import com.vet.histology.data.repository.CertificateRepository
import com.vet.histology.data.repository.QuizRepository
import com.vet.histology.manager.ComponentShopManager
import com.vet.histology.manager.DailyQuestManager
import com.vet.histology.manager.GameNotificationHelper
import com.vet.histology.manager.PetManager
import com.vet.histology.manager.AchievementManager
import com.vet.histology.manager.GameStatsManager
import com.vet.histology.manager.WisdomManager
import com.vet.histology.sync.DataSyncClient
import com.vet.histology.sync.SyncManager
import com.vet.histology.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import com.vet.histology.data.repository.CloudContentRepository
class VetApplication : Application() {

    companion object {
        @SuppressLint("StaticFieldLeak")
        lateinit var atlasRepository: AtlasRepository
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var quizRepository: QuizRepository
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var certificateRepository: CertificateRepository
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var prefs: PreferencesManager
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var syncManager: SyncManager
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var authManager: AuthManager
            private set

        lateinit var imageLoader: ImageLoader
            private set

        // ===== ИГРОВЫЕ МЕНЕДЖЕРЫ =====
        @SuppressLint("StaticFieldLeak")
        lateinit var petManager: PetManager
        lateinit var achievementManager: AchievementManager
        lateinit var gameStatsManager: GameStatsManager
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var gamePrefs: GamePreferences
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var dailyQuestManager: DailyQuestManager
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var wisdomManager: WisdomManager
            private set

        @SuppressLint("StaticFieldLeak")
        lateinit var gameNotificationHelper: GameNotificationHelper
            private set

        // НОВОЕ: менеджер магазина компонентов
        @SuppressLint("StaticFieldLeak")
        lateinit var componentShopManager: ComponentShopManager
            private set
    }

    override fun onCreate() {
        super.onCreate()
        // Инициализация Preferences
        prefs = PreferencesManager(this)

        // Инициализация игровых Preferences
        gamePrefs = GamePreferences(this)

        // Инициализация репозиториев
        val jsonLoader = AssetJsonLoader(this)
        atlasRepository = AtlasRepository(jsonLoader)
        quizRepository = QuizRepository(jsonLoader)
        certificateRepository = CertificateRepository(this, prefs)

        // Инициализация игровых менеджеров
        petManager = PetManager(this, GamePreferences(this))
        achievementManager = AchievementManager(this)
        gameStatsManager = GameStatsManager(this)
        wisdomManager = WisdomManager(this, gamePrefs)
        dailyQuestManager = DailyQuestManager(this, gamePrefs, petManager)
        gameNotificationHelper = GameNotificationHelper(this)

        // НОВОЕ: инициализация магазина компонентов
        componentShopManager = ComponentShopManager(this, gamePrefs, petManager)

        // Инициализация авторизации и синхронизации
        authManager = AuthManager(this)
        val dataSyncClient = DataSyncClient(authManager)
        syncManager = SyncManager(
            prefs = prefs,
            dataSyncClient = dataSyncClient,
            authManager = authManager,
            coroutineScope = CoroutineScope(Dispatchers.IO)
        )

        // ===== НАСТРОЙКА КЭШИРОВАНИЯ ИЗОБРАЖЕНИЙ (Coil) =====
        imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(100 * 1024 * 1024)
                    .build()
            }
            .okHttpClient {
                OkHttpClient.Builder()
                    .cache(okhttp3.Cache(cacheDir.resolve("http_cache"), 50 * 1024 * 1024))
                    .build()
            }
            .logger(DebugLogger())
            .build()
        Coil.setImageLoader(imageLoader)

        // ===== СОЗДАНИЕ КАНАЛОВ УВЕДОМЛЕНИЙ =====
        NotificationHelper.createNotificationChannels(this)

        // Фоновая загрузка данных атласа + синхронизация с облаком
        CoroutineScope(Dispatchers.IO).launch {
            // 1. Сначала пробуем синхронизировать контент с облаком
            val syncResult = try {
                CloudContentRepository.syncIfNeeded(applicationContext)
            } catch (e: Exception) {
                android.util.Log.e("CloudSync", "sync failed", e)
                null
            }

            if (syncResult != null) {
                android.util.Log.d(
                    "CloudSync",
                    "downloaded=${syncResult.downloaded}, " +
                        "skipped=${syncResult.skipped}, error=${syncResult.error}"
                )
            }

            // 2. Загружаем атлас (если sync что-то скачал — force = true)
            atlasRepository.loadDataAsync(force = syncResult?.downloaded ?: 0 > 0)
        }
    }
}