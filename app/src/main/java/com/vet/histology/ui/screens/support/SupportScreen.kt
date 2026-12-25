package com.vet.histology.ui.screens.support

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SupportScreen(navController: NavController) {
    var isLoading by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Поддержать проект", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                }
                            }

                            val htmlContent = """
                                <!DOCTYPE html>
                                <html>
                                <head>
                                    <meta charset="UTF-8">
                                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                    <style>
                                        body {
                                            margin: 0;
                                            padding: 20px;
                                            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                                            min-height: 100vh;
                                            display: flex;
                                            flex-direction: column;
                                            align-items: center;
                                            justify-content: center;
                                            color: white;
                                        }
                                        .container {
                                            background: white;
                                            padding: 40px 30px;
                                            border-radius: 20px;
                                            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                                            text-align: center;
                                            max-width: 400px;
                                            width: 100%;
                                        }
                                        .heart {
                                            font-size: 64px;
                                            margin-bottom: 16px;
                                        }
                                        h1 {
                                            color: #333;
                                            margin-bottom: 12px;
                                            font-size: 28px;
                                            font-weight: 700;
                                        }
                                        p {
                                            color: #666;
                                            margin-bottom: 24px;
                                            line-height: 1.6;
                                            font-size: 16px;
                                        }
                                        .widget {
                                            margin: 24px 0;
                                            min-height: 60px;
                                            display: flex;
                                            align-items: center;
                                            justify-content: center;
                                        }
                                        .footer {
                                            margin-top: 24px;
                                            font-size: 14px;
                                            color: #888;
                                        }
                                    </style>
                                </head>
                                <body>
                                    <div class="container">
                                        <div class="heart">💜</div>
                                        <h1>Поддержать проект</h1>
                                        <p>
                                            Гистология в кармане — бесплатное образовательное приложение для студентов-ветеринаров.
                                            Ваша поддержка помогает развивать проект!
                                        </p>
                                        <div class="widget">
                                            <iframe src="https://yoomoney.ru/quickpay/fundraise/button?billNumber=1MACPA651PD.261221&"
                                                    width="100%"
                                                    height="60"
                                                    frameborder="0"
                                                    allowtransparency="true"
                                                    scrolling="no">
                                            </iframe>
                                        </div>
                                        <div class="footer">
                                            Спасибо за вашу поддержку!
                                        </div>
                                    </div>
                                </body>
                                </html>
                            """.trimIndent()

                            loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                        }
                    }
                )
            }
        }
    }
}
