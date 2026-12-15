package com.vet.histology.quest.data

import android.content.Context
import com.google.gson.Gson
import com.vet.histology.quest.model.QuestState

class QuestSaveManager(context: Context) {
    private val prefs = context.getSharedPreferences("quest_state", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): QuestState? = runCatching {
        prefs.getString("state", null)?.let { gson.fromJson(it, QuestState::class.java) }
    }.getOrNull()

    fun save(state: QuestState) {
        prefs.edit().putString("state", gson.toJson(state)).apply()
    }

    fun clear() {
        prefs.edit().remove("state").apply()
    }
}
