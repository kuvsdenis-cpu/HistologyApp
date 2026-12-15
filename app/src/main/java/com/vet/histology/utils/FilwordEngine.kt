package com.vet.histology.utils

import org.json.JSONObject
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.random.Random

data class FilwordTerm(val word: String, val display: String, val definition: String)
data class FilwordPlacement(val term: FilwordTerm, val cells: List<Pair<Int, Int>>)
data class FilwordPuzzle(val size: Int, val grid: List<CharArray>, val placements: List<FilwordPlacement>)

object FilwordGenerator {
    private val DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val FALLBACK = "АБВГДЕЖЗИКЛМНОПРСТУФХЦЧШЭЮЯ".toList()

    fun parseTerms(json: String): List<FilwordTerm> {
        val out = mutableListOf<FilwordTerm>()
        val obj = JSONObject(json)
        val keys = obj.keys()
        while (keys.hasNext()) {
            val text = obj.getString(keys.next())
            for (chunk in text.split("<b>")) {
                val close = chunk.indexOf("</b>")
                if (close <= 0) continue
                val raw = chunk.substring(0, close).trim()
                val rest = chunk.substring(close + 4)
                val dash = rest.indexOf('–')
                if (dash < 0 || dash > 2) continue
                if (!raw.matches(Regex("^[А-Яа-яЁё\\s\\-]+$"))) continue
                val def = rest.substring(dash + 1).substringBefore("(См. также")
                    .replace("<i>", "").replace("</i>", "").replace("<br>", " ")
                    .replace("•", " ").replace(Regex("\\s+"), " ").trim()
                val display = raw.substringBefore('(').trim()
                val word = display.replace(Regex("[^А-Яа-яЁё]"), "").uppercase()
                if (word.length in 4..12 && def.length > 10) out.add(FilwordTerm(word, display, def))
            }
        }
        return out.distinctBy { it.word }
    }

    /**
     * ВАРИАНТ A: плотная сетка.
     * Размер вычисляется из суммарной длины слов под покрытие ~80%,
     * слов больше (6 / 9 / 12), «мёртвых» букв остаётся ~20% вместо ~50%.
     */
    fun generate(terms: List<FilwordTerm>, difficulty: Int, attempt: Int = 0): FilwordPuzzle {
        val (wordCount, minSize, maxSize) = when (difficulty) {
            0 -> Triple(6, 6, 8)
            1 -> Triple(9, 8, 10)
            else -> Triple(12, 10, 12)
        }
        val pool = terms.filter { it.word.length in 4..12 }.shuffled(Random)
        val chosen = pool.take(wordCount).sortedByDescending { it.word.length }
        val totalLetters = chosen.sumOf { it.word.length }

        // размер под покрытие ~80%: size² * 0.8 >= totalLetters
        var size = ceil(sqrt(totalLetters.toDouble() / 0.8)).toInt().coerceIn(minSize, maxSize)
        if (attempt > 0) size = (size + 1).coerceAtMost(maxSize) // повторная попытка — чуть просторнее

        val grid = Array(size) { CharArray(size) { ' ' } }
        val pl = mutableListOf<FilwordPlacement>()
        for (t in chosen) {
            tryPlace(grid, t.word)?.let { cells ->
                cells.forEachIndexed { i, (r, c) -> grid[r][c] = t.word[i] }
                pl.add(FilwordPlacement(t, cells))
            }
        }
        if (pl.size < 3 && attempt < 3) return generate(terms, difficulty, attempt + 1)

        val letters = pl.flatMap { it.term.word.toList() }.distinct().ifEmpty { FALLBACK }
        for (r in 0 until size) for (c in 0 until size) {
            if (grid[r][c] == ' ') grid[r][c] = letters.random(Random)
        }
        return FilwordPuzzle(size, grid.map { it.copyOf() }, pl)
    }

    private fun tryPlace(grid: Array<CharArray>, word: String): List<Pair<Int, Int>>? {
        val size = grid.size
        repeat(300) {
            val cells = mutableListOf<Pair<Int, Int>>()
            val used = mutableSetOf<Pair<Int, Int>>()
            var r = Random.nextInt(size); var c = Random.nextInt(size)
            var dir = Random.nextInt(4); var turns = 0; var ok = true
            for (i in word.indices) {
                val cell = r to c
                if (cell in used || grid[r][c] != ' ') { ok = false; break }
                used.add(cell); cells.add(cell)
                if (i < word.lastIndex) {
                    if (turns < 2 && Random.nextFloat() < 0.3f) {
                        dir = if (dir < 2) listOf(2, 3).random(Random) else listOf(0, 1).random(Random)
                        turns++
                    }
                    r += DIRS[dir].first; c += DIRS[dir].second
                    if (r !in 0 until size || c !in 0 until size) { ok = false; break }
                }
            }
            if (ok) return cells
        }
        return null
    }
}