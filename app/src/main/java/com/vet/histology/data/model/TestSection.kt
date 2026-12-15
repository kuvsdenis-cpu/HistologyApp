package com.vet.histology.data.model

data class TestSection(
    val id: String,
    val title: String,
    val questions: List<TestQuestion>
)
