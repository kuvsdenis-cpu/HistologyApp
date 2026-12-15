package com.vet.histology.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.ui.navigation.Screen
import com.vet.histology.ui.viewmodel.CertificateViewModel
import com.vet.histology.utils.PdfCertificateGenerator
import com.vet.histology.utils.clickWithFeedback
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateScreen(
    navController: NavController,
    sectionName: String,
    score: Int,
    total: Int
) {
    val context = LocalContext.current
    val prefs = VetApplication.prefs
    val savedName by prefs.user.getUserNameFlow().collectAsState(initial = "")

    val viewModel: CertificateViewModel = viewModel(
        factory = CertificateViewModel.Factory(
            prefs = prefs,
            pdfGenerator = PdfCertificateGenerator(context),
            sectionName = sectionName,
            score = score,
            total = total,
            initialUserName = savedName
        )
    )

    LaunchedEffect(savedName) {
        if (savedName.isNotBlank()) {
            viewModel.updateUserName(savedName)
        }
    }

    val userName by viewModel.userName.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val generatedFile by viewModel.generatedFile.collectAsState()
    val error by viewModel.error.collectAsState()

    val openPdfLabel = stringResource(R.string.certificate_open_pdf)
    val shareTitle = stringResource(R.string.certificate_share_title)
    val savedInfoText = stringResource(R.string.certificate_saved_info)

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // Функция открытия PDF
    fun openPdf(file: File, openLabel: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, openLabel))
        } catch (e: Exception) {
            Toast.makeText(context, "Не удалось открыть PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Функция "Поделиться"
    fun shareCertificate(file: File, shareTitle: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, shareTitle))
        } catch (e: Exception) {
            Toast.makeText(context, "Не удалось поделиться: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.certificate_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.Quiz.route) {
                                popUpTo(Screen.Quiz.route) { inclusive = true }
                            }
                        },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.certificate_creating_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.certificate_section, sectionName),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.certificate_score, score, total),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = {},
                label = { Text(stringResource(R.string.certificate_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.generateCertificate() },
                modifier = Modifier.fillMaxWidth().height(56.dp).clickWithFeedback { },
                enabled = !isGenerating && userName.isNotBlank()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.certificate_generating))
                } else {
                    Text(stringResource(R.string.certificate_generate))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (generatedFile != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { openPdf(generatedFile!!, openPdfLabel) },
                        modifier = Modifier.weight(1f).clickWithFeedback { }
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(openPdfLabel)
                    }
                    Button(
                        onClick = { shareCertificate(generatedFile!!, shareTitle) },
                        modifier = Modifier.weight(1f).clickWithFeedback { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.certificate_share))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = savedInfoText.format(generatedFile?.absolutePath ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(R.string.certificate_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}