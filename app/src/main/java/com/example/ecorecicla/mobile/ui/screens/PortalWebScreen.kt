
package com.example.ecorecicla.mobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ecorecicla.mobile.R
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject

// ======================================================
// ECORECICLA MOBILE
// TALLER WEB 2.0
// INTEGRACIÓN JAVASCRIPT + KOTLIN + WEBVIEW
// ======================================================

private const val TAG_WEB = "TALLER_WEB2"
private const val TAG_LABORATORIO = "LAB_WEBVIEW"

private const val URL_LOCAL =
    "file:///android_asset/portal_movil.html"

private const val URL_EXTERNA =
    "https://github.com/Pancarto/EcoReciclaMobile"

private const val NOMBRE_BRIDGE = "AndroidBridge"

// ======================================================
// REGISTRO DE EVENTOS
// Conservamos la etiqueta del laboratorio anterior.
// ======================================================

private fun registrarWeb(mensaje: String) {

    Log.i(TAG_WEB, mensaje)
    Log.i(TAG_LABORATORIO, mensaje)

}

private fun registrarErrorWeb(mensaje: String) {

    Log.e(TAG_WEB, mensaje)
    Log.e(TAG_LABORATORIO, mensaje)

}

// ======================================================
// NAVEGADOR EXTERNO
// ======================================================

fun abrirNavegadorEcoRecicla(context: Context) {

    try {

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(URL_EXTERNA)
        ).apply {

            addCategory(Intent.CATEGORY_BROWSABLE)

            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        }

        context.startActivity(intent)

        registrarWeb(
            "INTENT EXTERNO: $URL_EXTERNA"
        )

    } catch (e: ActivityNotFoundException) {

        registrarErrorWeb(
            "Navegador externo no disponible"
        )

        Toast.makeText(
            context,
            "No encontramos un navegador disponible.",
            Toast.LENGTH_LONG
        ).show()

    }

}

// ======================================================
// PUENTE JAVASCRIPT → KOTLIN
// ======================================================

private class EcoAndroidBridge(

    private val webView: WebView,

    private val onSeleccion: (String) -> Unit

) {

    // Únicamente se aceptan temas conocidos del portal.

    private val temasPermitidos = setOf(

        "Registrar reciclaje",
        "Mis EcoPuntos",
        "Catálogo de premios",
        "Reclamar un premio",
        "Historial de movimientos",
        "Mi cuenta y perfil"

    )

    @JavascriptInterface
    fun notificarSeleccion(tema: String) {

        // JavascriptInterface puede ejecutarse
        // fuera del hilo principal de Android.

        webView.post {

            // Verificación adicional del origen.

            if (webView.url != URL_LOCAL) {

                registrarErrorWeb(
                    "BRIDGE: origen no autorizado"
                )

                return@post

            }

            val seleccion = tema.trim()

            if (seleccion !in temasPermitidos) {

                registrarErrorWeb(
                    "BRIDGE: selección no permitida"
                )

                return@post

            }

            registrarWeb(
                "BRIDGE_JS_KOTLIN: $seleccion"
            )

            // Notificación nativa de Android.

            Toast.makeText(

                webView.context,

                "EcoRecicla: $seleccion",

                Toast.LENGTH_SHORT

            ).show()

            // Actualización de la interfaz Compose.

            onSeleccion(seleccion)

            // Respuesta desde Kotlin hacia JavaScript.
            // JSONObject.quote protege el contenido
            // antes de incorporarlo al código JS.

            val mensaje = JSONObject.quote(

                "Android recibió correctamente: $seleccion"

            )

            webView.evaluateJavascript(

                """
                if (
                    typeof window.confirmarDesdeAndroid
                    === 'function'
                ) {
                    window.confirmarDesdeAndroid($mensaje);
                }
                """.trimIndent(),

                null

            )

            registrarWeb(
                "BRIDGE_KOTLIN_JS: $seleccion"
            )

        }

    }

}

// ======================================================
// ESTADO DE CADA WEBVIEW
// ======================================================

private class EstadoPortalWeb(

    urlInicial: String

) {

    var direccion by mutableStateOf(urlInicial)

    var cargando by mutableStateOf(true)

    var error by mutableStateOf<String?>(null)

    var tiempoCarga by mutableLongStateOf(0L)

    var inicioCarga: Long = 0L

}

