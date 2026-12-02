package com.example.ecorecicla.mobile.ui.screens

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

// ======================================================
// ECORECICLA MOBILE
// LABORATORIO: INTEGRACIÓN WEB MÓVIL
// ARCHIVO: PortalWebScreen.kt
// ======================================================

// Etiqueta solicitada por el profesor para Logcat.

private const val TAG_WEB = "LAB_WEBVIEW"

// Recurso HTML almacenado dentro de la aplicación.

private const val URL_LOCAL =
    "file:///android_asset/portal_movil.html"

// Dirección HTTPS relacionada con nuestro proyecto.

private const val URL_EXTERNA =
    "https://github.com/Pancarto/EcoReciclaMobile"

// Identidad visual de EcoRecicla.

private val WebVerde = Color(0xFF166534)
private val WebVerdeOscuro = Color(0xFF103D29)
private val WebVerdeClaro = Color(0xFFE4F2E8)
private val WebFondo = Color(0xFFF4F7F5)
private val WebTexto = Color(0xFF172B21)
private val WebGris = Color(0xFF718078)
private val WebRojo = Color(0xFFB91C1C)

// ======================================================
// APERTURA DEL NAVEGADOR EXTERNO
// INTENT.ACTION_VIEW
// ======================================================

fun abrirNavegadorEcoRecicla(context: Context) {

    try {

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(URL_EXTERNA)
        )

        intent.addCategory(
            Intent.CATEGORY_BROWSABLE
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
        )

        context.startActivity(intent)

        Log.i(
            TAG_WEB,
            "INTENT EXTERNO: $URL_EXTERNA"
        )

    } catch (e: ActivityNotFoundException) {

        Log.e(
            TAG_WEB,
            "No existe un navegador disponible",
            e
        )

        Toast.makeText(
            context,
            "No encontramos un navegador disponible.",
            Toast.LENGTH_LONG
        ).show()
    }
}

