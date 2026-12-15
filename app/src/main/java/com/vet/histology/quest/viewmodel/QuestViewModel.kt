package com.vet.histology.quest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vet.histology.quest.data.QuestRepository
import com.vet.histology.quest.data.QuestSaveManager
import com.vet.histology.quest.model.QuestBranch
import com.vet.histology.quest.model.QuestCharacter
import com.vet.histology.quest.model.QuestEffect
import com.vet.histology.VetApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.vet.histology.quest.model.QuestChoice
import com.vet.histology.quest.model.QuestNode
import com.vet.histology.quest.model.QuestState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class QuestViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = QuestRepository(app)
    private val saves = QuestSaveManager(app)

    val saved: QuestState? = saves.load()

    private val _state = MutableStateFlow(saved ?: QuestState())
    val state: StateFlow<QuestState> = _state.asStateFlow()

    private val _node = MutableStateFlow<QuestNode?>(null)
    val node: StateFlow<QuestNode?> = _node.asStateFlow()

    private val _mirror = MutableStateFlow<String?>(null)
    val mirror: StateFlow<String?> = _mirror.asStateFlow()

    private var started = false
    private var pendingMirror: String? = null

    private val petManager = VetApplication.petManager

    val petName: StateFlow<String> = petManager.getPetName()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Питомец")
    val petEmoji: StateFlow<String> = petManager.getPetStage()
        .map { petManager.getStageEmoji(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "🐾")

    private val _viewed = MutableStateFlow<Set<String>>(emptySet())
    val viewed: StateFlow<Set<String>> = _viewed.asStateFlow()

    init {
        viewModelScope.launch {
            petManager.getGameViewedSlidesFlow().collect { _viewed.value = it }
        }
    }

    private val sectionSlidesCache = mutableMapOf<String, Set<String>>()
    private fun sectionSlideIds(id: String): Set<String> = sectionSlidesCache.getOrPut(id) {
        VetApplication.atlasRepository.getSlidesFromSection(id).map { it.id }.toSet()
    }

    fun isAvailable(choice: QuestChoice): Boolean {
        val s = _state.value
        if (!s.meets(choice.requirements)) return false
        val req = choice.requirements
        req.viewedSlide?.let { if (!_viewed.value.contains(it)) return false }
        req.viewedSection?.let { sec ->
            if (_viewed.value.none { it in sectionSlideIds(sec) }) return false
        }
        return true
    }

    fun ensureStarted() {
        if (started) return
        started = true
        val s = saved
        if (s != null) {
            _state.value = s
            loadNode(s.chapterId, s.currentNode)
            autoAdvanceIfTerminal()
        } else {
            newGame(QuestCharacter.MIRA)
        }
    }

    fun continueGame() {
        val s = saved ?: return
        started = true
        _state.value = s
        loadNode(s.chapterId, s.currentNode)
        autoAdvanceIfTerminal()
    }

    fun newGame(character: QuestCharacter) {
        started = true
        saves.clear()
        _state.value = QuestState(
            character = character,
            elements = if (character == QuestCharacter.ASYA)
                setOf("IGNIS", "AQUA", "TERRA", "AER", "SPIRITUS") else emptySet()
        )
        loadNode("prologue", "p01")
    }

    fun choose(choice: QuestChoice) {
        val s = _state.value
        if (!s.meets(choice.requirements)) return
        pendingMirror = choice.mirror
        _state.value = s.apply(choice.effects)
        val ef = choice.effects
        if (ef.petExp != 0 || ef.petFood != 0 || ef.petEnergy != 0 || ef.unlockComponents.isNotEmpty()) {
            viewModelScope.launch {
                if (ef.petExp != 0) petManager.addPetExp(ef.petExp)
                if (ef.petFood != 0) petManager.addPetFood(ef.petFood)
                if (ef.petEnergy != 0) petManager.addPetEnergy(ef.petEnergy)
                ef.unlockComponents.forEach { petManager.unlockComponent(it) }
            }
        }
        if (ef.elements.isNotEmpty()) {
            viewModelScope.launch {
                ef.elements.forEach { petManager.unlockComponent("quest_" + it.lowercase()) }
                petManager.addPetExp(2 * ef.elements.size)
            }
        }
        loadNode(_state.value.chapterId, choice.next)
    }

    private fun loadNode(chapterId: String, nodeId: String) {
        val chapter = repo.loadChapter(chapterId) ?: return
        var node = chapter.nodes[nodeId] ?: return
        if (node.id == chapter.start && chapter.themeSection.isNotEmpty() &&
            "bonus_${chapter.id}" !in _state.value.flags
        ) {
            val ids = sectionSlideIds(chapter.themeSection)
            val seen = _viewed.value.count { it in ids }
            if (ids.isNotEmpty() && seen >= 3) {
                _state.value = _state.value.apply(
                    QuestEffect(knowledge = 10, flags = listOf("bonus_${chapter.id}"))
                )
                _mirror.value = "📚 Поля профессора: ты уже смотрел($seen) слайдов этого раздела в атласе — глава начинается с +10 знания."
            } else {
                _state.value = _state.value.copy(flags = _state.value.flags + "bonus_${chapter.id}")
            }
        }
        if (node.branchLock) {
            val b = _state.value.detectBranch()
            val pathFlag = "path_" + b.name.lowercase()
            _state.value = _state.value.copy(branch = b, flags = _state.value.flags + pathFlag)
            node = node.copy(text = branchLetter(b, _state.value.secondaryBranch()) + "\n\n" + node.text)
        }
        if (node.ending != null) {
            _state.value = _state.value.copy(endings = _state.value.endings + node.ending)
            viewModelScope.launch {
                petManager.addPetFood(3); petManager.addPetEnergy(20); petManager.addPetExp(15)
            }
        }
        _state.value = _state.value.copy(currentNode = nodeId, chapterId = chapterId)
        _mirror.value = node.mirror ?: pendingMirror
        pendingMirror = null
        _node.value = node
        saves.save(_state.value)
    }

    val hasNextChapter: Boolean
        get() {
            val order = repo.chapterOrder()
            val idx = order.indexOf(_state.value.chapterId)
            return idx >= 0 && idx + 1 < order.size && repo.loadChapter(order[idx + 1]) != null
        }

    fun goNextChapter() {
        val order = repo.chapterOrder()
        val idx = order.indexOf(_state.value.chapterId)
        if (idx < 0 || idx + 1 >= order.size) return
        val nextId = order[idx + 1]
        val next = repo.loadChapter(nextId) ?: return
        _state.value = _state.value.copy(chapterId = nextId, time = 100)
        started = true
        loadNode(nextId, next.start)
    }

    private fun autoAdvanceIfTerminal() {
        val n = _node.value ?: return
        if (n.choices.isEmpty() && n.ending != null && hasNextChapter) goNextChapter()
    }

    private fun branchLetter(primary: QuestBranch, secondary: QuestBranch): String {
        val main = when (primary) {
            QuestBranch.SCHOLAR -> "Ты не бросился открывать то, что закрыто, — ты сперва подумал. Это редкость. Лаборатория таких привечает: она любит, когда её понимают, а не ломают."
            QuestBranch.SHADOW -> "Мне пишут, что ты вошёл не через дверь. Узнаю повадку. Таким, как ты, я и оставлял эту лабораторию — тихим, упрямым и никому не верящим на слово."
            QuestBranch.HEART -> "Ты пошёл к людям — и люди открыли тебе двери. Это самый старый вид магии, старше алхимии. Береги его: в лаборатории он понадобится тебе больше, чем ты думаешь."
            QuestBranch.ALCHEMIST -> "Мне доложили, что ты подбираешь всё, что блестит, греется и плохо лежит. Лаборатория любит жадных до сути. Но помни: каждый элемент, который ты взял, однажды попросит что-то взамен."
            else -> "Ты начал путь. Что из этого выйдет — покажет время."
        }
        val sub = when (secondary) {
            QuestBranch.SCHOLAR -> "\n\n…А ещё ты задавал вопросы. Это хорошо: в этой лаборатории вопросы выживают дольше, чем ответы."
            QuestBranch.SHADOW -> "\n\n…А ещё ты умеешь молчать там, где другие болтают. Запомни это чувство — впереди залы, где тишина спасает."
            QuestBranch.HEART -> "\n\n…А ещё ты не забыл, что рядом живые. Не разучись: один я эту лабораторию не вытянул — потому и пишу тебе."
            QuestBranch.ALCHEMIST -> "\n\n…А ещё ты тянешься ко всему, что звенит и светится. Держи своего зверя ближе — он чувствует элементы раньше людей."
            else -> ""
        }
        val closing = "\n\nНачни с Зала Эпителия — он помнит меня лучше остальных. Найди то, что покрывает, но не прячет. И помни: четыре пути ведут к одному сердцу, но каждый — своей дорогой.\nТвой С."
        return main + sub + closing
    }
}
