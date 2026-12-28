package com.vet.histology.ui.screens.lectures

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vet.histology.VetApplication
import com.vet.histology.data.repository.CloudContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class LectureSummary(
    val id: String,
    val number: Int,
    val title: String,
    val duration: Int
)

data class LectureSection(
    val id: String,
    val title: String,
    val lectures: List<LectureSummary>
)

data class LectureQuestion(val num: String, val text: String)

data class ContentBlock(val type: String, val text: String, val items: List<String> = emptyList())

data class LectureDetail(
    val id: String,
    val number: Int,
    val title: String,
    val goal: String,
    val questions: List<LectureQuestion>,
    val content: List<ContentBlock>,
    val selfcontrol: List<String>,
    val literature: List<String>
)

class LecturesViewModel(app: Application) : AndroidViewModel(app) {
    
    private val _sections = MutableStateFlow<List<LectureSection>>(emptyList())
    val sections: StateFlow<List<LectureSection>> = _sections.asStateFlow()
    
    private val _currentLecture = MutableStateFlow<LectureDetail?>(null)
    val currentLecture: StateFlow<LectureDetail?> = _currentLecture.asStateFlow()
    
    init {
        loadMeta()
    }
    
    private fun loadMeta() {
        viewModelScope.launch {
            try {
                // ИСПРАВЛЕНО: сначала проверяем локальную папку files/content/
                val metaFile = CloudContentRepository.localFile(getApplication(), "content/lectures/lectures_meta.json")
                
                val jsonText = if (metaFile != null) {
                    metaFile.readText()
                } else {
                    // Fallback на assets, если файл еще не скачан
                    com.vet.histology.data.repository.CloudContentRepository.localFile(getApplication(), "content/lectures/lectures_meta.json")?.readText() ?: getApplication<Application>().assets.open("content/lectures/lectures_meta.json").bufferedReader().readText()
                }
                
                val obj = JSONObject(jsonText)
                val sectionsArr = obj.getJSONArray("sections")
                val result = mutableListOf<LectureSection>()
                
                for (i in 0 until sectionsArr.length()) {
                    val sec = sectionsArr.getJSONObject(i)
                    val sectionId = sec.getString("id")
                    val sectionTitle = sec.getString("title")
                    val lecturesArr = sec.getJSONArray("lectures")
                    
                    val lectures = mutableListOf<LectureSummary>()
                    for (j in 0 until lecturesArr.length()) {
                        val lecId = lecturesArr.getString(j)
                        val lecJson = loadLectureJson(lecId)
                        if (lecJson != null) {
                            lectures.add(
                                LectureSummary(
                                    id = lecId,
                                    number = lecJson.optInt("number", j + 1),
                                    title = lecJson.optString("title", "Лекция"),
                                    duration = lecJson.optInt("duration", 120)
                                )
                            )
                        }
                    }
                    result.add(LectureSection(sectionId, sectionTitle, lectures))
                }
                _sections.value = result
            } catch (e: Exception) {
                android.util.Log.e("LecturesVM", "Ошибка загрузки meta", e)
            }
        }
    }
    
    private suspend fun loadLectureJson(id: String): JSONObject? {
        return try {
            // ИСПРАВЛЕНО: сначала проверяем локальную папку files/content/
            val lectureFile = CloudContentRepository.localFile(getApplication(), "content/lectures/$id.json")
            
            val jsonText = if (lectureFile != null) {
                lectureFile.readText()
            } else {
                // Fallback на assets
                com.vet.histology.data.repository.CloudContentRepository.localFile(getApplication(), "content/lectures/$id.json")?.readText() ?: getApplication<Application>().assets.open("content/lectures/$id.json").bufferedReader().readText()
            }
            JSONObject(jsonText)
        } catch (e: Exception) {
            android.util.Log.e("LecturesVM", "Ошибка загрузки лекции $id", e)
            null
        }
    }
    
    fun loadLecture(id: String) {
        viewModelScope.launch {
            val json = loadLectureJson(id) ?: return@launch
            val questions = mutableListOf<LectureQuestion>()
            json.optJSONArray("questions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val q = arr.getJSONObject(i)
                    questions.add(LectureQuestion(q.getString("num"), q.getString("text")))
                }
            }
            
            val content = mutableListOf<ContentBlock>()
            json.optJSONArray("content")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val block = arr.getJSONObject(i)
                    val items = mutableListOf<String>()
                    block.optJSONArray("items")?.let { itemArr ->
                        for (j in 0 until itemArr.length()) {
                            items.add(itemArr.getString(j))
                        }
                    }
                    content.add(
                        ContentBlock(
                            type = block.optString("type", "text"),
                            text = block.optString("text", ""),
                            items = items
                        )
                    )
                }
            }
            
            val selfcontrol = mutableListOf<String>()
            json.optJSONArray("selfcontrol")?.let { arr ->
                for (i in 0 until arr.length()) {
                    selfcontrol.add(arr.getString(i))
                }
            }
            
            val literature = mutableListOf<String>()
            json.optJSONArray("literature")?.let { arr ->
                for (i in 0 until arr.length()) {
                    literature.add(arr.getString(i))
                }
            }
            
            _currentLecture.value = LectureDetail(
                id = json.getString("id"),
                number = json.optInt("number", 1),
                title = json.optString("title", ""),
                goal = json.optString("goal", ""),
                questions = questions,
                content = content,
                selfcontrol = selfcontrol,
                literature = literature
            )
            
            // Награда питомцу за прочтение лекции
            VetApplication.petManager.addPetExp(15)
            VetApplication.petManager.addPetFood(2)
            VetApplication.petManager.addPetEnergy(10)
        }
    }
}