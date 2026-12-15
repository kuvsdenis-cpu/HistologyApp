package com.vet.histology.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vet.histology.R
import com.vet.histology.VetApplication
import com.vet.histology.auth.AuthManager
import com.vet.histology.utils.clickWithFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    val isLoggedIn = authManager.isLoggedIn()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Outlined.Person, contentDescription = "Аватар", modifier = Modifier.size(80.dp))

            if (!isLoggedIn) {
                Text("Вы не авторизованы", style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = {
                        authManager.startAuthorization()
                    },
                    modifier = Modifier.fillMaxWidth().clickWithFeedback { }
                ) {
                    Text("Войти через Яндекс")
                }
            } else {
                Text("Вы вошли", style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = {
                        authManager.logout()
                        Toast.makeText(context, "Выход выполнен", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth().clickWithFeedback { },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Выйти")
                }
            }
        }
    }
}