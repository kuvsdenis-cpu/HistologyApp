package com.vet.histology.data.datastore

data class CertificateRecord(
    val date: String,
    val sectionName: String,
    val score: Int,
    val total: Int,
    val fileName: String
)

data class ColloquiumResult(
    val date: String,
    val score: Int,
    val total: Int
) {
    fun getPercent(): Int = if (total > 0) (score * 100 / total) else 0
}

data class TestResult(
    val date: String,
    val score: Int,
    val total: Int
) {
    fun getPercent(): Int = if (total > 0) (score * 100 / total) else 0
}