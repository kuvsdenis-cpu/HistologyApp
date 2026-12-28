package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class RenderStyle(val shaderStyleId: Int) {
    MOONLIT_CONIFER(0),
    DAYLIGHT_OLD_GROWTH(1),
    AUTUMN_WOODLANDS(2),
    WINTER_ALPINE(3),
    BIOLUMINESCENT_DEEPWOODS(4),
    REDWOOD_CANYON(5),
    TWILIGHT_GROVE(6),
    GOLDEN_HOUR_CINEMATIC(7)
}

/**
 * Architectural & roadside prop kit used for rendering each of the 24 road adventure worlds.
 * The three flagship stages (Dark Highway, Neon City, Village Life) ship with full custom
 * roadside scenery compositions, textures, lighting, and hero previews.
 */
enum class SceneryKit {
    DARK_HIGHWAY,
    NEON_CITY,
    VILLAGE_LIFE,
    CITY_URBAN,
    DESERT_CANYON,
    SNOW_ALPINE,
    COASTAL_BEACH,
    INDUSTRIAL_ZONE,
    ANCIENT_STONE,
    UNDERGROUND_TUNNEL
}

enum class WeatherMode(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val wetnessBoost: Float,
    val snowAmount: Float,
    val windStrength: Float,
    val fogDensityMult: Float,
    val skyDarken: Float,
    val sunBoost: Float
) {
    SUNNY(
        id = "sunny",
        displayName = "Солнечно",
        subtitle = "Тёплый золотой свет, сухая тропа и лёгкий ветер",
        wetnessBoost = 0f,
        snowAmount = 0f,
        windStrength = 0.25f,
        fogDensityMult = 0.85f,
        skyDarken = 0f,
        sunBoost = 1.15f
    ),
    RAIN(
        id = "rain",
        displayName = "Дождь",
        subtitle = "Струи дождя, мокрое блестящее покрытие и мелкая морось",
        wetnessBoost = 0.82f,
        snowAmount = 0f,
        windStrength = 0.55f,
        fogDensityMult = 1.35f,
        skyDarken = 0.34f,
        sunBoost = 0.72f
    ),
    SNOW(
        id = "snow",
        displayName = "Снег",
        subtitle = "Летящие снежинки, заиндевелые поверхности и холодный ветер",
        wetnessBoost = 0.10f,
        snowAmount = 0.78f,
        windStrength = 0.40f,
        fogDensityMult = 1.28f,
        skyDarken = 0.12f,
        sunBoost = 0.90f
    ),
    WIND(
        id = "wind",
        displayName = "Ветер",
        subtitle = "Сильное колыхание листвы, летящие клетки и порывы",
        wetnessBoost = 0f,
        snowAmount = 0f,
        windStrength = 1.35f,
        fogDensityMult = 1.05f,
        skyDarken = 0.08f,
        sunBoost = 0.98f
    );

    companion object {
        fun fromId(id: String): WeatherMode = entries.find { it.id == id } ?: SUNNY
    }
}

enum class TimeOfDayMode(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    AUTO(
        id = "auto",
        displayName = "Авто",
        subtitle = "Следовать родному времени суток каждого мира"
    ),
    DAY(
        id = "day",
        displayName = "День",
        subtitle = "Ясный естественный свет, высокое солнце и тёплое небо"
    ),
    NIGHT(
        id = "night",
        displayName = "Ночь",
        subtitle = "Тёмно-синее звёздное небо, холодный лунный свет и тёплые лампы"
    );

    companion object {
        fun fromId(id: String): TimeOfDayMode = entries.find { it.id == id } ?: AUTO
    }
}

enum class AudioMode(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val rawResName: String,
    val trackTitle: String,
    val composer: String,
    val isrc: String,
    val durationText: String,
    val sourceUrl: String,
    val downloadUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val attributionRequired: Boolean,
    val modifications: String,
    val accentHex: Long
) {
    ADVENTURE_ENERGY(
        id = "adventure",
        displayName = "Приключения / Энергия",
        subtitle = "Кинематографичное оркестровое приключение: струнные, духовые, ударные",
        rawResName = "music_adventure_energy",
        trackTitle = "Call to Adventure",
        composer = "Kevin MacLeod (incompetech.com)",
        isrc = "USUAN1300022",
        durationText = "04:07",
        sourceUrl = "https://incompetech.com/music/royalty-free/index.html?isrc=USUAN1300022",
        downloadUrl = "https://incompetech.com/music/royalty-free/mp3-royaltyfree/Call%20to%20Adventure.mp3",
        licenseName = "Creative Commons: By Attribution 4.0 License (CC BY 4.0)",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        attributionRequired = true,
        modifications = "Transcoded from MP3 to stereo Ogg Vorbis (44.1 kHz, q1) and loudness-normalized to -16 LUFS for offline mobile playback.",
        accentHex = 0xFFE05194
    ),
    CHILL(
        id = "chill",
        displayName = "Спокойное",
        subtitle = "Расслабленный lofi-бит с мягкими клавишами, саксофоном и тёплым грувом",
        rawResName = "music_chill",
        trackTitle = "Study And Relax",
        composer = "Kevin MacLeod (incompetech.com)",
        isrc = "USUAN1900030",
        durationText = "03:43",
        sourceUrl = "https://incompetech.com/music/royalty-free/index.html?isrc=USUAN1900030",
        downloadUrl = "https://incompetech.com/music/royalty-free/mp3-royaltyfree/Study%20And%20Relax.mp3",
        licenseName = "Creative Commons: By Attribution 4.0 License (CC BY 4.0)",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        attributionRequired = true,
        modifications = "Transcoded from MP3 to stereo Ogg Vorbis (44.1 kHz, q1) and loudness-normalized to -16 LUFS for offline mobile playback.",
        accentHex = 0xFF7BC8E8
    ),
    RELAXING_PIANO(
        id = "relax",
        displayName = "Расслабляющее пианино",
        subtitle = "Нежное, спокойное и эмоциональное соло-пианино для тихих забегов",
        rawResName = "music_relaxing_piano",
        trackTitle = "Danse Morialta",
        composer = "Kevin MacLeod (incompetech.com)",
        isrc = "USUAN1200026",
        durationText = "03:56",
        sourceUrl = "https://incompetech.com/music/royalty-free/index.html?isrc=USUAN1200026",
        downloadUrl = "https://incompetech.com/music/royalty-free/mp3-royaltyfree/Danse%20Morialta.mp3",
        licenseName = "Creative Commons: By Attribution 4.0 License (CC BY 4.0)",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        attributionRequired = true,
        modifications = "Transcoded from MP3 to stereo Ogg Vorbis (44.1 kHz, q1) and loudness-normalized to -16 LUFS for offline mobile playback.",
        accentHex = 0xFFB8A9F5
    ),
    JAZZ(
        id = "jazz",
        displayName = "Джаз",
        subtitle = "Плавный лаунж-джаз с вибрафоном, пианино, контрабасом и ударными",
        rawResName = "music_jazz",
        trackTitle = "Lobby Time",
        composer = "Kevin MacLeod (incompetech.com)",
        isrc = "USUAN1600054",
        durationText = "03:13",
        sourceUrl = "https://incompetech.com/music/royalty-free/index.html?isrc=USUAN1600054",
        downloadUrl = "https://incompetech.com/music/royalty-free/mp3-royaltyfree/Lobby%20Time.mp3",
        licenseName = "Creative Commons: By Attribution 4.0 License (CC BY 4.0)",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        attributionRequired = true,
        modifications = "Transcoded from MP3 to stereo Ogg Vorbis (44.1 kHz, q1) and loudness-normalized to -16 LUFS for offline mobile playback.",
        accentHex = 0xFFCD55B9
    ),
    GYM_MOTIVATION(
        id = "gym_motivation",
        displayName = "Мотивация для зала",
        subtitle = "Энергичные ударные, басы и духовые для быстрых забегов",
        rawResName = "music_gym_motivation",
        trackTitle = "Movement Proposition",
        composer = "Kevin MacLeod (incompetech.com)",
        isrc = "USUAN1100778",
        durationText = "02:21",
        sourceUrl = "https://incompetech.com/music/royalty-free/index.html?isrc=USUAN1100778",
        downloadUrl = "https://incompetech.com/music/royalty-free/mp3-royaltyfree/Movement%20Proposition.mp3",
        licenseName = "Creative Commons: By Attribution 4.0 License (CC BY 4.0)",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        attributionRequired = true,
        modifications = "Transcoded from MP3 to stereo Ogg Vorbis (44.1 kHz, q1) and loudness-normalized to -16 LUFS for offline mobile playback.",
        accentHex = 0xFFB562D8
    );

    val attributionText: String
        get() = "\"$trackTitle\" Kevin MacLeod (incompetech.com)\nLicensed under $licenseName\n$licenseUrl"

    companion object {
        val ADVENTURE: AudioMode get() = ADVENTURE_ENERGY
        val RELAX: AudioMode get() = RELAXING_PIANO

        fun fromId(id: String): AudioMode = entries.find { it.id == id } ?: ADVENTURE_ENERGY
    }
}

