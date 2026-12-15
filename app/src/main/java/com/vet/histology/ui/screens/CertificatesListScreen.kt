package com.vet.histology.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.utils.clickWithFeedback
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificatesListScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = VetApplication.prefs
    val certificates by prefs.certificates.getCertificatesFlow().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var certificateToDelete by remember { mutableStateOf<com.vet.histology.data.datastore.CertificateRecord?>(null) }

    val openPdfLabel = stringResource(R.string.certificate_open_pdf)
    val fileNotFoundMsg = stringResource(R.string.certificate_file_not_found)

    fun deleteCertificate(record: com.vet.histology.data.datastore.CertificateRecord) {
        coroutineScope.launch {
            prefs.certificates.deleteCertificateRecord(record.fileName)
            val file = File(context.getExternalFilesDir(null), record.fileName)
            if (file.exists()) {
                file.delete()
            }
        }
        certificateToDelete = null
        showDeleteDialog = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.certificates_list_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.clickWithFeedback { }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        if (certificates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.certificates_empty),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.certificates_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(certificates.reversed()) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickWithFeedback {
                                val file = File(context.getExternalFilesDir(null), record.fileName)
                                if (file.exists()) {
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file
                                    )
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, openPdfLabel))
                                } else {
                                    android.widget.Toast.makeText(context, fileNotFoundMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "📅 ${record.date}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${record.score} / ${record.total}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.certificate_section, record.sectionName),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                val percent = if (record.total > 0) (record.score * 100 / record.total) else 0
                                LinearProgressIndicator(
                                    progress = { percent / 100f },
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    color = when (percent) {
                                        in 90..100 -> MaterialTheme.colorScheme.primary
                                        in 75..89 -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.tertiary
                                    }
                                )
                                Text(
                                    text = "${percent}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    certificateToDelete = record
                                    showDeleteDialog = true
                                },
                                modifier = Modifier.clickWithFeedback { }
                            ) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "Удалить сертификат",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && certificateToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                certificateToDelete = null
            },
            title = { Text("Удалить сертификат?") },
            text = { Text("Вы уверены, что хотите удалить сертификат от ${certificateToDelete?.date}?") },
            confirmButton = {
                Button(
                    onClick = {
                        certificateToDelete?.let { deleteCertificate(it) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    certificateToDelete = null
                }) {
                    Text("Отмена")
                }
            }
        )
    }
}