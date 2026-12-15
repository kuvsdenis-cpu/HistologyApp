package com.vet.histology.data.model

data class Slide(
    val id: String,
    val title: String,
    val images: List<ImageData> = emptyList(),
    val videoUrl: String? = null
)

data class ImageData(
    val url: String,
    val annotations: List<Annotation> = emptyList()
)

data class Annotation(
    val id: String,
    val label: String,
    val xPercent: Float,
    val yPercent: Float
)