// ======================================================
// CONFIGURACIÓN SEGURA DEL MOTOR WEB
// ======================================================

@SuppressLint("SetJavaScriptEnabled")
private fun crearWebViewEco(

    context: Context,

    esLocal: Boolean,

    estado: EstadoPortalWeb,

    onSeleccion: (String) -> Unit

): WebView {

    val webView = WebView(context)

    webView.apply {

        setBackgroundColor(
            android.graphics.Color.TRANSPARENT
        )

        settings.apply {

            // JavaScript necesario para el portal.

            javaScriptEnabled = true

            // Habilita localStorage y almacenamiento DOM.

            domStorageEnabled = true

            // Adaptación a dispositivos móviles.

            useWideViewPort = true

            loadWithOverviewMode = true

            textZoom = 100

            setSupportZoom(true)

            builtInZoomControls = true

            displayZoomControls = false

            // Facilita las pruebas de desconexión.

            cacheMode = WebSettings.LOAD_NO_CACHE

            // Seguridad del motor WebView.

            allowFileAccess = false

            allowContentAccess = false

            mixedContentMode =
                WebSettings.MIXED_CONTENT_NEVER_ALLOW

            javaScriptCanOpenWindowsAutomatically = false

            setSupportMultipleWindows(false)

            // El portal local no necesita Internet.

            blockNetworkLoads = esLocal

        }

        registrarWeb(

            "WEBVIEW CREADO | " +
                    "Tipo: ${if (esLocal) "LOCAL" else "HTTPS"}"

        )

        registrarWeb(
            "USER-AGENT: ${settings.userAgentString}"
        )

        // El puente solamente existe en el WebView local.
        // El WebView externo nunca recibe esta interfaz.

        if (esLocal) {

            addJavascriptInterface(

                EcoAndroidBridge(
                    webView = this,
                    onSeleccion = onSeleccion
                ),

                NOMBRE_BRIDGE

            )

            registrarWeb(
                "BRIDGE REGISTRADO: AndroidBridge"
            )

        }

        // ==================================================
        // CLIENTE PERSONALIZADO DE NAVEGACIÓN
        // ==================================================

        webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(

                view: WebView?,

                request: WebResourceRequest?

            ): Boolean {

                val uri = request?.url
                    ?: return true

                val permitido = if (esLocal) {

                    uri.toString() == URL_LOCAL

                } else {

                    uri.scheme.equals(
                        "https",
                        ignoreCase = true
                    )

                }

                registrarWeb(

                    "NAVEGACION: $uri | " +
                            "Permitida: $permitido"

                )

                return !permitido

            }

            // Bloquea recursos externos y archivos
            // diferentes al HTML autorizado.

            override fun shouldInterceptRequest(

                view: WebView?,

                request: WebResourceRequest?

            ): WebResourceResponse? {

                val url = request?.url?.toString()
                    ?: return null

                if (esLocal && url != URL_LOCAL) {

                    return WebResourceResponse(

                        "text/plain",

                        "UTF-8",

                        java.io.ByteArrayInputStream(
                            ByteArray(0)
                        )

                    )

                }

                return super.shouldInterceptRequest(
                    view,
                    request
                )

            }

            // ==========================================
            // INICIO DE CARGA
            // ==========================================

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

                estado.inicioCarga =
                    SystemClock.elapsedRealtime()

                estado.cargando = true

                estado.error = null

                estado.direccion =
                    url ?: if (esLocal) {
                        URL_LOCAL
                    } else {
                        URL_EXTERNA
                    }

                registrarWeb(
                    "INICIO DE CARGA: $url"
                )

            }

            // ==========================================
            // FINALIZACIÓN DE CARGA
            // ==========================================

            override fun onPageFinished(

                view: WebView?,

                url: String?

            ) {

                super.onPageFinished(view, url)

                estado.cargando = false

                estado.tiempoCarga =

                    SystemClock.elapsedRealtime() -
                            estado.inicioCarga

                val resultado =

                    if (estado.error == null) {

                        "FINALIZADA"

                    } else {

                        "FINALIZADA CON ERROR"

                    }

                registrarWeb(

                    "FIN DE CARGA: $url | " +
                            "Estado: $resultado | " +
                            "Tiempo: ${estado.tiempoCarga} ms"

                )

            }

            // ==========================================
            // ERRORES DE CONEXIÓN
            // ==========================================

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

                val codigo = error?.errorCode ?: -1

                val descripcion =

                    error?.description?.toString()
                        ?: "Error desconocido"

                registrarErrorWeb(

                    "ERROR DE CARGA | " +
                            "URL: ${request?.url} | " +
                            "Codigo: $codigo | " +
                            "Descripcion: $descripcion | " +
                            "Pagina principal: " +
                            "${request?.isForMainFrame}"

                )

                if (request?.isForMainFrame == true) {

                    estado.cargando = false

                    estado.error =

                        "No fue posible cargar la página.\n" +
                                "Código: $codigo\n" +
                                descripcion

                }

            }

            // ==========================================
            // ERRORES HTTP
            // ==========================================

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

                    errorResponse?.statusCode ?: -1

                registrarErrorWeb(

                    "ERROR HTTP | " +
                            "URL: ${request?.url} | " +
                            "Estado: $codigo"

                )

                if (request?.isForMainFrame == true) {

                    estado.cargando = false

                    estado.error =

                        "El servidor respondió " +
                                "con el código HTTP $codigo."

                }

            }

        }

        // ==================================================
        // CAPTURA DE EVENTOS JAVASCRIPT
        // ==================================================

        webChromeClient = object : WebChromeClient() {

            override fun onConsoleMessage(

                consoleMessage: ConsoleMessage?

            ): Boolean {

                if (esLocal) {

                    val mensaje =

                        "JAVASCRIPT: " +
                                "${consoleMessage?.message()} | " +
                                "Linea: " +
                                "${consoleMessage?.lineNumber()}"

                    Log.d(TAG_WEB, mensaje)

                    Log.d(TAG_LABORATORIO, mensaje)

                }

                return true

            }

        }

    }

    return webView

}

