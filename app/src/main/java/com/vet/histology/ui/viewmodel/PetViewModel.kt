package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.manager.EvolutionProgress
import com.vet.histology.manager.PetManager
import com.vet.histology.ui.screens.pet.PetAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetViewModel(
    private val petManager: PetManager
) : ViewModel() {

    private companion object {
        const val FEED_COOLDOWN_MS = 30_000L
        const val PLAY_COOLDOWN_MS = 10_000L
    }

    val petName = petManager.getPetName().stateIn(viewModelScope, SharingStarted.Eagerly, "Клеточка")
    val petStage = petManager.getPetStage().stateIn(viewModelScope, SharingStarted.Eagerly, 1)
    val petExp = petManager.getPetExp().stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val petEnergy = petManager.getPetEnergy().stateIn(viewModelScope, SharingStarted.Eagerly, 100)
    val petMaxEnergy = petManager.getPetMaxEnergy().stateIn(viewModelScope, SharingStarted.Eagerly, 200)
    val petFood = petManager.getPetFood().stateIn(viewModelScope, SharingStarted.Eagerly, 3)
    val equippedParts = petManager.getEquippedParts().stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val maxSlots = petManager.getMaxSlots().stateIn(viewModelScope, SharingStarted.Eagerly, 2)
    val evolutionProgress = petManager.getEvolutionProgress().stateIn(viewModelScope, SharingStarted.Eagerly, EvolutionProgress(1, 1, 0f, 0, 0, false))
    val inventory = petManager.getInventory().stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val unlockedComponents = petManager.getUnlockedComponents().stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val unlockedRecipes = petManager.getUnlockedRecipes().stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val isGoldenSkinUnlocked = petManager.isGoldenSkinUnlocked().stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _toastMessage = MutableStateFlow<Pair<String, String>?>(null)
    val toastMessage: StateFlow<Pair<String, String>?> = _toastMessage.asStateFlow()

    private val _currentAction = MutableStateFlow<PetAction?>(null)
    val currentAction: StateFlow<PetAction?> = _currentAction.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var lastFeedTime = 0L
    private var lastPlayTime = 0L

    fun getStageName(s: Int): String = petManager.getStageName(s)
    fun getStageEmoji(s: Int): String = petManager.getStageEmoji(s)
    fun getRarityColor(r: Int): String = petManager.getRarityColor(r)
    fun getRarityName(r: Int): String = petManager.getRarityName(r)
    fun getRaritySymbol(r: Int): String = petManager.getRaritySymbol(r)

    /** Кормление: тратит 1 еду, даёт ATP. Не даёт XP. Кулдаун 30 сек. */
    fun feedPet() {
        viewModelScope.launch {
            if (_isLoading.value) return@launch
            val now = System.currentTimeMillis()
            if (now - lastFeedTime < FEED_COOLDOWN_MS) {
                val left = (FEED_COOLDOWN_MS - (now - lastFeedTime)) / 1000
                _toastMessage.value = "⏳ Питомец ещё ест. Подождите ${left}с" to "⏳"
                return@launch
            }
            _isLoading.value = true
            try {
                if (petFood.first() <= 0) {
                    _toastMessage.value = "🍖 Нет еды! Изучай слайды и проходи тесты" to "🍖"
                    return@launch
                }
                if (petEnergy.first() >= petMaxEnergy.first()) {
                    _toastMessage.value = "😅 Питомец не голоден!" to "😅"
                    return@launch
                }
                if (petManager.feedPet()) {
                    lastFeedTime = now
                    _currentAction.value = PetAction.Feed
                    _toastMessage.value = "🍖 Покормлено! +${PetManager.FEED_ATP_GAIN} ATP" to "🍖"
                    delay(2000); _currentAction.value = null
                } else {
                    _toastMessage.value = "❌ Не хватило еды" to "❌"
                }
            } catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    /** Игра: тратит ATP, даёт немного XP. Кулдаун 10 сек. */
    fun playWithPet() {
        viewModelScope.launch {
            if (_isLoading.value) return@launch
            val now = System.currentTimeMillis()
            if (now - lastPlayTime < PLAY_COOLDOWN_MS) {
                val left = (PLAY_COOLDOWN_MS - (now - lastPlayTime)) / 1000
                _toastMessage.value = "⏳ Питомец отдыхает. Подождите ${left}с" to "⏳"
                return@launch
            }
            _isLoading.value = true
            try {
                if (petEnergy.first() < PetManager.PLAY_ATP_COST) {
                    _toastMessage.value = "⚡ Мало энергии! Покорми питомца" to "⚡"
                    return@launch
                }
                if (petManager.consumePetEnergy(PetManager.PLAY_ATP_COST)) {
                    petManager.addPetExp(PetManager.PLAY_XP_GAIN)
                    lastPlayTime = now
                    _currentAction.value = PetAction.Play
                    _toastMessage.value = "🎮 Играем! +${PetManager.PLAY_XP_GAIN} XP" to "🎮"
                    delay(2000); _currentAction.value = null
                } else { _toastMessage.value = "❌ Не хватило энергии" to "❌" }
            } catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    fun setAction(action: PetAction) {
        viewModelScope.launch { _currentAction.value = action; delay(2000); _currentAction.value = null }
    }
    fun clearAction() { _currentAction.value = null }
    fun clearToast() { _toastMessage.value = null }

    fun equipPart(partId: String) {
        viewModelScope.launch {
            if (_isLoading.value) return@launch; _isLoading.value = true
            try {
                val ok = petManager.equipPart(partId)
                _toastMessage.value = if (ok) "✅ Экипировано!" to "✅" else "❌ Не удалось" to "❌"
            } catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    fun unequipPart(partId: String) {
        viewModelScope.launch {
            if (_isLoading.value) return@launch; _isLoading.value = true
            try { petManager.unequipPart(partId); _toastMessage.value = "✅ Снято!" to "✅" }
            catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    fun craftPart(recipeId: String) {
        viewModelScope.launch {
            if (_isLoading.value) return@launch; _isLoading.value = true
            try {
                val ok = petManager.craftPart(recipeId)
                _toastMessage.value = if (ok) "🔧 Часть создана!" to "🔧" else "❌ Недостаточно ресурсов" to "❌"
            } catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    fun checkGoldenSkin() {
        viewModelScope.launch {
            if (_isLoading.value) return@launch; _isLoading.value = true
            try { if (petManager.checkGoldenSkin()) _toastMessage.value = "👑 Золотой скин разблокирован!" to "👑" }
            catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            if (_isLoading.value) return@launch; _isLoading.value = true
            try { petManager.resetGame(); _toastMessage.value = "🔄 Игра сброшена" to "🔄" }
            catch (e: Exception) { _toastMessage.value = "❌ Ошибка: ${e.message}" to "❌" }
            finally { _isLoading.value = false }
        }
    }

    class Factory(private val petManager: PetManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PetViewModel::class.java)) return PetViewModel(petManager) as T
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}