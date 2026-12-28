package com.vet.histology.quest.data

import android.content.Context
import com.vet.histology.quest.model.QuestChapter
import com.vet.histology.quest.model.QuestChoice
import com.vet.histology.quest.model.QuestEffect
import com.vet.histology.quest.model.QuestNode
import com.vet.histology.quest.model.QuestRequirement
import org.json.JSONArray
import org.json.JSONObject
import com.vet.histology.data.repository.CloudContentRepository

class QuestRepository(private val context: Context) {

    private val cache = mutableMapOf<String, QuestChapter>()

    fun loadChapter(id: String): QuestChapter? {
        cache[id]?.let { return it }
        val raw = try {
            com.vet.histology.data.repository.CloudContentRepository.localFile(context, "content/quest/$id.json")?.readText() ?: context.assets.open("content/quest/$id.json").bufferedReader().use { it.readText() }
        } catch (_: Exception) { null } ?: return null
        val chapter = parseChapter(raw) ?: return null
        cache[id] = chapter
        return chapter
    }

    fun chapterOrder(): List<String> = try {
        val raw = com.vet.histology.data.repository.CloudContentRepository.localFile(context, "content/quest/quest_meta.json")?.readText() ?: context.assets.open("content/quest/quest_meta.json")
            .bufferedReader().use { it.readText() }
        val obj = JSONObject(raw)
        val seasons = obj.getJSONArray("seasons")
        val out = mutableListOf<String>()
        for (i in 0 until seasons.length()) {
            val ch = seasons.getJSONObject(i).optJSONArray("chapters") ?: continue
            for (j in 0 until ch.length()) out.add(ch.getString(j))
        }
        out
    } catch (_: Exception) { emptyList() }

    private fun parseChapter(raw: String): QuestChapter? = try {
        val obj = JSONObject(raw)
        val nodesObj = obj.getJSONObject("nodes")
        val nodes = mutableMapOf<String, QuestNode>()
        nodesObj.keys().forEachRemaining { id -> nodes[id] = parseNode(nodesObj.getJSONObject(id)) }
        QuestChapter(obj.getString("id"), obj.optString("title", ""), obj.optString("start", nodes.keys.firstOrNull() ?: ""), nodes, obj.optString("themeSection", ""))
    } catch (_: Exception) { null }

    private fun parseNode(o: JSONObject): QuestNode {
        val choices = mutableListOf<QuestChoice>()
        o.optJSONArray("choices")?.let { arr ->
            for (i in 0 until arr.length()) {
                val c = arr.getJSONObject(i)
                choices.add(
                    QuestChoice(
                        text = c.getString("text"),
                        next = c.getString("next"),
                        requirements = c.optJSONObject("requirements")?.let(::parseReq) ?: QuestRequirement(),
                        effects = c.optJSONObject("effects")?.let(::parseEffect) ?: QuestEffect(),
                        mirror = if (c.has("mirror")) c.getString("mirror") else null,
                        atlasSlide = if (c.has("atlasSlide")) c.getString("atlasSlide") else null,
                        atlasSection = if (c.has("atlasSection")) c.getString("atlasSection") else null
                    )
                )
            }
        }
        return QuestNode(
            id = o.getString("id"),
            title = o.optString("title", ""),
            image = o.optString("image", ""),
            portrait = o.optString("portrait", ""),
            text = o.getString("text"),
            mirror = if (o.has("mirror")) o.getString("mirror") else null,
            branchLock = o.optBoolean("branchLock", false),
            ending = if (o.has("ending")) o.getString("ending") else null,
            choices = choices
        )
    }

    private fun parseReq(o: JSONObject) = QuestRequirement(
        knowledge = if (o.has("knowledge")) o.getInt("knowledge") else null,
        petStamina = if (o.has("petStamina")) o.getInt("petStamina") else null,
        flags = o.optJSONArray("flags")?.let(::strList) ?: emptyList(),
        flagsAny = o.optJSONArray("flagsAny")?.let(::strList) ?: emptyList(),
        viewedSlide = if (o.has("viewedSlide")) o.getString("viewedSlide") else null,
        viewedSection = if (o.has("viewedSection")) o.getString("viewedSection") else null
    )

    private fun parseEffect(o: JSONObject) = QuestEffect(
        science = o.optInt("science", 0), shadow = o.optInt("shadow", 0),
        heart = o.optInt("heart", 0), alchemy = o.optInt("alchemy", 0),
        knowledge = o.optInt("knowledge", 0), time = o.optInt("time", 0),
        petStamina = o.optInt("petStamina", 0), petBond = o.optInt("petBond", 0),
        friendshipLena = o.optInt("friendshipLena", 0), friendshipVlasov = o.optInt("friendshipVlasov", 0),
        trustStepanych = o.optInt("trustStepanych", 0), integrity = o.optInt("integrity", 0),
        risk = o.optInt("risk", 0),
        elements = o.optJSONArray("elements")?.let(::strList) ?: emptyList(),
        flags = o.optJSONArray("flags")?.let(::strList) ?: emptyList(),
        petExp = o.optInt("petExp", 0), petFood = o.optInt("petFood", 0),
        petEnergy = o.optInt("petEnergy", 0),
        unlockComponents = o.optJSONArray("unlockComponents")?.let(::strList) ?: emptyList()
    )

    private fun strList(a: JSONArray): List<String> = (0 until a.length()).map { a.getString(it) }
}