enum class ObstacleType {
    FULL_TRUNK,
    LOW_LOG,
    HIGH_BRANCH
}

enum class DifficultyStage(
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val atmosphereLabel: String
) {
    STAGE_1_ENTRANCE(1, "Speed 1", "Warming up", "Jungle Breeze"),
    STAGE_2_DEEP_FOREST(2, "Speed 2", "Pick up the pace", "Rising Tempo"),
    STAGE_3_DARK_WOODS(3, "Speed 3", "Logs & vines ahead", "Dense Canopy"),
    STAGE_4_FORBIDDEN(4, "Speed 4", "Fast lane weaving", "Deep Contrast"),
    STAGE_5_NIGHTMARE(5, "Speed 5", "High-speed sprint", "Relentless Pace"),
    STAGE_6_OVERDRIVE(6, "Speed 6", "Peak endurance", "Maximum Rush");

    val speedLabel: String get() = "Speed $stageNumber"
}

/**
 * All 24 Road Adventure worlds. Legacy enum constant names (DARK_SPOOKY, CYBERPUNK,
 * GREEN_DAYLIGHT, etc.) and IDs are preserved so existing Room databases, unlocked
 * worlds, Coins, and history records migrate seamlessly with zero data loss.
 */
enum class GameTheme(
    val id: String,
    val worldNumber: Int,
    val displayName: String,
    val subtitle: String,
    val unlockPointsCost: Int,
    val renderStyle: RenderStyle,
    val sceneryKit: SceneryKit,
    val isFullCustomStage: Boolean,
    val useRoadObstacles: Boolean,
    val wetRoadFactor: Float,
    val skyTopColor: Long,
    val skyBottomColor: Long,
    val fogColor: Long,
    val fogDensity: Float,
    val groundPrimaryColor: Long,
    val groundSecondaryColor: Long,
    val pathColor: Long,
    val trunkColor: Long,
    val foliagePrimaryColor: Long,
    val foliageSecondaryColor: Long,
    val accentGlowColor: Long,
    val celestialColor: Long,
    val particleColor: Long,
    val lightDirection: FloatArray,
    val musicBpm: Double = 118.0,
    val musicMinor: Boolean = true
) {
    DARK_SPOOKY(
        id = "dark_spooky",
        worldNumber = 1,
        displayName = "Тёмное шоссе",
        subtitle = "Заброшенная дорога, сумеречный туман, старые машины и тёплые фонари",
        unlockPointsCost = 0,
        renderStyle = RenderStyle.MOONLIT_CONIFER,
        sceneryKit = SceneryKit.DARK_HIGHWAY,
        isFullCustomStage = true,
        useRoadObstacles = true,
        wetRoadFactor = 0.25f,
        skyTopColor = 0xFF172634,
        skyBottomColor = 0xFF425967,
        fogColor = 0xFF334752,
        fogDensity = 0.0115f,
        groundPrimaryColor = 0xFF3C2D37,
        groundSecondaryColor = 0xFF2C2128,
        pathColor = 0xFF45484C,
        trunkColor = 0xFF443745,
        foliagePrimaryColor = 0xFF422A3A,
        foliageSecondaryColor = 0xFF573A4E,
        accentGlowColor = 0xFFBF59C2,
        celestialColor = 0xFFC8D7E4,
        particleColor = 0xFF8EA5B2,
        lightDirection = floatArrayOf(-0.46f, 0.72f, -0.52f),
        musicBpm = 118.0,
        musicMinor = true
    ),
    CYBERPUNK(
        id = "cyberpunk",
        worldNumber = 2,
        displayName = "Неоновый город",
        subtitle = "Футуристичный бульвар под дождём, светящиеся неоновые вывески и стильные машины",
        unlockPointsCost = 140,
        renderStyle = RenderStyle.BIOLUMINESCENT_DEEPWOODS,
        sceneryKit = SceneryKit.NEON_CITY,
        isFullCustomStage = true,
        useRoadObstacles = true,
        wetRoadFactor = 0.78f,
        skyTopColor = 0xFF0A1424,
        skyBottomColor = 0xFF23395A,
        fogColor = 0xFF1D3048,
        fogDensity = 0.013f,
        groundPrimaryColor = 0xFF242D38,
        groundSecondaryColor = 0xFF192029,
        pathColor = 0xFF3A414B,
        trunkColor = 0xFF38424F,
        foliagePrimaryColor = 0xFF1E565E,
        foliageSecondaryColor = 0xFF2C7F8C,
        accentGlowColor = 0xFF4AE8FF,
        celestialColor = 0xFFD9F6FF,
        particleColor = 0xFF69F0FF,
        lightDirection = floatArrayOf(-0.22f, 0.76f, -0.60f),
        musicBpm = 128.0,
        musicMinor = true
    ),
    GREEN_DAYLIGHT(
        id = "green_daylight",
        worldNumber = 3,
        displayName = "Деревенская жизнь",
        subtitle = "Тихая сельская дорога, черепичные домики, заборы, мотоциклы и поля",
        unlockPointsCost = 80,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.VILLAGE_LIFE,
        isFullCustomStage = true,
        useRoadObstacles = false,
        wetRoadFactor = 0.08f,
        skyTopColor = 0xFF3C6890,
        skyBottomColor = 0xFFCEBFCB,
        fogColor = 0xFFA1939C,
        fogDensity = 0.0085f,
        groundPrimaryColor = 0xFF633861,
        groundSecondaryColor = 0xFF492747,
        pathColor = 0xFF3E4042,
        trunkColor = 0xFF482E4B,
        foliagePrimaryColor = 0xFF5C2B55,
        foliageSecondaryColor = 0xFF753770,
        accentGlowColor = 0xFFC764C3,
        celestialColor = 0xFFCDA0C8,
        particleColor = 0xFFB892B2,
        lightDirection = floatArrayOf(0.54f, 0.74f, -0.40f),
        musicBpm = 112.0,
        musicMinor = false
    ),
    FUTURE_WORLD(
        id = "future_world",
        worldNumber = 4,
        displayName = "Мир будущего",
        subtitle = "Чистые стеклянные башни, минималистичные мосты и электро-транспорт",
        unlockPointsCost = 200,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.NEON_CITY,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.35f,
        skyTopColor = 0xFF284F78,
        skyBottomColor = 0xFFA8D4E6,
        fogColor = 0xFF8BB7CC,
        fogDensity = 0.0095f,
        groundPrimaryColor = 0xFF5B6975,
        groundSecondaryColor = 0xFF46535E,
        pathColor = 0xFF5E656E,
        trunkColor = 0xFF6E7B88,
        foliagePrimaryColor = 0xFF39767A,
        foliageSecondaryColor = 0xFF53A1A6,
        accentGlowColor = 0xFF7CF7E8,
        celestialColor = 0xFFF2FBFF,
        particleColor = 0xFFB8F8FF,
        lightDirection = floatArrayOf(0.35f, 0.85f, -0.38f),
        musicBpm = 124.0,
        musicMinor = false
    ),
    CARTOON(
        id = "cartoon",
        worldNumber = 5,
        displayName = "Винтажные улицы",
        subtitle = "Старые кирпичные дома, классические седаны и тёплые янтарные фонари",
        unlockPointsCost = 260,
        renderStyle = RenderStyle.AUTUMN_WOODLANDS,
        sceneryKit = SceneryKit.VILLAGE_LIFE,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.14f,
        skyTopColor = 0xFF3D4E61,
        skyBottomColor = 0xFFA470A9,
        fogColor = 0xFF825C86,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF574058,
        groundSecondaryColor = 0xFF402E42,
        pathColor = 0xFF514552,
        trunkColor = 0xFF4D3254,
        foliagePrimaryColor = 0xFF6C3378,
        foliageSecondaryColor = 0xFF93449C,
        accentGlowColor = 0xFFCD69CC,
        celestialColor = 0xFFD89CD5,
        particleColor = 0xFFC281C3,
        lightDirection = floatArrayOf(0.45f, 0.68f, -0.58f),
        musicBpm = 114.0,
        musicMinor = false
    ),
    RAINFALL_BOULEVARD(
        id = "rainfall_boulevard",
        worldNumber = 6,
        displayName = "Бульвар под дождём",
        subtitle = "Гроза над проспектом, мокрый асфальт и туманный вечерний трафик",
        unlockPointsCost = 320,
        renderStyle = RenderStyle.MOONLIT_CONIFER,
        sceneryKit = SceneryKit.CITY_URBAN,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.88f,
        skyTopColor = 0xFF182430,
        skyBottomColor = 0xFF4A6073,
        fogColor = 0xFF3A4E5E,
        fogDensity = 0.014f,
        groundPrimaryColor = 0xFF363F47,
        groundSecondaryColor = 0xFF282F36,
        pathColor = 0xFF3D454D,
        trunkColor = 0xFF454E56,
        foliagePrimaryColor = 0xFF462B35,
        foliageSecondaryColor = 0xFF5E3D49,
        accentGlowColor = 0xFF9AC8EE,
        celestialColor = 0xFFD9ECFA,
        particleColor = 0xFFC5DFF2,
        lightDirection = floatArrayOf(-0.30f, 0.80f, -0.50f),
        musicBpm = 116.0,
        musicMinor = true
    ),
    RETRO_8BIT(
        id = "retro_8bit",
        worldNumber = 7,
        displayName = "Пустынный забег",
        subtitle = "Выцветшее от солнца шоссе, песчаные дюны и пыльные брошенные машины",
        unlockPointsCost = 380,
        renderStyle = RenderStyle.REDWOOD_CANYON,
        sceneryKit = SceneryKit.DESERT_CANYON,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.02f,
        skyTopColor = 0xFF3A6A94,
        skyBottomColor = 0xFFC281C3,
        fogColor = 0xFFA869AA,
        fogDensity = 0.0095f,
        groundPrimaryColor = 0xFF99599C,
        groundSecondaryColor = 0xFF7B427F,
        pathColor = 0xFF5A4D5A,
        trunkColor = 0xFF64386B,
        foliagePrimaryColor = 0xFF6E4673,
        foliageSecondaryColor = 0xFF8A5B91,
        accentGlowColor = 0xFFD877D7,
        celestialColor = 0xFFD8B1D3,
        particleColor = 0xFFCB93CA,
        lightDirection = floatArrayOf(0.55f, 0.72f, -0.42f),
        musicBpm = 120.0,
        musicMinor = true
    ),
    CHRISTMAS(
        id = "christmas",
        worldNumber = 8,
        displayName = "Снежная дорога",
        subtitle = "Ледяная горная дорога, заснеженные ели, домики и зимняя дымка",
        unlockPointsCost = 440,
        renderStyle = RenderStyle.WINTER_ALPINE,
        sceneryKit = SceneryKit.SNOW_ALPINE,
        isFullCustomStage = false,
        useRoadObstacles = false,
        wetRoadFactor = 0.42f,
        skyTopColor = 0xFF28415C,
        skyBottomColor = 0xFFAABFCF,
        fogColor = 0xFF8BA2B5,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFFB8C7D4,
        groundSecondaryColor = 0xFF8EA1B3,
        pathColor = 0xFF69727B,
        trunkColor = 0xFF423545,
        foliagePrimaryColor = 0xFF4D2D3B,
        foliageSecondaryColor = 0xFFA3BAC9,
        accentGlowColor = 0xFFB8E2FF,
        celestialColor = 0xFFF5FAFF,
        particleColor = 0xFFF2F7FC,
        lightDirection = floatArrayOf(-0.35f, 0.76f, -0.52f),
        musicBpm = 110.0,
        musicMinor = false
    ),
    COASTAL_DRIVE(
        id = "coastal_drive",
        worldNumber = 9,
        displayName = "Морская дорога",
        subtitle = "Морской бриз, песчаные берега, пальмы и яркий океанский горизонт",
        unlockPointsCost = 500,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.COASTAL_BEACH,
        isFullCustomStage = false,
        useRoadObstacles = false,
        wetRoadFactor = 0.16f,
        skyTopColor = 0xFF2271AD,
        skyBottomColor = 0xFFB8E3F2,
        fogColor = 0xFF9ACCE0,
        fogDensity = 0.008f,
        groundPrimaryColor = 0xFFAE79AA,
        groundSecondaryColor = 0xFF3E8AA6,
        pathColor = 0xFF6A6F73,
        trunkColor = 0xFF573A5A,
        foliagePrimaryColor = 0xFF783C69,
        foliageSecondaryColor = 0xFF994E8B,
        accentGlowColor = 0xFF6AE8FF,
        celestialColor = 0xFFFFF8DC,
        particleColor = 0xFFEAF7FF,
        lightDirection = floatArrayOf(0.58f, 0.74f, -0.35f),
        musicBpm = 116.0,
        musicMinor = false
    ),
    INDUSTRIAL_ZONE(
        id = "industrial_zone",
        worldNumber = 10,
        displayName = "Промзона",
        subtitle = "Бетонный грузовой коридор, контейнеры, склады и прожекторы",
        unlockPointsCost = 560,
        renderStyle = RenderStyle.AUTUMN_WOODLANDS,
        sceneryKit = SceneryKit.INDUSTRIAL_ZONE,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.22f,
        skyTopColor = 0xFF29323B,
        skyBottomColor = 0xFF6B655D,
        fogColor = 0xFF524F4A,
        fogDensity = 0.012f,
        groundPrimaryColor = 0xFF4F5252,
        groundSecondaryColor = 0xFF3B3E3F,
        pathColor = 0xFF545658,
        trunkColor = 0xFF53375D,
        foliagePrimaryColor = 0xFF4A5459,
        foliageSecondaryColor = 0xFF613A6A,
        accentGlowColor = 0xFFD058D8,
        celestialColor = 0xFFD8A1D7,
        particleColor = 0xFFCFC6B8,
        lightDirection = floatArrayOf(-0.42f, 0.68f, -0.60f),
        musicBpm = 122.0,
        musicMinor = true
    ),
    MIDNIGHT_EXPRESS(
        id = "midnight_express",
        worldNumber = 11,
        displayName = "Полуночный экспресс",
        subtitle = "Ночная трасса с высоким контрастом и светящимися янтарными фонарями",
        unlockPointsCost = 620,
        renderStyle = RenderStyle.MOONLIT_CONIFER,
        sceneryKit = SceneryKit.DARK_HIGHWAY,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.50f,
        skyTopColor = 0xFF0E1826,
        skyBottomColor = 0xFF2F425E,
        fogColor = 0xFF24344A,
        fogDensity = 0.013f,
        groundPrimaryColor = 0xFF263038,
        groundSecondaryColor = 0xFF1A2229,
        pathColor = 0xFF3C4147,
        trunkColor = 0xFF484E57,
        foliagePrimaryColor = 0xFF23363C,
        foliageSecondaryColor = 0xFF354F56,
        accentGlowColor = 0xFFD864D5,
        celestialColor = 0xFFEAF1FA,
        particleColor = 0xFFD890D6,
        lightDirection = floatArrayOf(0.0f, 0.72f, -0.68f),
        musicBpm = 130.0,
        musicMinor = true
    ),
    ANIME(
        id = "anime",
        worldNumber = 12,
        displayName = "Японские улицы",
        subtitle = "Вечерний переулок с бумажными фонариками, магазинами и скутерами",
        unlockPointsCost = 700,
        renderStyle = RenderStyle.TWILIGHT_GROVE,
        sceneryKit = SceneryKit.CITY_URBAN,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.45f,
        skyTopColor = 0xFF2A2644,
        skyBottomColor = 0xFFAD7480,
        fogColor = 0xFF705262,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF433C42,
        groundSecondaryColor = 0xFF312B30,
        pathColor = 0xFF4F4B52,
        trunkColor = 0xFF543C38,
        foliagePrimaryColor = 0xFF6B4E5C,
        foliageSecondaryColor = 0xFFD995A3,
        accentGlowColor = 0xFFFFB7C5,
        celestialColor = 0xFFFFE4E9,
        particleColor = 0xFFFFCDD8,
        lightDirection = floatArrayOf(0.42f, 0.68f, -0.60f),
        musicBpm = 122.0,
        musicMinor = true
    ),
    DOWNTOWN_RUSH(
        id = "downtown_rush",
        worldNumber = 13,
        displayName = "Центр города",
        subtitle = "Оживлённые небоскрёбы, жёлтые такси и широкие проспекты",
        unlockPointsCost = 780,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.CITY_URBAN,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.18f,
        skyTopColor = 0xFF305C8C,
        skyBottomColor = 0xFFB8C9D9,
        fogColor = 0xFF8FA4B8,
        fogDensity = 0.010f,
        groundPrimaryColor = 0xFF666A6E,
        groundSecondaryColor = 0xFF4D5156,
        pathColor = 0xFF52565C,
        trunkColor = 0xFF5E666E,
        foliagePrimaryColor = 0xFF613C55,
        foliageSecondaryColor = 0xFF7F5571,
        accentGlowColor = 0xFFD859C2,
        celestialColor = 0xFFFFF8E1,
        particleColor = 0xFFE5EEF5,
        lightDirection = floatArrayOf(0.48f, 0.78f, -0.40f),
        musicBpm = 126.0,
        musicMinor = false
    ),
    GHOST_TOWN(
        id = "ghost_town",
        worldNumber = 14,
        displayName = "Город-призрак",
        subtitle = "Пустые деревянные фасады, летящая пыль и выцветшие улицы",
        unlockPointsCost = 860,
        renderStyle = RenderStyle.AUTUMN_WOODLANDS,
        sceneryKit = SceneryKit.DESERT_CANYON,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.03f,
        skyTopColor = 0xFF38444A,
        skyBottomColor = 0xFF867084,
        fogColor = 0xFF6A5969,
        fogDensity = 0.013f,
        groundPrimaryColor = 0xFF674D67,
        groundSecondaryColor = 0xFF4E3A4F,
        pathColor = 0xFF534554,
        trunkColor = 0xFF4B364E,
        foliagePrimaryColor = 0xFF4C3C48,
        foliageSecondaryColor = 0xFF624E5E,
        accentGlowColor = 0xFFB889B6,
        celestialColor = 0xFFF2E6CE,
        particleColor = 0xFFB8A0B7,
        lightDirection = floatArrayOf(-0.50f, 0.65f, -0.57f),
        musicBpm = 104.0,
        musicMinor = true
    ),
    REALISTIC(
        id = "realistic",
        worldNumber = 15,
        displayName = "Золотой закат",
        subtitle = "Сельская дорога в низком янтарном закате и длинных тенях",
        unlockPointsCost = 940,
        renderStyle = RenderStyle.GOLDEN_HOUR_CINEMATIC,
        sceneryKit = SceneryKit.VILLAGE_LIFE,
        isFullCustomStage = false,
        useRoadObstacles = false,
        wetRoadFactor = 0.16f,
        skyTopColor = 0xFF283750,
        skyBottomColor = 0xFFA355AF,
        fogColor = 0xFF704E77,
        fogDensity = 0.010f,
        groundPrimaryColor = 0xFF595E38,
        groundSecondaryColor = 0xFF404426,
        pathColor = 0xFF514052,
        trunkColor = 0xFF462C4B,
        foliagePrimaryColor = 0xFF592E56,
        foliageSecondaryColor = 0xFF72387A,
        accentGlowColor = 0xFFD877D7,
        celestialColor = 0xFFD89DD5,
        particleColor = 0xFFD88FD7,
        lightDirection = floatArrayOf(0.66f, 0.44f, -0.60f),
        musicBpm = 110.0,
        musicMinor = false
    ),
    MOUNTAIN_PASS(
        id = "mountain_pass",
        worldNumber = 16,
        displayName = "Горный перевал",
        subtitle = "Высокогорная дорога над обрывом, чистый альпийский воздух и гранитные обзорные площадки",
        unlockPointsCost = 1040,
        renderStyle = RenderStyle.WINTER_ALPINE,
        sceneryKit = SceneryKit.SNOW_ALPINE,
        isFullCustomStage = false,
        useRoadObstacles = false,
        wetRoadFactor = 0.12f,
        skyTopColor = 0xFF26496E,
        skyBottomColor = 0xFF9FB8C9,
        fogColor = 0xFF7B94A6,
        fogDensity = 0.010f,
        groundPrimaryColor = 0xFF61686B,
        groundSecondaryColor = 0xFF484E52,
        pathColor = 0xFF5B6166,
        trunkColor = 0xFF4A3C4C,
        foliagePrimaryColor = 0xFF543449,
        foliageSecondaryColor = 0xFF734C65,
        accentGlowColor = 0xFF9EE0F5,
        celestialColor = 0xFFF4FAFF,
        particleColor = 0xFFDCEBF2,
        lightDirection = floatArrayOf(0.50f, 0.72f, -0.48f),
        musicBpm = 114.0,
        musicMinor = false
    ),
    CARNIVAL_AVENUE(
        id = "carnival_avenue",
        worldNumber = 17,
        displayName = "Карнавальный проспект",
        subtitle = "Праздничная вечерняя набережная с разноцветными навесами и тёплыми лампочками",
        unlockPointsCost = 1140,
        renderStyle = RenderStyle.TWILIGHT_GROVE,
        sceneryKit = SceneryKit.CITY_URBAN,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.30f,
        skyTopColor = 0xFF1F2248,
        skyBottomColor = 0xFF8C4C6E,
        fogColor = 0xFF593852,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF42364A,
        groundSecondaryColor = 0xFF2E2636,
        pathColor = 0xFF4F4854,
        trunkColor = 0xFF6E4752,
        foliagePrimaryColor = 0xFF6E3C66,
        foliageSecondaryColor = 0xFFB55C7A,
        accentGlowColor = 0xFFD86ACB,
        celestialColor = 0xFFD8ACD1,
        particleColor = 0xFFFFB4D9,
        lightDirection = floatArrayOf(-0.25f, 0.75f, -0.60f),
        musicBpm = 126.0,
        musicMinor = false
    ),
    AIRPORT_RUNWAY(
        id = "airport_runway",
        worldNumber = 18,
        displayName = "Взлётная полоса",
        subtitle = "Просторное асфальтовое поле, ангары, вышки и маяки",
        unlockPointsCost = 1250,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.INDUSTRIAL_ZONE,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.24f,
        skyTopColor = 0xFF274A75,
        skyBottomColor = 0xFFAEBFD1,
        fogColor = 0xFF8B9FB3,
        fogDensity = 0.0085f,
        groundPrimaryColor = 0xFF6B5E6A,
        groundSecondaryColor = 0xFF524851,
        pathColor = 0xFF54585E,
        trunkColor = 0xFF687078,
        foliagePrimaryColor = 0xFF4F5C66,
        foliageSecondaryColor = 0xFF70808C,
        accentGlowColor = 0xFF7CE8FF,
        celestialColor = 0xFFF5FAFF,
        particleColor = 0xFFD9EEFF,
        lightDirection = floatArrayOf(0.42f, 0.80f, -0.42f),
        musicBpm = 122.0,
        musicMinor = false
    ),
    HIGHWAY_2050(
        id = "highway_2050",
        worldNumber = 19,
        displayName = "Шоссе 2050",
        subtitle = "Приподнятая трасса будущего со светящимися арками и электро-круизерами",
        unlockPointsCost = 1380,
        renderStyle = RenderStyle.BIOLUMINESCENT_DEEPWOODS,
        sceneryKit = SceneryKit.NEON_CITY,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.56f,
        skyTopColor = 0xFF0E2133,
        skyBottomColor = 0xFF2E6A7D,
        fogColor = 0xFF234D5E,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF283A44,
        groundSecondaryColor = 0xFF1B2830,
        pathColor = 0xFF3F4B54,
        trunkColor = 0xFF465C69,
        foliagePrimaryColor = 0xFF24606E,
        foliageSecondaryColor = 0xFF3CA0B5,
        accentGlowColor = 0xFFFF669B,
        celestialColor = 0xFFFFD9E6,
        particleColor = 0xFFFF8CB2,
        lightDirection = floatArrayOf(-0.20f, 0.80f, -0.56f),
        musicBpm = 132.0,
        musicMinor = true
    ),
    ANCIENT_KINGDOM(
        id = "ancient_kingdom",
        worldNumber = 20,
        displayName = "Древнее королевство",
        subtitle = "Историческая брусчатая дорога между замковыми стенами и факелами",
        unlockPointsCost = 1520,
        renderStyle = RenderStyle.GOLDEN_HOUR_CINEMATIC,
        sceneryKit = SceneryKit.ANCIENT_STONE,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.08f,
        skyTopColor = 0xFF2C3E57,
        skyBottomColor = 0xFF946595,
        fogColor = 0xFF6D506E,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF523E4D,
        groundSecondaryColor = 0xFF3D2E3A,
        pathColor = 0xFF5F4D5F,
        trunkColor = 0xFF5E4A5F,
        foliagePrimaryColor = 0xFF593357,
        foliageSecondaryColor = 0xFF744475,
        accentGlowColor = 0xFFD568D8,
        celestialColor = 0xFFD8A5D6,
        particleColor = 0xFFCD89CA,
        lightDirection = floatArrayOf(0.50f, 0.65f, -0.56f),
        musicBpm = 108.0,
        musicMinor = true
    ),
    APOCALYPSE_ROAD(
        id = "apocalypse_road",
        worldNumber = 21,
        displayName = "Дорога апокалипсиса",
        subtitle = "Засыпанное пеплом разрушенное шоссе, дым и ржавые обломки",
        unlockPointsCost = 1680,
        renderStyle = RenderStyle.REDWOOD_CANYON,
        sceneryKit = SceneryKit.DARK_HIGHWAY,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.08f,
        skyTopColor = 0xFF2C2220,
        skyBottomColor = 0xFF684275,
        fogColor = 0xFF4C3554,
        fogDensity = 0.014f,
        groundPrimaryColor = 0xFF3D343E,
        groundSecondaryColor = 0xFF2C252D,
        pathColor = 0xFF4A4644,
        trunkColor = 0xFF47314E,
        foliagePrimaryColor = 0xFF3C2D3E,
        foliageSecondaryColor = 0xFF503A54,
        accentGlowColor = 0xFFB052D8,
        celestialColor = 0xFFCB8FD8,
        particleColor = 0xFFB275C3,
        lightDirection = floatArrayOf(-0.48f, 0.58f, -0.66f),
        musicBpm = 124.0,
        musicMinor = true
    ),
    TROPICAL_PARADISE(
        id = "tropical_paradise",
        worldNumber = 22,
        displayName = "Тропический рай",
        subtitle = "Тёплая солнечная островная дорожка среди пальм и бирюзового неба",
        unlockPointsCost = 1850,
        renderStyle = RenderStyle.DAYLIGHT_OLD_GROWTH,
        sceneryKit = SceneryKit.COASTAL_BEACH,
        isFullCustomStage = false,
        useRoadObstacles = false,
        wetRoadFactor = 0.14f,
        skyTopColor = 0xFF1A84B8,
        skyBottomColor = 0xFFF0A6C1,
        fogColor = 0xFF85CFC4,
        fogDensity = 0.008f,
        groundPrimaryColor = 0xFFBC84B8,
        groundSecondaryColor = 0xFF389C8C,
        pathColor = 0xFF706D65,
        trunkColor = 0xFF5D3B61,
        foliagePrimaryColor = 0xFF82386C,
        foliageSecondaryColor = 0xFFB0529A,
        accentGlowColor = 0xFFFF629E,
        celestialColor = 0xFFFFFCE0,
        particleColor = 0xFFFFE0EC,
        lightDirection = floatArrayOf(0.50f, 0.82f, -0.28f),
        musicBpm = 118.0,
        musicMinor = false
    ),
    UNDERGROUND_ESCAPE(
        id = "underground_escape",
        worldNumber = 23,
        displayName = "Подземный побег",
        subtitle = "Вестибюль метро с ребристыми бетонными арками и путевыми огнями",
        unlockPointsCost = 2050,
        renderStyle = RenderStyle.MOONLIT_CONIFER,
        sceneryKit = SceneryKit.UNDERGROUND_TUNNEL,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.62f,
        skyTopColor = 0xFF121820,
        skyBottomColor = 0xFF2B3842,
        fogColor = 0xFF222E36,
        fogDensity = 0.015f,
        groundPrimaryColor = 0xFF343B40,
        groundSecondaryColor = 0xFF24292E,
        pathColor = 0xFF45494D,
        trunkColor = 0xFF596066,
        foliagePrimaryColor = 0xFF3B4D54,
        foliageSecondaryColor = 0xFF536B75,
        accentGlowColor = 0xFFD878D2,
        celestialColor = 0xFFD8B1D3,
        particleColor = 0xFFC2D4E0,
        lightDirection = floatArrayOf(0.0f, 0.90f, -0.44f),
        musicBpm = 130.0,
        musicMinor = true
    ),
    THE_FINAL_JOURNEY(
        id = "the_final_journey",
        worldNumber = 24,
        displayName = "Последнее путешествие",
        subtitle = "Светящаяся сумеречная дорога с молчаливыми монолитами и звёздной пылью",
        unlockPointsCost = 2300,
        renderStyle = RenderStyle.TWILIGHT_GROVE,
        sceneryKit = SceneryKit.ANCIENT_STONE,
        isFullCustomStage = false,
        useRoadObstacles = true,
        wetRoadFactor = 0.45f,
        skyTopColor = 0xFF141830,
        skyBottomColor = 0xFF5D769C,
        fogColor = 0xFF3D506E,
        fogDensity = 0.011f,
        groundPrimaryColor = 0xFF333D4F,
        groundSecondaryColor = 0xFF222836,
        pathColor = 0xFF474E5C,
        trunkColor = 0xFF69748A,
        foliagePrimaryColor = 0xFF465E8A,
        foliageSecondaryColor = 0xFF7094CC,
        accentGlowColor = 0xFFD892CE,
        celestialColor = 0xFFFFF6DE,
        particleColor = 0xFFD8A5D1,
        lightDirection = floatArrayOf(0.18f, 0.62f, -0.76f),
        musicBpm = 115.0,
        musicMinor = true
    );

    fun composeAccent(): Color = Color(accentGlowColor)
    fun composeSurfaceTint(): Color = Color(skyBottomColor)

    companion object {
        fun fromId(id: String): GameTheme = entries.find { it.id == id } ?: DARK_SPOOKY
    }
}

