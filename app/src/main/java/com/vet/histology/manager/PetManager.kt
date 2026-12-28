package com.vet.histology.manager

import android.content.Context
import com.vet.histology.data.datastore.GamePreferences
import com.vet.histology.data.model.CraftRecipe
import com.vet.histology.data.model.ElementRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import com.vet.histology.data.repository.CloudContentRepository

data class CombineResult(
    val success: Boolean,
    val recipe: CraftRecipe? = null,
    val message: String,
    val firstDiscovery: Boolean = false
)

class PetManager(
    private val context: Context,
    private val gamePrefs: GamePreferences
) {
    companion object {
        // ===== ЭВОЛЮЦИЯ =====
        private const val XP_STAGE_2 = 800
        private const val XP_STAGE_3 = 2500
        private const val XP_STAGE_4 = 5000
        private const val PARTS_STAGE_2 = 2
        private const val PARTS_STAGE_3 = 4
        private const val PARTS_STAGE_4 = 6
        private const val MAX_STAGE = 4

        // ===== ЭКОНОМИКА (утверждено) =====
        const val FEED_ATP_GAIN = 10
        const val FEED_FOOD_COST = 1
        const val PLAY_ATP_COST = 10
        const val PLAY_XP_GAIN = 5
        const val CRAFT_ENERGY_COST = 15
        const val FAIL_ATP_COST = 3
        const val HINT_ATP_COST = 150
        private const val ENERGY_PER_SLIDE = 5
        private const val XP_PER_SLIDE = 10
        private const val FOOD_PER_SLIDE = 1
        private const val FOOD_PER_QUIZ = 2
        private const val FOOD_PER_COLLOQUIUM = 3
        private const val ENERGY_PER_QUIZ = 30
        private const val ENERGY_PER_COLLOQUIUM = 50
        private const val ENERGY_PER_ACHIEVEMENT = 30
        private const val XP_DISCOVERY = 10
        private const val XP_PART_MULTIPLIER = 15
        private const val FOOD_REGEN_MS = 60L * 60 * 1000
    }

    // ===== СОБЫТИЯ =====
    private val _newRecipeUnlocked = MutableSharedFlow<String>()
    val newRecipeUnlocked: SharedFlow<String> = _newRecipeUnlocked.asSharedFlow()
    private val _newComponentUnlocked = MutableSharedFlow<String>()
    val newComponentUnlocked: SharedFlow<String> = _newComponentUnlocked.asSharedFlow()
    private val _petEvolved = MutableSharedFlow<Int>()
    val petEvolved: SharedFlow<Int> = _petEvolved.asSharedFlow()

    // ===== БАЗОВЫЕ ГЕТТЕРЫ =====
    suspend fun setPetName(name: String) { gamePrefs.setPetName(name) }
    fun getPetName(): Flow<String> = gamePrefs.getPetName()
    fun getPetStage(): Flow<Int> = gamePrefs.getPetStage()
    fun getPetExp(): Flow<Int> = gamePrefs.getPetExp()
    fun getPetEnergy(): Flow<Int> = gamePrefs.getPetEnergy()
    fun getPetMaxEnergy(): Flow<Int> = gamePrefs.getPetMaxEnergy()
    fun getPetFood(): Flow<Int> = gamePrefs.getPetFood()

    suspend fun addPetExp(amount: Int): Int { val e = gamePrefs.addPetExp(amount); checkAndEvolve(); return e }
    suspend fun addPetEnergy(amount: Int) { gamePrefs.addPetEnergy(amount) }
    suspend fun consumePetEnergy(amount: Int): Boolean = gamePrefs.consumePetEnergy(amount)
    suspend fun addPetFood(amount: Int) { gamePrefs.addPetFood(amount) }
    suspend fun consumePetFood(amount: Int): Boolean = gamePrefs.consumePetFood(amount)

    // ===== РЕГЕН ЕДЫ (+1/60 мин, кап 10) =====
    suspend fun regenFood() {
        val last = gamePrefs.getLastFoodRegenMs().first()
        val now = System.currentTimeMillis()
        if (last <= 0L) { gamePrefs.setLastFoodRegenMs(now); return }
        val gained = ((now - last) / FOOD_REGEN_MS).toInt()
        if (gained > 0) {
            gamePrefs.addPetFood(gained)
            gamePrefs.setLastFoodRegenMs(last + gained * FOOD_REGEN_MS)
        }
    }

    // ===== КОРМЛЕНИЕ =====
    suspend fun feedPet(): Boolean {
        regenFood()
        if (!gamePrefs.consumePetFood(FEED_FOOD_COST)) return false
        gamePrefs.addPetEnergy(FEED_ATP_GAIN)
        return true
    }

    // ===== ЭВОЛЮЦИЯ =====
    suspend fun checkAndEvolve() {
        val stage = getPetStage().first()
        val exp = getPetExp().first()
        val parts = getEquippedParts().first().size
        val newStage = when {
            stage < 2 && exp >= XP_STAGE_2 && parts >= PARTS_STAGE_2 -> 2
            stage < 3 && exp >= XP_STAGE_3 && parts >= PARTS_STAGE_3 -> 3
            stage < 4 && exp >= XP_STAGE_4 && parts >= PARTS_STAGE_4 -> 4
            else -> stage
        }
        if (newStage > stage) { gamePrefs.setPetStage(newStage); _petEvolved.emit(newStage) }
    }

    fun getEvolutionProgress(): Flow<EvolutionProgress> = getPetExp().map { exp ->
        val stage = getPetStage().first()
        val nextExp = when (stage) { 1 -> XP_STAGE_2; 2 -> XP_STAGE_3; 3 -> XP_STAGE_4; else -> XP_STAGE_4 }
        val curExp = when (stage) { 1 -> 0; 2 -> XP_STAGE_2; 3 -> XP_STAGE_3; else -> XP_STAGE_4 }
        val progress = if (stage < MAX_STAGE)
            ((exp - curExp).toFloat() / (nextExp - curExp)).coerceIn(0f, 1f) else 1f
        EvolutionProgress(stage, if (stage < MAX_STAGE) stage + 1 else stage, progress, exp,
            if (stage < MAX_STAGE) nextExp else exp, stage >= MAX_STAGE)
    }

    // ===== ЭЛЕМЕНТЫ (L1 из слайдов + открытые крафтом) =====
    suspend fun unlockComponent(componentId: String) {
        val already = gamePrefs.isComponentUnlocked(componentId).first()
        gamePrefs.unlockComponent(componentId)
        if (!already) _newComponentUnlocked.emit(componentId)
    }
    fun getGameViewedSlidesFlow(): Flow<Set<String>> = gamePrefs.getGameViewedSlides()
    fun getUnlockedComponents(): Flow<Set<String>> = gamePrefs.getUnlockedComponents()
    fun isComponentUnlocked(id: String): Flow<Boolean> = gamePrefs.isComponentUnlocked(id)

    private suspend fun getAvailableItems(): Set<String> =
        gamePrefs.getUnlockedComponents().first() + gamePrefs.getInventory().first().keys

    // ===== РЕЦЕПТЫ =====
    suspend fun unlockRecipe(id: String) { gamePrefs.unlockRecipe(id) }
    fun getUnlockedRecipes(): Flow<Set<String>> = gamePrefs.getUnlockedRecipes()
    fun isRecipeUnlocked(id: String): Flow<Boolean> = gamePrefs.isRecipeUnlocked(id)
    fun getDiscoveredRecipes(): Flow<Set<String>> = gamePrefs.getDiscoveredRecipes()

    // ===== АЛХИМИЯ: комбинация 2–4 элементов (с диагностикой) =====
    suspend fun tryCombine(selected: List<String>): CombineResult {
        regenFood()
        if (selected.size < 2 || selected.size > 4)
            return CombineResult(false, null, "Выберите от 2 до 4 элементов")

        val recipe = cachedRecipes.find { it.ingredients.sorted() == selected.sorted() }

        // ДИАГНОСТИКА: рецепта нет — показываем, что именно было выбрано
        if (recipe == null) {
            gamePrefs.incrementFailedCrafts()
            return if (gamePrefs.consumePetEnergy(FAIL_ATP_COST))
                CombineResult(false, null, "💨 Ничего не произошло (−$FAIL_ATP_COST ATP): ${selected.sorted().joinToString("+")}")
            else CombineResult(false, null, "⚡ Недостаточно ATP для эксперимента")
        }

        // Ворота знаний: показывают id рецепта и нужный слайд
        recipe.requiredSlide?.let { slide ->
            if (!gamePrefs.getGameViewedSlides().first().contains(slide))
                return CombineResult(false, recipe, "📖 Не хватает знаний: рецепт «${recipe.id}» требует слайд $slide")
        }

        if (!gamePrefs.consumePetEnergy(CRAFT_ENERGY_COST))
            return CombineResult(false, recipe, "⚡ Недостаточно ATP для крафта")

        return applyCraftSuccess(recipe)
    }

    private suspend fun applyCraftSuccess(recipe: CraftRecipe): CombineResult {
        gamePrefs.incrementCrafts()
        if (recipe.partType != null) {
            gamePrefs.addToInventory(recipe.result, 1)
            if (recipe.result == "full_organism") gamePrefs.incrementCreatedOrganisms()
        } else {
            unlockComponent(recipe.result)
        }
        val first = gamePrefs.markRecipeDiscovered(recipe.id)
        if (first) {
            val xp = if (recipe.partType != null) XP_PART_MULTIPLIER * recipe.rarity.coerceAtLeast(1) else XP_DISCOVERY
            addPetExp(xp)
            _newRecipeUnlocked.emit(recipe.id)
        }
        checkAndEvolve()
        val name = ElementRegistry.name(recipe.result)
        return CombineResult(true, recipe, if (first) "✨ Открытие: $name!" else "✅ $name", first)
    }

    // ===== LEGACY для старых экранов =====
    suspend fun craftPart(recipeId: String): Boolean {
        val recipe = getRecipeById(recipeId) ?: return false
        return tryCombine(recipe.ingredients).success
    }

    suspend fun getAvailableRecipes(): Flow<List<CraftRecipe>> = getUnlockedComponents().map { _ ->
        val items = getAvailableItems()
        getAllRecipes().filter { it.isAvailable(items) }
    }

    // ===== ПОДСКАЗКА за 150 ATP =====
    suspend fun buyHint(): String? {
        val discovered = gamePrefs.getDiscoveredRecipes().first()
        val items = getAvailableItems()
        val viewed = gamePrefs.getGameViewedSlides().first()
        val target = cachedRecipes.firstOrNull { r ->
            !discovered.contains(r.id) && r.isAvailable(items) &&
                    (r.requiredSlide == null || viewed.contains(r.requiredSlide))
        } ?: return null
        if (!gamePrefs.consumePetEnergy(HINT_ATP_COST)) return null
        val ing = target.ingredients.joinToString(" + ") { ElementRegistry.name(it) }
        return "💡 $ing → ${ElementRegistry.name(target.result)}"
    }

    // ===== ИНВЕНТАРЬ / ЭКИПИРОВКА =====
    fun getInventory(): Flow<Map<String, Int>> = gamePrefs.getInventory()
    fun getPartCount(partId: String): Flow<Int> = gamePrefs.getPartCount(partId)

    suspend fun equipPart(partId: String): Boolean {
        if (getPartCount(partId).first() <= 0) return false
        if (getEquippedParts().first().size >= getMaxSlots().first()) return false
        gamePrefs.equipPart(partId); checkAndEvolve(); return true
    }
    suspend fun unequipPart(partId: String) { gamePrefs.unequipPart(partId); checkAndEvolve() }
    fun getEquippedParts(): Flow<Set<String>> = gamePrefs.getEquippedParts()
    fun isPartEquipped(id: String): Flow<Boolean> = gamePrefs.isPartEquipped(id)
    fun getMaxSlots(): Flow<Int> = getPetStage().map { when (it) { 1 -> 2; 2 -> 4; 3 -> 6; 4 -> 8; else -> 2 } }

    // ===== ЗАГУЗКА РЕЦЕПТОВ (ingredients 2–4) =====
    // ИСПРАВЛЕНО: isNull() — иначе JSON null превращался в строку "null"
    private val cachedRecipes: List<CraftRecipe> by lazy { loadRecipesFromAssets() }

    private fun loadRecipesFromAssets(): List<CraftRecipe> {
        return try {
            val json = com.vet.histology.data.repository.CloudContentRepository.localFile(context, "craft_recipes.dat")?.readText() ?: context.assets.open("craft_recipes.dat").bufferedReader().use { it.readText() }
            val arr = JSONObject(json).getJSONArray("recipes")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ingredients = if (o.has("ingredients")) {
                    val ia = o.getJSONArray("ingredients"); (0 until ia.length()).map { ia.getString(it) }
                } else {
                    listOf(o.optString("ingredient1", ""), o.optString("ingredient2", "")).filter { it.isNotBlank() }
                }
                CraftRecipe(
                    id = o.getString("id"),
                    ingredient1 = ingredients.getOrNull(0) ?: "",
                    ingredient2 = ingredients.getOrNull(1) ?: "",
                    result = o.getString("result"),
                    ingredients = ingredients,
                    partType = if (o.has("partType") && !o.isNull("partType")) o.getString("partType") else null,
                    rarity = o.optInt("rarity", 0),
                    requiredSlide = if (o.has("requiredSlide") && !o.isNull("requiredSlide")) o.getString("requiredSlide") else null,
                    isDeadEnd = o.optBoolean("isDeadEnd", false)
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("PetManager", "Ошибка загрузки craft_recipes.dat", e)
            emptyList()
        }
    }
    private fun getAllRecipes(): List<CraftRecipe> = cachedRecipes
    fun getRecipeById(recipeId: String): CraftRecipe? = cachedRecipes.find { it.id == recipeId }
    fun getAllRecipesPublic(): List<CraftRecipe> = cachedRecipes

    // ===== ПРОСМОТР СЛАЙДА: элемент ВСЕГДА, награды только первый раз =====
    suspend fun onSlideViewed(slideId: String? = null) {
        if (slideId == null) return
        regenFood()
        ElementRegistry.slideToL1[slideId]?.let { unlockComponent(it) }
        val isNew = gamePrefs.markGameSlideViewed(slideId)
        if (!isNew) return
        addPetFood(FOOD_PER_SLIDE)
        addPetEnergy(ENERGY_PER_SLIDE)
        addPetExp(XP_PER_SLIDE)
    }

    // ===== ВОССТАНОВЛЕНИЕ: L1 за все уже просмотренные слайды =====
    suspend fun syncElementsFromViewedSlides() {
        gamePrefs.getGameViewedSlides().first().forEach { slide ->
            ElementRegistry.slideToL1[slide]?.let { unlockComponent(it) }
        }
    }

    // ===== ТЕСТЫ / КОЛЛОКВИУМЫ =====
    suspend fun onQuizCompleted(score: Int) {
        regenFood()
        addPetFood(FOOD_PER_QUIZ)
        addPetEnergy(ENERGY_PER_QUIZ)
        addPetExp(when { score >= 100 -> 80; score >= 90 -> 60; score >= 70 -> 50; else -> 30 })
    }

    suspend fun onColloquiumCompleted() {
        regenFood()
        addPetFood(FOOD_PER_COLLOQUIUM)
        addPetEnergy(ENERGY_PER_COLLOQUIUM)
        addPetExp(100)
    }

    suspend fun onAchievementUnlocked() { addPetEnergy(ENERGY_PER_ACHIEVEMENT); addPetExp(50) }

    // ===== ЗОЛОТОЙ СКИН =====
    suspend fun checkGoldenSkin(): Boolean {
        val ok = gamePrefs.getCreatedOrganisms().first() >= 5 && getEquippedParts().first().size >= 6
        if (ok && !gamePrefs.isGoldenSkinUnlocked().first()) gamePrefs.setGoldenSkinUnlocked(true)
        return ok
    }
    fun isGoldenSkinUnlocked(): Flow<Boolean> = gamePrefs.isGoldenSkinUnlocked()

    // ===== ВСПОМОГАТЕЛЬНЫЕ =====
    fun getStageName(s: Int) = when (s) { 1 -> "Зигота"; 2 -> "Морула"; 3 -> "Атласный зверь"; 4 -> "Просветленный"; else -> "?" }
    fun getStageEmoji(s: Int) = when (s) { 1 -> "🧫"; 2 -> "🌱"; 3 -> "🐾"; 4 -> "✨"; else -> "❓" }
    fun getRarityColor(r: Int) = when (r) { 1 -> "#4CAF50"; 2 -> "#2196F3"; 3 -> "#9C27B0"; 4 -> "#FF9800"; 5 -> "#FFD700"; else -> "#4CAF50" }
    fun getRarityName(r: Int) = when (r) { 1 -> "Обычный"; 2 -> "Необычный"; 3 -> "Редкий"; 4 -> "Эпический"; 5 -> "Легендарный"; else -> "Обычный" }
    fun getRaritySymbol(r: Int) = when (r) { 1 -> "◆"; 2 -> "◆◆"; 3 -> "◆◆◆"; 4 -> "◆◆◆◆"; 5 -> "◆◆◆◆◆"; else -> "◆" }

    suspend fun resetGame() { gamePrefs.resetAllGameData() }
}

data class EvolutionProgress(
    val currentStage: Int,
    val nextStage: Int,
    val progress: Float,
    val currentExp: Int,
    val nextExp: Int,
    val isMaxStage: Boolean
)