package com.vet.histology.data.model

data class Section(
    val id: String,
    val title: String,
    val subsections: List<Subsection>
)

data class Subsection(
    val id: String,
    val title: String,
    val slides: List<Slide>
)