enum class CharacterCosmetic(
    val id: String,
    val level: Int,
    val displayName: String,
    val rankTitle: String,
    val description: String,
    val unlockPointsCost: Int,
    val modelAssetFile: String,
    val targetHeightMeters: Float,
    val widthScaleX: Float = 1.0f,
    val depthScaleZ: Float = 1.0f,
    val cloakHex: Long,
    val scarfHex: Long,
    val lanternHex: Long,
    val hasHoodAttachment: Boolean,
    val hasBackpack: Boolean,
    val hasScarfAttachment: Boolean,
    val hasShoulderCrest: Boolean,
    val hasGuardianHalo: Boolean
) {
    FOREST_EXPLORER(
        id = "forest_emerald",
        level = 1,
        displayName = "Лесной исследователь",
        rankTitle = "Forest Explorer",
        description = "Original rigged forest runner with clean silhouette and smooth movement animations.",
        unlockPointsCost = 0,
        modelAssetFile = "explorer_male.glb",
        targetHeightMeters = 1.42f,
        widthScaleX = 1.00f,
        depthScaleZ = 1.00f,
        cloakHex = 0xFF25292E,
        scarfHex = 0xFF574058,
        lanternHex = 0xFFC0AEB6,
        hasHoodAttachment = false,
        hasBackpack = false,
        hasScarfAttachment = false,
        hasShoulderCrest = false,
        hasGuardianHalo = false
    ),
    NIGHT_WANDERER(
        id = "night_wanderer",
        level = 2,
        displayName = "Майя • Девочка-бегунья",
        rankTitle = "Girl Adventurer",
        description = "Athletic female adventure runner with balanced proportions and clean forest trail gear.",
        unlockPointsCost = 120,
        modelAssetFile = "female_adventurer.glb",
        targetHeightMeters = 1.39f,
        widthScaleX = 1.14f,
        depthScaleZ = 1.10f,
        cloakHex = 0xFF563E4F,
        scarfHex = 0xFF7BC8E8,
        lanternHex = 0xFFBDE6FA,
        hasHoodAttachment = false,
        hasBackpack = false,
        hasScarfAttachment = false,
        hasShoulderCrest = false,
        hasGuardianHalo = false
    ),
    SHADOW_RUNNER(
        id = "shadow_runner",
        level = 3,
        displayName = "Лео • Спортивный парень",
        rankTitle = "Athletic Runner",
        description = "Athletic male runner in long-sleeve training gear with a clean aerodynamic silhouette.",
        unlockPointsCost = 240,
        modelAssetFile = "male_runner.glb",
        targetHeightMeters = 1.46f,
        widthScaleX = 1.00f,
        depthScaleZ = 1.00f,
        cloakHex = 0xFF243447,
        scarfHex = 0xFFE05194,
        lanternHex = 0xFFF79DC9,
        hasHoodAttachment = false,
        hasBackpack = false,
        hasScarfAttachment = false,
        hasShoulderCrest = false,
        hasGuardianHalo = false
    ),
    FOREST_SURVIVOR(
        id = "forest_survivor",
        level = 4,
        displayName = "Ария • Фэнтезийная лесная исследовательница",
        rankTitle = "Fantasy Explorer",
        description = "Agile fantasy forest explorer in a crimson jacket with balanced jump clearance.",
        unlockPointsCost = 420,
        modelAssetFile = "female_alt.glb",
        targetHeightMeters = 1.40f,
        widthScaleX = 1.07f,
        depthScaleZ = 1.05f,
        cloakHex = 0xFF6B2430,
        scarfHex = 0xFFC05DD8,
        lanternHex = 0xFFD78BD8,
        hasHoodAttachment = false,
        hasBackpack = false,
        hasScarfAttachment = false,
        hasShoulderCrest = false,
        hasGuardianHalo = false
    ),
    GUARDIAN_OF_THE_FOREST(
        id = "guardian_forest",
        level = 5,
        displayName = "Лесной страж",
        rankTitle = "Forest Guardian",
        description = "Veteran male ranger with broad emerald-gold mantle and clean shoulder crest.",
        unlockPointsCost = 750,
        modelAssetFile = "explorer_male.glb",
        targetHeightMeters = 1.45f,
        widthScaleX = 1.08f,
        depthScaleZ = 1.06f,
        cloakHex = 0xFF421A2D,
        scarfHex = 0xFFD83DBE,
        lanternHex = 0xFFD891C2,
        hasHoodAttachment = false,
        hasBackpack = false,
        hasScarfAttachment = false,
        hasShoulderCrest = true,
        hasGuardianHalo = false
    );

    companion object {
        fun fromId(id: String): CharacterCosmetic = when (id) {
            "moonlight_silver" -> NIGHT_WANDERER
            "crimson_ember" -> FOREST_SURVIVOR
            "cyber_prism" -> SHADOW_RUNNER
            "golden_warden", "frost_spirit" -> GUARDIAN_OF_THE_FOREST
            else -> entries.find { it.id == id } ?: FOREST_EXPLORER
        }
    }
}

