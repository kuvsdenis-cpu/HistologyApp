package com.vet.histology.ui.screens.atlas

import com.vet.histology.data.model.Slide

data class SearchResult(
    val slide: Slide,
    val sectionTitle: String,
    val subsectionTitle: String,
    val matchType: String = "",
    val isNoteMatch: Boolean = false
)