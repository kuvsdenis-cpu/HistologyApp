package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.CertificateRecord
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.utils.AchievementManager
import com.vet.histology.utils.DateUtils
import com.vet.histology.utils.PdfCertificateGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date

class CertificateViewModel(
    private val prefs: PreferencesManager,
    private val pdfGenerator: PdfCertificateGenerator,
    private val sectionName: String,
    private val score: Int,
    private val total: Int,
    initialUserName: String
) : ViewModel() {

    private val achievementManager = AchievementManager(prefs)

    private val _userName = MutableStateFlow(initialUserName)
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generatedFile = MutableStateFlow<File?>(null)
    val generatedFile: StateFlow<File?> = _generatedFile.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun updateUserName(name: String) {
        if (name.isNotBlank()) {
            _userName.value = name
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun generateCertificate() {
        viewModelScope.launch {
            _isGenerating.value = true
            _error.value = null
            try {
                val file = pdfGenerator.generateCertificate(
                    userName = _userName.value,
                    sectionName = sectionName,
                    score = score,
                    total = total
                )
                _generatedFile.value = file

                val record = CertificateRecord(
                    date = DateUtils.formatDate(Date()),
                    sectionName = sectionName,
                    score = score,
                    total = total,
                    fileName = file.name
                )
                prefs.certificates.saveCertificateRecord(record)

                val certificates = prefs.certificates.getCertificatesFlow().first()
                achievementManager.checkCertificates(certificates)

            } catch (e: Exception) {
                _error.value = "Ошибка при создании PDF: ${e.message}"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun clearGeneratedFile() {
        _generatedFile.value = null
    }

    class Factory(
        private val prefs: PreferencesManager,
        private val pdfGenerator: PdfCertificateGenerator,
        private val sectionName: String,
        private val score: Int,
        private val total: Int,
        private val initialUserName: String
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CertificateViewModel(
                prefs,
                pdfGenerator,
                sectionName,
                score,
                total,
                initialUserName
            ) as T
        }
    }
}