enum class RunnerEffect(
    val id: String,
    val displayName: String,
    val description: String,
    val unlockPointsCost: Int,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    NONE(
        id = "effect_none",
        displayName = "Естественный шаг",
        description = "Clean footsteps & subtle atmospheric forest mist.",
        unlockPointsCost = 0,
        primaryHex = 0xFFE3569B,
        secondaryHex = 0xFF54223C
    ),
    EMERALD_FIREFLIES(
        id = "effect_fireflies",
        displayName = "Янтарная тропа",
        description = "Warm amber ribbon gliding softly behind your stride.",
        unlockPointsCost = 90,
        primaryHex = 0xFFD868D6,
        secondaryHex = 0xFFD892CE
    ),
    SHADOW_TRAIL(
        id = "effect_shadow_trail",
        displayName = "Туманный слипстрим",
        description = "Cool moonlit teal slipstream flowing through every lane shift.",
        unlockPointsCost = 180,
        primaryHex = 0xFF80DEEA,
        secondaryHex = 0xFF26A69A
    ),
    CYBER_SPARKS(
        id = "effect_cyber_sparks",
        displayName = "Неоновый скоростной след",
        description = "Crisp electric dual-tone ribbon & sleek speed streaks.",
        unlockPointsCost = 320,
        primaryHex = 0xFF4AE8FF,
        secondaryHex = 0xFFFF66B8
    ),
    GUARDIAN_AURA(
        id = "effect_guardian_aura",
        displayName = "Кольцо ауры горизонта",
        description = "Radiant golden-emerald ribbon paired with a calm ground glow.",
        unlockPointsCost = 550,
        primaryHex = 0xFFD859C2,
        secondaryHex = 0xFFE3569B
    );

    companion object {
        fun fromId(id: String): RunnerEffect = entries.find { it.id == id } ?: NONE
    }
}