// ======================================================
// PANTALLA PRINCIPAL DEL PORTAL
// ======================================================

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalWebScreen(

    onBackClick: () -> Unit = {}

) {

    val context = LocalContext.current

    // Estados observables de Jetpack Compose.

    var cargando by remember {
        mutableStateOf(true)
    }

    var direccionActual by remember {
        mutableStateOf(URL_LOCAL)
    }

    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    var inicioCarga by remember {
        mutableLongStateOf(0L)
    }

    // ==================================================
    // CREACIÓN Y CONFIGURACIÓN DEL WEBVIEW
    // ==================================================

    val webView = remember(context) {

        WebView(context).apply {

            setBackgroundColor(
                android.graphics.Color.WHITE
            )

            // Configuración del motor web.

            settings.apply {

                // Permite ejecutar el JavaScript del HTML.

                javaScriptEnabled = true

                // Permite almacenamiento DOM.

                domStorageEnabled = true

                // Adaptación a pantallas móviles.

                useWideViewPort = true

                loadWithOverviewMode = true

                textZoom = 100

                // Permitir zoom manual sin botones flotantes.

                setSupportZoom(true)

                builtInZoomControls = true

                displayZoomControls = false

                // Evitar utilizar contenido almacenado
                // durante las pruebas de desconexión.

                cacheMode = WebSettings.LOAD_NO_CACHE

                // Configuraciones de seguridad.

                allowFileAccess = false

                allowContentAccess = false

                mixedContentMode =
                    WebSettings.MIXED_CONTENT_NEVER_ALLOW

                javaScriptCanOpenWindowsAutomatically =
                    false

                setSupportMultipleWindows(false)
            }

            // Identificación del motor web.

            Log.i(
                TAG_WEB,
                "USER-AGENT: ${settings.userAgentString}"
            )

            // ==========================================
            // CLIENTE PERSONALIZADO DE NAVEGACIÓN
            // ==========================================

            webViewClient = object : WebViewClient() {

                // Mantener las páginas HTTPS dentro
                // del WebView y bloquear otros esquemas.

                override fun shouldOverrideUrlLoading(

                    view: WebView?,

                    request: WebResourceRequest?

                ): Boolean {

                    val uri = request?.url
                        ?: return true

                    val permitido =
                        uri.scheme == "https" ||
                                uri.toString() == URL_LOCAL

                    Log.i(
                        TAG_WEB,
                        "NAVEGACION: $uri | Permitida: $permitido"
                    )

                    return !permitido
                }

                // ======================================
                // INICIO DE CARGA
                // ======================================

                override fun onPageStarted(

                    view: WebView?,

                    url: String?,

                    favicon: Bitmap?

                ) {

                    super.onPageStarted(
                        view,
                        url,
                        favicon
                    )

                    inicioCarga =
                        SystemClock.elapsedRealtime()

                    cargando = true

                    mensajeError = null

                    direccionActual =
                        url ?: URL_LOCAL

                    Log.i(
                        TAG_WEB,
                        "INICIO DE CARGA: $url"
                    )
                }

                // ======================================
                // FINALIZACIÓN DE CARGA
                // ======================================

                override fun onPageFinished(

                    view: WebView?,

                    url: String?

                ) {

                    super.onPageFinished(view, url)

                    cargando = false

                    val duracion =
                        SystemClock.elapsedRealtime() -
                                inicioCarga

                    val estado =
                        if (mensajeError == null)
                            "FINALIZADA"
                        else
                            "FINALIZADA CON ERROR"

                    Log.i(
                        TAG_WEB,
                        "FIN DE CARGA: $url | " +
                                "Estado: $estado | " +
                                "Tiempo: $duracion ms"
                    )
                }

                // ======================================
                // ERRORES DE CONEXIÓN
                // ======================================

                override fun onReceivedError(

                    view: WebView?,

                    request: WebResourceRequest?,

                    error: WebResourceError?

                ) {

                    super.onReceivedError(
                        view,
                        request,
                        error
                    )

                    val codigo =
                        error?.errorCode ?: -1

                    val descripcion =
                        error?.description?.toString()
                            ?: "Error desconocido"

                    Log.e(
                        TAG_WEB,
                        "ERROR DE CARGA | " +
                                "URL: ${request?.url} | " +
                                "Codigo: $codigo | " +
                                "Descripcion: $descripcion | " +
                                "Pagina principal: " +
                                "${request?.isForMainFrame}"
                    )

                    // Mostrar el error solamente cuando
                    // afecta la página principal.

                    if (request?.isForMainFrame == true) {

                        cargando = false

                        mensajeError =
                            "No fue posible cargar la página.\n" +
                                    "Código: $codigo\n" +
                                    descripcion
                    }
                }

                // ======================================
                // ERRORES HTTP
                // ======================================

                override fun onReceivedHttpError(

                    view: WebView?,

                    request: WebResourceRequest?,

                    errorResponse: WebResourceResponse?

                ) {

                    super.onReceivedHttpError(
                        view,
                        request,
                        errorResponse
                    )

                    val codigo =
                        errorResponse?.statusCode

                    Log.e(
                        TAG_WEB,
                        "ERROR HTTP | " +
                                "URL: ${request?.url} | " +
                                "Estado: $codigo"
                    )

                    if (request?.isForMainFrame == true) {

                        cargando = false

                        mensajeError =
                            "El servidor respondió " +
                                    "con el código HTTP $codigo."
                    }
                }
            }

            // ==========================================
            // CAPTURA DE MENSAJES JAVASCRIPT
            // ==========================================

            webChromeClient = object : WebChromeClient() {

                override fun onConsoleMessage(

                    consoleMessage: ConsoleMessage?

                ): Boolean {

                    Log.d(
                        TAG_WEB,
                        "JAVASCRIPT: " +
                                "${consoleMessage?.message()} | " +
                                "Linea: " +
                                "${consoleMessage?.lineNumber()}"
                    )

                    return true
                }
            }

            // Cargar inicialmente el portal local.

            loadUrl(URL_LOCAL)
        }
    }

    // ==================================================
    // LIBERACIÓN DE RECURSOS
    // ==================================================

    DisposableEffect(webView) {

        Log.d(
            TAG_WEB,
            "WebView creado"
        )

        onDispose {

            webView.stopLoading()

            webView.webChromeClient = null

            webView.webViewClient = WebViewClient()

            webView.destroy()

            Log.d(
                TAG_WEB,
                "WebView destruido"
            )
        }
    }

    // ==================================================
    // CONTROL DEL BOTÓN ATRÁS
    // ==================================================

    val regresar: () -> Unit = {

        if (webView.canGoBack()) {

            Log.i(
                TAG_WEB,
                "ATRAS: Retrocediendo en historial web"
            )

            webView.goBack()

        } else {

            Log.i(
                TAG_WEB,
                "ATRAS: Regresando a pantalla nativa"
            )

            onBackClick()
        }
    }

    BackHandler {

        regresar()
    }

    // ==================================================
    // INTERFAZ NATIVA EN JETPACK COMPOSE
    // ==================================================

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(WebFondo)

    ) {

        // ==============================================
        // ENCABEZADO
        // ==============================================

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = WebVerdeOscuro

        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                TextButton(

                    onClick = regresar

                ) {

                    Text(

                        text = "‹ Atrás",

                        color = Color.White,

                        fontWeight = FontWeight.Bold
                    )
                }

                Column(

                    modifier = Modifier.weight(1f)

                ) {

                    Text(

                        text = "Portal Integrado",

                        color = Color.White,

                        fontSize = 21.sp,

                        fontWeight = FontWeight.Bold
                    )

                    Text(

                        text = "Centro de ayuda EcoRecicla",

                        color = Color.White.copy(
                            alpha = 0.75f
                        ),

                        fontSize = 11.sp
                    )
                }

                Text(

                    text = "♻",

                    fontSize = 28.sp,

                    color = Color.White
                )
            }
        }

        // ==============================================
        // SELECTOR DE CONTENIDO WEB
        // ==============================================

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Button(

                    onClick = {

                        mensajeError = null

                        webView.loadUrl(URL_LOCAL)
                    },

                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor =
                            if (
                                direccionActual
                                    .startsWith("file:")
                            )
                                WebVerde
                            else
                                WebVerdeClaro,

                        contentColor =
                            if (
                                direccionActual
                                    .startsWith("file:")
                            )
                                Color.White
                            else
                                WebVerde
                    )

                ) {

                    Text(

                        text = "Portal local",

                        fontSize = 12.sp
                    )
                }

                Button(

                    onClick = {

                        mensajeError = null

                        webView.loadUrl(URL_EXTERNA)
                    },

                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor =
                            if (
                                direccionActual
                                    .startsWith("https:")
                            )
                                WebVerde
                            else
                                WebVerdeClaro,

                        contentColor =
                            if (
                                direccionActual
                                    .startsWith("https:")
                            )
                                Color.White
                            else
                                WebVerde
                    )

                ) {

                    Text(

                        text = "Portal en Internet",

                        fontSize = 12.sp
                    )
                }
            }

            // ==========================================
            // BOTÓN NATIVO PARA NAVEGADOR EXTERNO
            // ==========================================

            OutlinedButton(

                onClick = {

                    abrirNavegadorEcoRecicla(context)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.outlinedButtonColors(

                    contentColor = WebVerde
                )

            ) {

                Text(

                    text = "Abrir en navegador externo",

                    fontSize = 13.sp,

                    fontWeight = FontWeight.Bold
                )
            }

            // Información de la página actual.

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = WebVerdeClaro,

                shape = RoundedCornerShape(10.dp)

            ) {

                Column(

                    modifier = Modifier.padding(10.dp)

                ) {

                    Text(

                        text =
                            if (
                                direccionActual
                                    .startsWith("file:")
                            )
                                "RECURSO LOCAL"
                            else
                                "RECURSO HTTPS",

                        fontSize = 10.sp,

                        fontWeight = FontWeight.Bold,

                        color = WebVerde
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = direccionActual,

                        fontSize = 10.sp,

                        color = WebTexto
                    )
                }
            }
        }

        // ==============================================
        // INDICADOR DE CARGA
        // ==============================================

        if (cargando) {

            LinearProgressIndicator(

                modifier = Modifier.fillMaxWidth(),

                color = WebVerde,

                trackColor = WebVerdeClaro
            )
        }

        // ==============================================
        // MENSAJE DE ERROR DE CONEXIÓN
        // ==============================================

        mensajeError?.let { error ->

            Surface(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 5.dp
                    ),

                shape = RoundedCornerShape(14.dp),

                color = Color(0xFFFDECEC)

            ) {

                Column(

                    modifier = Modifier.padding(14.dp)

                ) {

                    Text(

                        text = "Error de conexión",

                        fontSize = 16.sp,

                        fontWeight = FontWeight.Bold,

                        color = WebRojo
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(

                        text = error,

                        fontSize = 12.sp,

                        color = WebRojo
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Button(

                            onClick = {

                                mensajeError = null

                                webView.loadUrl(
                                    direccionActual
                                )
                            },

                            modifier = Modifier.weight(1f),

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor = WebVerde
                                )

                        ) {

                            Text("Reintentar")
                        }

                        OutlinedButton(

                            onClick = {

                                mensajeError = null

                                webView.loadUrl(URL_LOCAL)
                            },

                            modifier = Modifier.weight(1f)

                        ) {

                            Text("Portal local")
                        }
                    }
                }
            }
        }

        // ==============================================
        // ANDROIDVIEW
        // PUENTE ENTRE COMPOSE Y WEBVIEW
        // ==============================================

        Box(

            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()

        ) {

            AndroidView(

                factory = {

                    webView
                },

                modifier = Modifier.fillMaxSize()
            )
        }

        // ==============================================
        // PIE DE PÁGINA NATIVO
        // ==============================================

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = Color.White

        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),

                horizontalArrangement =
                    Arrangement.Center,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = "EcoRecicla · WebView · Laboratorio 1",

                    fontSize = 10.sp,

                    color = WebGris
                )
            }
        }
    }
}

// ======================================================
// FIN DEL ARCHIVO
// ECORECICLA MOBILE
// ======================================================