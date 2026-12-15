package com.vet.histology.data.model

data class TestQuestion(
    val id: String,
    val sectionId: String = "",
    val question: String,
    val options: List<String>,
    val correctIndex: Int = -1,              // для single choice
    val correctIndices: List<Int> = emptyList(), // для multi и order
    val difficulty: String = "medium",
    val slideId: String? = null,
    val imageUrl: String? = null,
    val type: String = "identification",      // "identification", "single", "multi", "order"
    val subsectionId: String? = null          // НОВОЕ ПОЛЕ – для привязки к подразделу private_histology
)