enum class ControlMode(val id: String, val label: String) {
    BUTTONS("buttons", "Touch Controls"),
    GYROSCOPE("gyroscope", "Gyroscope Controls");

    companion object {
        fun fromId(id: String): ControlMode = entries.find { it.id == id } ?: BUTTONS
    }
}

enum class GraphicsQuality(
    val id: String,
    val label: String,
    val summary: String,
    val particleScale: Float,
    val outerForestCount: Int,
    val shadowsEnabled: Boolean,
    val drawDistance: Float,
    val propDetailTier: Int,
    val highQualityFiltering: Boolean
) {
    LOW(
        id = "low",
        label = "Low",
        summary = "Smooth battery-saving mode: no contact shadows, simpler scenery & bilinear filtering",
        particleScale = 0.25f,
        outerForestCount = 16,
        shadowsEnabled = false,
        drawDistance = 88f,
        propDetailTier = 0,
        highQualityFiltering = false
    ),
    MEDIUM(
        id = "medium",
        label = "Medium",
        summary = "Balanced visuals: soft shadows, standard foliage & mipmap filtering",
        particleScale = 0.62f,
        outerForestCount = 30,
        shadowsEnabled = true,
        drawDistance = 116f,
        propDetailTier = 1,
        highQualityFiltering = false
    ),
    HIGH(
        id = "high",
        label = "High",
        summary = "Maximum detail: full shadows, dense foliage, distant horizon & trilinear filtering",
        particleScale = 1.0f,
        outerForestCount = 48,
        shadowsEnabled = true,
        drawDistance = 142f,
        propDetailTier = 2,
        highQualityFiltering = true
    ),
    AUTO(
        id = "auto",
        label = "Авто",
        summary = "Adapts particle & scenery density automatically for steady frame pacing",
        particleScale = 0.85f,
        outerForestCount = 38,
        shadowsEnabled = true,
        drawDistance = 128f,
        propDetailTier = 2,
        highQualityFiltering = true
    );

    companion object {
        fun fromId(id: String): GraphicsQuality = entries.find { it.id == id } ?: AUTO
    }
}

