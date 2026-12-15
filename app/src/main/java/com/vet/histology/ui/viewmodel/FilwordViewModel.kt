package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.manager.PetManager
import com.vet.histology.utils.FilwordGenerator
import com.vet.histology.utils.FilwordPuzzle
import com.vet.histology.utils.FilwordTerm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

class FilwordViewModel(private val petManager: PetManager) : ViewModel() {
    companion object {
        fun factory(pm: PetManager) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = FilwordViewModel(pm) as T
        }
    }

    private var difficulty = 1
    private val _terms = MutableStateFlow<List<FilwordTerm>>(emptyList())
    private val _puzzle = MutableStateFlow<FilwordPuzzle?>(null)
    val puzzle: StateFlow<FilwordPuzzle?> = _puzzle.asStateFlow()
    private val _found = MutableStateFlow<Set<String>>(emptySet())
    val found: StateFlow<Set<String>> = _found.asStateFlow()
    private val _selection = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val selection: StateFlow<List<Pair<Int, Int>>> = _selection.asStateFlow()
    private val _lastDef = MutableStateFlow<String?>(null)
    val lastDef: StateFlow<String?> = _lastDef.asStateFlow()
    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    fun start(json: String, d: Int) {
        difficulty = d
        _terms.value = FilwordGenerator.parseTerms(json)
        newPuzzle()
    }

    fun setDifficulty(d: Int) { difficulty = d; newPuzzle() }

    fun newPuzzle() {
        if (_terms.value.isEmpty()) return
        _puzzle.value = FilwordGenerator.generate(_terms.value, difficulty)
        _found.value = emptySet(); _selection.value = emptyList(); _lastDef.value = null; _done.value = false
    }

    fun onCellDown(r: Int, c: Int) { _selection.value = listOf(r to c) }

    fun onCellEnter(r: Int, c: Int) {
        val s = _selection.value
        if (s.isEmpty() || s.last() == r to c) return
        if (s.size >= 2 && s[s.size - 2] == r to c) { _selection.value = s.dropLast(1); return }
        val (lr, lc) = s.last()
        if (abs(lr - r) + abs(lc - c) == 1 && !s.contains(r to c)) _selection.value = s + (r to c)
    }

    fun onCellUp() {
        val s = _selection.value; val pz = _puzzle.value ?: return
        _selection.value = emptyList()
        if (s.size < 3) return
        val w = s.joinToString("") { (r, c) -> pz.grid[r][c].toString() }
        val p = pz.placements.find { it.term.word == w || it.term.word == w.reversed() }
        if (p != null && !_found.value.contains(p.term.word)) {
            _found.value += p.term.word
            _lastDef.value = "📖 ${p.term.display} — ${p.term.definition}"
            viewModelScope.launch { petManager.addPetFood(1); petManager.addPetEnergy(5); petManager.addPetExp(3) }
            if (_found.value.size == pz.placements.size) {
                _done.value = true
                viewModelScope.launch { petManager.addPetFood(3); petManager.addPetEnergy(20); petManager.addPetExp(15) }
            }
        }
    }
}