package com.example.ecorecicla.mobile.ui.screens

import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

// ======================================================
// ECORECICLA MOBILE
// Laboratorio XHTML-MP
// Visualizacion local mediante WebView.
// ======================================================

@Composable
fun XhtmlPreview() {

    var cargado by remember {
        mutableStateOf(false)
    }

    val verde = Color(0xFF166534)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Visualizador XHTML-MP",
                color = verde,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Representacion web del flujo de reciclaje.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(12.dp))

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),

                factory = { context ->

                    WebView(context).apply {

                        // Seguridad: sin JavaScript ni acceso
                        // a archivos externos o servicios de red.
                        settings.javaScriptEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.blockNetworkLoads = true
                        settings.domStorageEnabled = false

                        webViewClient = object : WebViewClient() {

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {

                                val url = request?.url
                                    ?.toString().orEmpty()

                                // Permitir solamente el documento
                                // local y sus enlaces internos.
                                return url.substringBefore("#") !=
                                    "file:///android_asset/flujo_xhtml.xhtml"
                            }

                            override fun onPageFinished(
                                view: WebView?,
                                url: String?
                            ) {

                                cargado = true

                                Log.i(
                                    "TALLER_WAP",
                                    "XHTML-MP: carga finalizada: $url"
                                )
                            }
                        }

                        val bytes = context.assets
                            .open("flujo_xhtml.xhtml")
                            .use { it.readBytes() }

                        Log.i(
                            "TALLER_WAP",
                            "Payload XHTML-MP: ${bytes.size} bytes"
                        )

                        loadUrl(
                            "file:///android_asset/flujo_xhtml.xhtml"
                        )
                    }
                },

                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                }
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (cargado) {
                    "Carga finalizada. Verificar contenido visual."
                } else {
                    "Cargando documento XHTML-MP..."
                },
                color = verde
            )

            Text(
                text = "Origen local | JavaScript desactivado | Sin red",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}