enum class GamePhase {
    LOADING,
    ONBOARDING,
    HOME,
    PLAYING,
    PAUSED,
    DYING,
    GAME_OVER
}

enum class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val targetValue: Int,
    val metricType: MetricType
) {
    FIRST_100_TREES(
        id = "first_100_trees",
        title = "First 100 Cleared",
        description = "Clear 100 road obstacles across your runs.",
        targetValue = 100,
        metricType = MetricType.TOTAL_TREES
    ),
    FOREST_EXPLORER(
        id = "forest_explorer",
        title = "Road Runner",
        description = "Complete 5 endless road runs.",
        targetValue = 5,
        metricType = MetricType.TOTAL_GAMES
    ),
    TREES_500(
        id = "trees_500",
        title = "500 Cleared",
        description = "Pass 500 obstacles across all journeys.",
        targetValue = 500,
        metricType = MetricType.TOTAL_TREES
    ),
    TREES_1000(
        id = "trees_1000",
        title = "1,000 Cleared",
        description = "Reach 1,000 cumulative run score.",
        targetValue = 1000,
        metricType = MetricType.TOTAL_TREES
    ),
    SURVIVAL_EXPERT(
        id = "survival_expert",
        title = "Survival Expert",
        description = "Survive for at least 90 seconds in a single run.",
        targetValue = 90,
        metricType = MetricType.BEST_SURVIVAL_SECONDS
    ),
    MASTER_OF_THE_FOREST(
        id = "master_of_the_forest",
        title = "Master of the Road",
        description = "Score 150 in a single unbroken run.",
        targetValue = 150,
        metricType = MetricType.BEST_RUN_SCORE
    ),
    NIGHT_RUNNER(
        id = "night_runner",
        title = "Seasoned Wayfarer",
        description = "Accumulate 5 minutes of total survival time.",
        targetValue = 300,
        metricType = MetricType.TOTAL_SURVIVAL_SECONDS
    ),
    THEME_COLLECTOR(
        id = "theme_collector",
        title = "World Explorer",
        description = "Unlock at least 4 road worlds.",
        targetValue = 4,
        metricType = MetricType.UNLOCKED_THEMES
    );

    enum class MetricType {
        TOTAL_TREES,
        TOTAL_GAMES,
        BEST_RUN_SCORE,
        BEST_SURVIVAL_SECONDS,
        TOTAL_SURVIVAL_SECONDS,
        UNLOCKED_THEMES
    }
}

