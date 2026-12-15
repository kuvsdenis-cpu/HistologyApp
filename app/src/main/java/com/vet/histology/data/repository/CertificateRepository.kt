package com.vet.histology.data.repository

import android.content.Context
import com.vet.histology.data.datastore.CertificateRecord
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.utils.DateUtils
import com.vet.histology.utils.PdfCertificateGenerator
import kotlinx.coroutines.flow.first
import java.io.File
import java.util.Date

class CertificateRepository(
    private val context: Context,
    private val prefs: PreferencesManager
) {

    private val pdfGenerator = PdfCertificateGenerator(context)

    suspend fun generateCertificate(
        userName: String,
        sectionName: String,
        score: Int,
        total: Int,
        fileName: String = "Certificate_${userName.replace(" ", "_")}.pdf"
    ): File {
        return pdfGenerator.generateCertificate(userName, sectionName, score, total, fileName)
    }

    suspend fun saveCertificateRecord(
        sectionName: String,
        score: Int,
        total: Int,
        fileName: String
    ) {
        val record = CertificateRecord(
            date = DateUtils.formatDate(Date()),
            sectionName = sectionName,
            score = score,
            total = total,
            fileName = fileName
        )
        prefs.certificates.saveCertificateRecord(record)
    }

    suspend fun getCertificates(): List<CertificateRecord> {
        return prefs.certificates.getCertificatesFlow().first()
    }
}