// ======================================================
// PANTALLA PRINCIPAL
// ======================================================

@Composable
fun PortalWebScreen(

    onBackClick: () -> Unit = {}

) {

    val context = LocalContext.current

    val colores = MaterialTheme.colorScheme

    var portalLocal by rememberSaveable {

        mutableStateOf(true)

    }

    var ultimaSeleccion by rememberSaveable {

        mutableStateOf<String?>(null)

    }

    val estadoLocal = remember {

        EstadoPortalWeb(URL_LOCAL)

    }

    val estadoExterno = remember {

        EstadoPortalWeb(URL_EXTERNA)

    }

    // ==================================================
    // WEBVIEW LOCAL INDEPENDIENTE
    // ==================================================

    val webViewLocal = remember(context) {

        crearWebViewEco(

            context = context,

            esLocal = true,

            estado = estadoLocal,

            onSeleccion = { tema ->

                ultimaSeleccion = tema

            }

        ).apply {

            loadUrl(URL_LOCAL)

        }

    }

    // ==================================================
    // WEBVIEW HTTPS INDEPENDIENTE
    // Sin acceso al puente JavaScript de Android.
    // ==================================================

    val webViewExterno = remember(context) {

        crearWebViewEco(

            context = context,

            esLocal = false,

            estado = estadoExterno,

            onSeleccion = {}

        )

    }

    var externoInicializado by remember {

        mutableStateOf(false)

    }

    // Cargar Internet únicamente cuando el usuario
    // selecciona el portal externo.

    LaunchedEffect(portalLocal) {

        if (!portalLocal && !externoInicializado) {

            externoInicializado = true

            webViewExterno.loadUrl(URL_EXTERNA)

        }

    }

    val webViewActual =

        if (portalLocal) {

            webViewLocal

        } else {

            webViewExterno

        }

    val estadoActual =

        if (portalLocal) {

            estadoLocal

        } else {

            estadoExterno

        }

    // ==================================================
    // GESTIÓN DEL BOTÓN ATRÁS
    // ==================================================

    val regresar: () -> Unit = {

        when {

            webViewActual.canGoBack() -> {

                webViewActual.goBack()

                registrarWeb(
                    "NAVEGACION: retroceso WebView"
                )

            }

            !portalLocal -> {

                portalLocal = true

                registrarWeb(
                    "NAVEGACION: regreso al portal local"
                )

            }

            else -> {

                onBackClick()

            }

        }

    }

    BackHandler {

        regresar()

    }

    // ==================================================
    // LIBERACIÓN DE RECURSOS
    // ==================================================

    DisposableEffect(

        webViewLocal,

        webViewExterno

    ) {

        onDispose {

            webViewLocal.removeJavascriptInterface(
                NOMBRE_BRIDGE
            )

            listOf(

                webViewLocal,

                webViewExterno

            ).forEach { webView ->

                webView.stopLoading()

                (webView.parent as? android.view.ViewGroup)
                    ?.removeView(webView)

                webView.destroy()

            }

            registrarWeb(
                "WEBVIEW: recursos liberados"
            )

        }

    }

    // ==================================================
    // INTERFAZ NATIVA MATERIAL DESIGN 3
    // ==================================================

    Column(

        modifier = Modifier

            .fillMaxSize()

            .background(colores.background)

    ) {

        // ==============================================
        // ENCABEZADO
        // ==============================================

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = colores.primaryContainer

        ) {

            Row(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                TextButton(

                    onClick = regresar,

                    modifier = Modifier
                        .heightIn(min = 48.dp)

                ) {

                    Text(

                        text = "‹ Atrás",

                        color = colores.onPrimaryContainer,

                        fontWeight = FontWeight.Bold

                    )

                }

                Column(

                    modifier = Modifier.weight(1f)

                ) {

                    Text(

                        text = "Portal Integrado",

                        fontSize = 20.sp,

                        fontWeight = FontWeight.Bold,

                        color = colores.onPrimaryContainer

                    )

                    Text(

                        text = "Centro de ayuda EcoRecicla",

                        fontSize = 11.sp,

                        color = colores.onPrimaryContainer

                    )

                }

                // ======================================================
// LOGOTIPO OFICIAL DE ECORECICLA
// Disponible incluso sin conexión a Internet.
// ======================================================

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Image(
                        painter = painterResource(
                            id = R.drawable.logo_ecorecicla
                        ),
                        contentDescription = "Logo oficial de EcoRecicla",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .clip(RoundedCornerShape(11.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

            }

        }

        // ==============================================
        // SELECTORES DEL PORTAL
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

                        portalLocal = true

                        registrarWeb(
                            "PORTAL SELECCIONADO: LOCAL"
                        )

                    },

                    modifier = Modifier

                        .weight(1f)

                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor =

                            if (portalLocal)
                                colores.primary
                            else
                                colores.secondaryContainer,

                        contentColor =

                            if (portalLocal)
                                colores.onPrimary
                            else
                                colores.onSecondaryContainer

                    )

                ) {

                    Text(

                        text = "Portal local",

                        fontSize = 12.sp

                    )

                }

                Button(

                    onClick = {

                        portalLocal = false

                        registrarWeb(
                            "PORTAL SELECCIONADO: HTTPS"
                        )

                    },

                    modifier = Modifier

                        .weight(1f)

                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor =

                            if (!portalLocal)
                                colores.primary
                            else
                                colores.secondaryContainer,

                        contentColor =

                            if (!portalLocal)
                                colores.onPrimary
                            else
                                colores.onSecondaryContainer

                    )

                ) {

                    Text(

                        text = "Portal en Internet",

                        fontSize = 12.sp

                    )

                }

            }

            // ==========================================
            // INTENT EXTERNO
            // ==========================================

            OutlinedButton(

                onClick = {

                    abrirNavegadorEcoRecicla(context)

                },

                modifier = Modifier

                    .fillMaxWidth()

                    .heightIn(min = 48.dp),

                shape = RoundedCornerShape(12.dp)

            ) {

                Text(
                    "Abrir en navegador externo"
                )

            }

            // ==========================================
            // INFORMACIÓN DEL RECURSO ACTUAL
            // ==========================================

            Surface(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp),

                color = colores.secondaryContainer

            ) {

                Column(

                    modifier = Modifier.padding(12.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(5.dp)

                ) {

                    Text(

                        text =

                            if (portalLocal)
                                "RECURSO LOCAL"
                            else
                                "RECURSO HTTPS",

                        fontSize = 10.sp,

                        fontWeight = FontWeight.Bold,

                        color = colores.onSecondaryContainer

                    )

                    Text(

                        text = estadoActual.direccion,

                        fontSize = 10.sp,

                        color = colores.onSecondaryContainer

                    )

                    if (!estadoActual.cargando) {

                        Text(

                            text =

                                "Tiempo de carga: " +
                                        "${estadoActual.tiempoCarga} ms",

                            fontSize = 10.sp,

                            color = colores.onSecondaryContainer

                        )

                    }

                }

            }

            // ==========================================
            // EVIDENCIA NATIVA DEL BRIDGE
            // ==========================================

            if (portalLocal) {

                ultimaSeleccion?.let { seleccion ->

                    Surface(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp),

                        color = colores.primaryContainer

                    ) {

                        Row(

                            modifier = Modifier

                                .fillMaxWidth()

                                .padding(12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            Text(

                                text = "✓",

                                fontSize = 24.sp,

                                color = colores.onPrimaryContainer

                            )

                            Spacer(
                                Modifier.width(10.dp)
                            )

                            Column(

                                modifier = Modifier.weight(1f)

                            ) {

                                Text(

                                    text = "Comunicación Web → Android",

                                    fontSize = 11.sp,

                                    fontWeight = FontWeight.Bold,

                                    color = colores.onPrimaryContainer

                                )

                                Text(

                                    text = seleccion,

                                    fontSize = 12.sp,

                                    color = colores.onPrimaryContainer

                                )

                            }

                            TextButton(

                                onClick = {

                                    ultimaSeleccion = null

                                }

                            ) {

                                Text("Cerrar")

                            }

                        }

                    }

                }

            }

        }

        // ==============================================
        // INDICADOR DE CARGA
        // ==============================================

        if (estadoActual.cargando) {

            LinearProgressIndicator(

                modifier = Modifier.fillMaxWidth(),

                color = colores.primary,

                trackColor = colores.secondaryContainer

            )

        }

        // ==============================================
        // MANEJO VISUAL DE ERRORES
        // ==============================================

        estadoActual.error?.let { error ->

            Surface(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(
                        horizontal = 12.dp,
                        vertical = 5.dp
                    ),

                shape = RoundedCornerShape(14.dp),

                color = colores.errorContainer

            ) {

                Column(

                    modifier = Modifier.padding(14.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    Text(

                        text = "Error de conexión",

                        fontSize = 16.sp,

                        fontWeight = FontWeight.Bold,

                        color = colores.onErrorContainer

                    )

                    Text(

                        text = error,

                        fontSize = 12.sp,

                        color = colores.onErrorContainer

                    )

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Button(

                            onClick = {

                                estadoActual.error = null

                                estadoActual.cargando = true

                                webViewActual.loadUrl(

                                    if (portalLocal)
                                        URL_LOCAL
                                    else
                                        estadoActual.direccion

                                )

                                registrarWeb(
                                    "REINTENTO DE CARGA"
                                )

                            },

                            modifier = Modifier.weight(1f)

                        ) {

                            Text("Reintentar")

                        }

                        OutlinedButton(

                            onClick = {

                                portalLocal = true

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
        // CONTENEDOR ANDROIDVIEW
        // ==============================================

        Box(

            modifier = Modifier

                .weight(1f)

                .fillMaxWidth()

        ) {

            // key garantiza que Compose cambie la vista
            // cuando seleccionamos otro portal.

            key(portalLocal) {

                AndroidView(

                    factory = {

                        // Evitar que la vista conserve
                        // un contenedor anterior.

                        (webViewActual.parent
                                as? android.view.ViewGroup)
                            ?.removeView(webViewActual)

                        webViewActual

                    },

                    modifier = Modifier.fillMaxSize()

                )

            }

        }

        // ==============================================
        // PIE DE PÁGINA NATIVO
        // ==============================================

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = colores.surface

        ) {

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(8.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally

            ) {

                Text(

                    text = "EcoRecicla · Taller Web 2.0",

                    fontSize = 10.sp,

                    fontWeight = FontWeight.Medium,

                    color = colores.onSurfaceVariant

                )

                Text(

                    text =

                        if (portalLocal)

                            "HTML5 · CSS3 · JavaScript · Kotlin"

                        else

                            "HTTPS · Navegación segura",

                    fontSize = 9.sp,

                    color = colores.onSurfaceVariant

                )

            }

        }

    }

}

// ======================================================
// FIN DEL ARCHIVO
// ECORECICLA MOBILE - TALLER WEB 2.0
// ======================================================