enum class TreeVariant {
    PINE_CONIFER,
    GNARLED_OAK,
    TALL_CYPRESS,
    TWIN_TRUNK,
    ANCIENT_DEADWOOD
}

class RoadSegment(
    var z: Float = 0f,
    var seedIndex: Int = 0
)

class TreeObstacle {
    var active: Boolean = false
    var x: Float = 0f
    var z: Float = 0f
    var trunkRadius: Float = 0.45f
    var heightScale: Float = 1f
    var widthScale: Float = 1f
    var rotationDeg: Float = 0f
    var swayPhase: Float = 0f
    var variant: TreeVariant = TreeVariant.PINE_CONIFER
    var obstacleType: ObstacleType = ObstacleType.FULL_TRUNK
    var passed: Boolean = false
    var isDecorativeBorder: Boolean = false

    fun reset() {
        active = false
        x = 0f
        z = 0f
        trunkRadius = 0.45f
        heightScale = 1f
        widthScale = 1f
        rotationDeg = 0f
        swayPhase = 0f
        variant = TreeVariant.PINE_CONIFER
        obstacleType = ObstacleType.FULL_TRUNK
        passed = false
        isDecorativeBorder = false
    }
}

class CoinItem {
    var active: Boolean = false
    var collected: Boolean = false
    var x: Float = 0f
    var y: Float = 0.72f
    var z: Float = 0f
    var spinPhase: Float = 0f

    fun reset() {
        active = false
        collected = false
        x = 0f
        y = 0.72f
        z = 0f
        spinPhase = 0f
    }
}

class ForestParticle {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var z: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var vz: Float = 0f
    var size: Float = 0.1f
    var alpha: Float = 0.8f
    var phase: Float = 0f
}

class CoinBurstParticle {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var z: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var vz: Float = 0f
    var age: Float = 0f
    var maxAge: Float = 0.45f
    var size: Float = 0.18f
}

data class PlayerRenderSnapshot(
    val x: Float = 0f,
    val y: Float = 0f,
    val lateralVelocity: Float = 0f,
    val runCycle: Float = 0f,
    val forwardSpeed: Float = 12.8f,
    val deathProgress: Float = 0f,
    val isDying: Boolean = false,
    val isJumping: Boolean = false,
    val isSliding: Boolean = false,
    val slideProgress: Float = 0f,
    val landingProgress: Float = 0f,
    val isIdle: Boolean = false,
    val laneIndex: Int = 0,
    val score: Int = 0,
    val coinsCollected: Int = 0,
    val distanceMeters: Int = 0,
    val survivalMs: Long = 0L,
    val difficultyLevel: Float = 0f,
    val stage: DifficultyStage = DifficultyStage.STAGE_1_ENTRANCE
)

data class RunEndSummary(
    val score: Int,
    val previousBest: Int,
    val isNewRecord: Boolean,
    val survivalMs: Long,
    val themeUsed: GameTheme,
    val forestPointsEarned: Int = score,
    val totalForestPoints: Int = score,
    val coinsEarned: Int = 0,
    val totalCoins: Int = 0,
    val distanceMeters: Int = 0,
    val stageReached: DifficultyStage = DifficultyStage.STAGE_1_ENTRANCE,
    val newlyUnlockedAchievements: List<Achievement> = emptyList(),
    val newlyUnlockedThemes: List<GameTheme> = emptyList(),
    val newlyUnlockedCosmetics: List<CharacterCosmetic> = emptyList()
) {
    val scoreImprovement: Int get() = (score - previousBest).coerceAtLeast(0)
}
