package com.example.ecorecicla.mobile.navigation

import com.example.ecorecicla.mobile.ui.screens.WapSimulatorScreen

import android.app.Application
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.ecorecicla.mobile.data.local.UsuarioLocal
import com.example.ecorecicla.mobile.data.repository.AuthRepository
import com.example.ecorecicla.mobile.data.repository.RecyclingRepository
import com.example.ecorecicla.mobile.data.repository.EstadisticasReciclaje
import com.example.ecorecicla.mobile.ui.components.*
import com.example.ecorecicla.mobile.ui.screens.*
import com.example.ecorecicla.mobile.viewmodel.AuthViewModel
import com.example.ecorecicla.mobile.viewmodel.RegisterViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

// ======================================================
// ECORECICLA MOBILE
// ARCHIVO: AppNavigation.kt
// RESPONSABILIDAD: Navegación y gestión de sesión.
// ======================================================

data class SesionUiState(
    val usuario: UsuarioLocal? = null,
    val verificando: Boolean = true,
    val cerrandoSesion: Boolean = false,
    val mostrandoDespedida: Boolean = false,
    val error: String? = null,
    val varianteBienvenida: Int = 0,
    val nombreBienvenida: String? = null,
    val varianteDespedida: Int = 0,
    val nombreDespedida: String? = null
)

// ======================================================
// VIEWMODEL DE SESIÓN
// ======================================================

class SesionViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        AuthRepository(application)

    private val preferenciasVisuales =
        application.getSharedPreferences(
            "ecorecicla_bienvenida",
            Context.MODE_PRIVATE
        )

    private val _estado =
        MutableStateFlow(SesionUiState())

    val estado = _estado.asStateFlow()

    init {
        restaurarSesion()
    }

    // Seleccionar una ilustración diferente.
    private fun seleccionarVariante(
        clave: String
    ): Int {

        val anterior =
            preferenciasVisuales.getInt(clave, -1)

        val nueva = (0..5)
            .filter { it != anterior }
            .random(Random.Default)

        preferenciasVisuales.edit()
            .putInt(clave, nueva)
            .apply()

        return nueva
    }

    // Recuperar sesión automáticamente.
    fun restaurarSesion() {

        if (
            _estado.value.cerrandoSesion ||
            _estado.value.mostrandoDespedida
        ) return

        val variante =
            seleccionarVariante("ultima_ilustracion")

        _estado.update {
            it.copy(
                verificando = true,
                error = null,
                varianteBienvenida = variante,
                nombreBienvenida = null
            )
        }

        viewModelScope.launch {

            try {

                val usuario =
                    repository.recuperarSesion()

                _estado.update {
                    it.copy(
                        nombreBienvenida = usuario?.nombre
                    )
                }

                delay(DURACION_BIENVENIDA)

                _estado.value = SesionUiState(
                    usuario = usuario,
                    verificando = false
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.value = SesionUiState(
                    verificando = false,
                    error = "No se pudo verificar la sesión guardada."
                )
            }
        }
    }

    // Inicio de sesión manual.
    fun iniciarSesion(usuario: UsuarioLocal) {

        if (
            _estado.value.verificando ||
            _estado.value.cerrandoSesion ||
            _estado.value.mostrandoDespedida
        ) return

        val variante =
            seleccionarVariante("ultima_ilustracion")

        _estado.value = SesionUiState(
            usuario = usuario,
            verificando = true,
            varianteBienvenida = variante,
            nombreBienvenida = usuario.nombre
        )

        viewModelScope.launch {

            delay(DURACION_BIENVENIDA)

            _estado.value = SesionUiState(
                usuario = usuario,
                verificando = false
            )
        }
    }

    // Cerrar sesión sin eliminar información.
    fun cerrarSesion() {

        val actual = _estado.value

        if (
            actual.cerrandoSesion ||
            actual.mostrandoDespedida ||
            actual.verificando
        ) return

        val nombre = actual.usuario?.nombre

        val teniaUsuario = actual.usuario != null

        _estado.update {
            it.copy(
                cerrandoSesion = true,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                val eliminada =
                    repository.eliminarSesion()

                if (eliminada) {

                    if (teniaUsuario) {

                        val variante =
                            seleccionarVariante(
                                "ultima_despedida"
                            )

                        _estado.value = SesionUiState(
                            usuario = null,
                            verificando = false,
                            mostrandoDespedida = true,
                            varianteDespedida = variante,
                            nombreDespedida = nombre
                        )

                        delay(DURACION_DESPEDIDA)
                    }

                    _estado.value = SesionUiState(
                        usuario = null,
                        verificando = false
                    )

                } else {

                    _estado.update {
                        it.copy(
                            cerrandoSesion = false,
                            error = "No se pudo cerrar la sesión."
                        )
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.update {
                    it.copy(
                        cerrandoSesion = false,
                        mostrandoDespedida = false,
                        error = "Ocurrió un error al cerrar la sesión."
                    )
                }
            }
        }
    }

    fun limpiarError() {

        _estado.update {
            it.copy(error = null)
        }
    }
}

// ======================================================
// NAVEGACIÓN PRINCIPAL
// ======================================================

@Composable
fun AppNavigation() {

    val context = LocalContext.current

    val repository = remember {
        AuthRepository(context.applicationContext)
    }

    val recyclingRepository = remember {
        RecyclingRepository(context.applicationContext)
    }

    val sesionViewModel: SesionViewModel =
        viewModel()

    val sesion by
    sesionViewModel.estado.collectAsState()

    val usuario = sesion.usuario

    // Bienvenida animada.
    if (sesion.verificando) {

        WelcomeScreen(
            variante = sesion.varianteBienvenida,
            nombreUsuario = sesion.nombreBienvenida
        )

        return
    }

    // Despedida animada.
    if (sesion.mostrandoDespedida) {

        FarewellScreen(
            nombreUsuario = sesion.nombreDespedida,
            variante = sesion.varianteDespedida
        )

        return
    }

    // Error al recuperar sesión.
    if (usuario == null && sesion.error != null) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background
                ),
            contentAlignment = Alignment.Center
        ) {

            EcoErrorDialog(
                titulo = "No pudimos recuperar tu sesión",
                mensaje = sesion.error.orEmpty(),

                onDismiss = {
                    sesionViewModel.cerrarSesion()
                },

                onReintentar = {
                    sesionViewModel.restaurarSesion()
                }
            )
        }

        return
    }

    // Navegación independiente para cada usuario.
    key(usuario?.id) {

        val navController =
            rememberNavController()

        val entradaActual by
        navController.currentBackStackEntryAsState()

        val rutaActual =
            entradaActual?.destination?.route

        // Identificar pestaña activa.
        val pestanaActual = when (rutaActual) {

            Routes.Dashboard.route ->
                EcoTab.INICIO

            Routes.Recycling.route ->
                EcoTab.RECICLAR

            Routes.Rewards.route,
            Routes.MyRewards.route ->
                EcoTab.PREMIOS

            Routes.History.route ->
                EcoTab.HISTORIAL

            Routes.Profile.route ->
                EcoTab.PERFIL

            else -> null
        }

        // Navegar hacia una pantalla secundaria.
        fun navegar(ruta: String) {

            if (
                navController.currentDestination?.route == ruta
            ) return

            navController.navigate(ruta) {
                launchSingleTop = true
            }
        }

        // Regresar al dashboard.
        fun volverInicio() {

            if (
                navController.currentDestination?.route ==
                Routes.Dashboard.route
            ) return

            navController.navigate(
                Routes.Dashboard.route
            ) {

                popUpTo(Routes.Dashboard.route) {
                    inclusive = false
                }

                launchSingleTop = true
            }
        }

        // Navegar entre pestañas principales.
        fun navegarPestana(tab: EcoTab) {

            val destino = when (tab) {

                EcoTab.INICIO ->
                    Routes.Dashboard.route

                EcoTab.RECICLAR ->
                    Routes.Recycling.route

                EcoTab.PREMIOS ->
                    Routes.Rewards.route

                EcoTab.HISTORIAL ->
                    Routes.History.route

                EcoTab.PERFIL ->
                    Routes.Profile.route
            }

            if (
                navController.currentDestination?.route ==
                destino
            ) return

            navController.navigate(destino) {

                popUpTo(Routes.Dashboard.route) {
                    inclusive = false
                }

                launchSingleTop = true
            }
        }

        // Ocultar barra inferior en el portal web,
        // autenticación y dashboard.
        val mostrarBarra =
            usuario != null &&
                    pestanaActual != null &&
                    rutaActual != Routes.Dashboard.route &&
                    !sesion.cerrandoSesion

        Scaffold(
            containerColor =
                MaterialTheme.colorScheme.background,

            contentWindowInsets =
                WindowInsets(0, 0, 0, 0),

            bottomBar = {

                if (mostrarBarra) {

                    pestanaActual?.let { tab ->

                        EcoBottomBar(
                            selectedTab = tab,

                            onTabSelected = { nueva ->
                                navegarPestana(nueva)
                            }
                        )
                    }
                }
            }

        ) { paddingPrincipal ->

            NavHost(
                navController = navController,

                startDestination =
                    if (usuario != null)
                        Routes.Dashboard.route
                    else
                        Routes.Login.route,

                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingPrincipal)
                    .consumeWindowInsets(paddingPrincipal)
            ) {

                // ======================================
                // LOGIN
                // ======================================

                composable(Routes.Login.route) {

                    val authViewModel: AuthViewModel =
                        viewModel()

                    val estado by
                    authViewModel.uiState.collectAsState()

                    var errorCuenta by remember {
                        mutableStateOf<String?>(null)
                    }

                    LaunchedEffect(
                        estado.isAuthenticated,
                        estado.usuarioId
                    ) {

                        val id = estado.usuarioId

                        if (
                            estado.isAuthenticated &&
                            id != null
                        ) {

                            try {

                                val cuenta =
                                    repository.obtenerUsuario(id)

                                if (cuenta != null) {

                                    sesionViewModel.iniciarSesion(
                                        cuenta
                                    )

                                } else {

                                    repository.eliminarSesion()

                                    authViewModel.clearState()

                                    errorCuenta =
                                        "No se encontró la cuenta."
                                }

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                authViewModel.clearState()

                                errorCuenta =
                                    "No se pudo consultar la cuenta."
                            }
                        }
                    }

                    LoginScreen(
                        authViewModel = authViewModel,

                        onRegister = {
                            navegar(Routes.Register.route)
                        }
                    )

                    errorCuenta?.let { error ->

                        EcoErrorDialog(
                            titulo = "Inicio de sesión",
                            mensaje = error,

                            onDismiss = {
                                errorCuenta = null
                            }
                        )
                    }
                }

                // ======================================
                // REGISTRO
                // ======================================

                composable(Routes.Register.route) {

                    val registerViewModel: RegisterViewModel =
                        viewModel()

                    val estado by
                    registerViewModel.uiState.collectAsState()

                    LaunchedEffect(estado.isRegistered) {

                        if (estado.isRegistered) {

                            navController.popBackStack()
                        }
                    }

                    RegisterScreen(
                        registerViewModel = registerViewModel,

                        onLoginClick = {
                            navController.popBackStack()
                        }
                    )
                }

                // ======================================
                // DASHBOARD
                // ======================================

                composable(Routes.Dashboard.route) {

                    val cuenta = usuario

                    if (cuenta == null) {

                        LaunchedEffect(Unit) {

                            navController.navigate(
                                Routes.Login.route
                            ) {

                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }

                                launchSingleTop = true
                            }
                        }

                    } else {

                        var estadisticas by remember(cuenta.id) {

                            mutableStateOf<EstadisticasReciclaje?>(
                                null
                            )
                        }

                        var error by remember {
                            mutableStateOf<String?>(null)
                        }

                        var reintento by remember {
                            mutableIntStateOf(0)
                        }

                        var confirmarSalida by remember {
                            mutableStateOf(false)
                        }

                        LaunchedEffect(cuenta.id, reintento) {

                            error = null

                            try {

                                estadisticas =
                                    recyclingRepository
                                        .obtenerEstadisticas(
                                            cuenta.id
                                        )

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                error =
                                    "No se pudieron cargar tus estadísticas."
                            }
                        }

                        val datos = estadisticas

                        when {

                            error != null -> {

                                EcoErrorDialog(
                                    titulo =
                                        "No pudimos cargar tus datos",

                                    mensaje = error.orEmpty(),

                                    onDismiss = {
                                        error = null
                                        confirmarSalida = true
                                    },

                                    onReintentar = {
                                        reintento++
                                    }
                                )
                            }

                            datos == null -> {

                                if (!confirmarSalida) {

                                    EcoCargandoDialog(
                                        titulo =
                                            "Preparando tu espacio",

                                        mensaje =
                                            "Estamos consultando tu impacto ambiental."
                                    )
                                }
                            }

                            else -> {

                                DashboardScreen(
                                    nombreUsuario = cuenta.nombre,
                                    puntos = datos.puntos,
                                    kilogramos = datos.kilogramos,
                                    reciclajes = datos.reciclajes,

                                    onRecyclingClick = {
                                        navegarPestana(
                                            EcoTab.RECICLAR
                                        )
                                    },

                                    onRewardsClick = {
                                        navegarPestana(
                                            EcoTab.PREMIOS
                                        )
                                    },

                                    onPointsClick = {
                                        navegarPestana(
                                            EcoTab.HISTORIAL
                                        )
                                    },

                                    onHistoryClick = {
                                        navegarPestana(
                                            EcoTab.HISTORIAL
                                        )
                                    },

                                    onProfileClick = {
                                        navegarPestana(
                                            EcoTab.PERFIL
                                        )
                                    },

                                    onMyRewardsClick = {
                                        navegar(
                                            Routes.MyRewards.route
                                        )
                                    }
                                )
                            }
                        }

                        if (
                            confirmarSalida &&
                            !sesion.cerrandoSesion
                        ) {

                            EcoCerrarSesionDialog(
                                nombre = cuenta.nombre,

                                onCancelar = {
                                    confirmarSalida = false
                                    reintento++
                                },

                                onConfirmar = {
                                    confirmarSalida = false
                                    sesionViewModel.cerrarSesion()
                                }
                            )
                        }
                    }
                }

                // ======================================
                // RECICLAJE
                // ======================================

                composable(Routes.Recycling.route) {

                    usuario?.let { cuenta ->

                        RecyclingScreen(
                            usuarioId = cuenta.id,

                            onBackClick = {
                                volverInicio()
                            }
                        )
                    }
                }

                // ======================================
                // RECOMPENSAS
                // ======================================

                composable(Routes.Rewards.route) {

                    usuario?.let { cuenta ->

                        RewardsScreen(
                            usuarioId = cuenta.id,

                            onBackClick = {
                                volverInicio()
                            },

                            onMyRewardsClick = {
                                navegar(
                                    Routes.MyRewards.route
                                )
                            }
                        )
                    }
                }

                // ======================================
                // MIS PREMIOS
                // ======================================

                composable(Routes.MyRewards.route) {

                    usuario?.let { cuenta ->

                        MyRewardsScreen(
                            usuarioId = cuenta.id,

                            onBackClick = {

                                if (!navController.popBackStack()) {

                                    volverInicio()
                                }
                            },

                            onExploreClick = {

                                val regreso =
                                    navController.popBackStack(
                                        Routes.Rewards.route,
                                        inclusive = false
                                    )

                                if (!regreso) {

                                    navegarPestana(
                                        EcoTab.PREMIOS
                                    )
                                }
                            }
                        )
                    }
                }

                // ======================================
                // HISTORIAL
                // ======================================

                composable(Routes.History.route) {

                    usuario?.let { cuenta ->

                        HistoryScreen(
                            usuarioId = cuenta.id,

                            onBackClick = {
                                volverInicio()
                            },

                            onMyRewardsClick = {
                                navegar(
                                    Routes.MyRewards.route
                                )
                            }
                        )
                    }
                }

                // ======================================
                // PERFIL
                // ======================================

                composable(Routes.Profile.route) {

                    usuario?.let { cuenta ->

                        var datos by remember(cuenta.id) {

                            mutableStateOf<EstadisticasReciclaje?>(
                                null
                            )
                        }

                        var error by remember {
                            mutableStateOf<String?>(null)
                        }

                        var reintento by remember {
                            mutableIntStateOf(0)
                        }

                        LaunchedEffect(cuenta.id, reintento) {

                            error = null

                            try {

                                datos =
                                    recyclingRepository
                                        .obtenerEstadisticas(
                                            cuenta.id
                                        )

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                error =
                                    "No pudimos consultar tu perfil."
                            }
                        }

                        val estadisticas = datos

                        when {

                            error != null -> {

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {

                                    EcoErrorDialog(
                                        titulo =
                                            "No pudimos cargar tu perfil",

                                        mensaje = error.orEmpty(),

                                        onDismiss = {
                                            volverInicio()
                                        },

                                        onReintentar = {
                                            reintento++
                                        }
                                    )
                                }
                            }

                            estadisticas == null -> {

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {

                                    EcoCargandoDialog(
                                        titulo =
                                            "Consultando tu perfil",

                                        mensaje =
                                            "Estamos preparando tus datos."
                                    )
                                }
                            }

                            else -> {

                                ProfileScreen(
                                    nombreUsuario = cuenta.nombre,
                                    correo = cuenta.correo,
                                    puntos = estadisticas.puntos,
                                    reciclajes = estadisticas.reciclajes,
                                    kilogramos = estadisticas.kilogramos,

                                    onBackClick = {
                                        volverInicio()
                                    },

                                    onMyRewardsClick = {
                                        navegar(
                                            Routes.MyRewards.route
                                        )
                                    },

                                    onHistoryClick = {
                                        navegarPestana(
                                            EcoTab.HISTORIAL
                                        )
                                    },

                                    onRewardsClick = {
                                        navegarPestana(
                                            EcoTab.PREMIOS
                                        )
                                    },

                                    onRecyclingClick = {
                                        navegarPestana(
                                            EcoTab.RECICLAR
                                        )
                                    },

                                    onLogoutClick = {
                                        sesionViewModel.cerrarSesion()
                                    },

                                    // NUEVA NAVEGACIÓN WEB.
                                    onPortalWebClick = {
                                        navegar(
                                            Routes.PortalWeb.route
                                        )
                                    },
                                    onCentroDatosClick = {
    navegar(Routes.CentroDatos.route)
},
onWapSimulatorClick = {
    navegar(Routes.WapSimulator.route)
}
                                )
                            }
                        }
                    }
                }

                // ======================================
                // NUEVO MÓDULO WEB
                // ======================================

                // Laboratorio WAP y WML.
composable(Routes.WapSimulator.route) {

    if (usuario != null) {

        WapSimulatorScreen(
            onBackClick = {
                if (!navController.popBackStack()) {
                    navegarPestana(EcoTab.PERFIL)
                }
            }
        )

    } else {

        LaunchedEffect(Unit) {
            navController.navigate(Routes.Login.route) {
                popUpTo(0) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }
}

composable(Routes.CentroDatos.route) {

                    if (usuario != null) {

                        CentroDatosScreen(
                            onBackClick = {
                                if (!navController.popBackStack()) {
                                    navegarPestana(EcoTab.PERFIL)
                                }
                            }
                        )

                    } else {

                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.Login.route) {
                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                }

                composable(Routes.PortalWeb.route) {

                    if (usuario != null) {

                        PortalWebScreen(
                            onBackClick = {
                                if (!navController.popBackStack()) {
                                    navegarPestana(
                                        EcoTab.PERFIL
                                    )
                                }
                            }
                        )

                    } else {

                        LaunchedEffect(Unit) {

                            navController.navigate(
                                Routes.Login.route
                            ) {

                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }

                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
        }
    }

    // ==============================================
    // ESTADOS GLOBALES
    // ==============================================

    if (sesion.cerrandoSesion) {

        EcoCargandoDialog(
            titulo = "Cerrando tu sesión",
            mensaje = "Estamos protegiendo tu información."
        )
    }

    if (
        usuario != null &&
        sesion.error != null &&
        !sesion.cerrandoSesion
    ) {

        EcoErrorDialog(
            titulo = "No pudimos cerrar tu sesión",
            mensaje = sesion.error.orEmpty(),

            onDismiss = {
                sesionViewModel.limpiarError()
            },

            onReintentar = {
                sesionViewModel.cerrarSesion()
            }
        )
    }
}

// ======================================================
// PORTAL WEB INTEGRADO
// AndroidView + WebView + HTML local.
// ======================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PortalIntegradoEcoScreen(
    onBackClick: () -> Unit
) {

    val context = LocalContext.current

    val verde = Color(0xFF166534)

    val direccionLocal =
        "file:///android_asset/portal_movil.html"

    val webView = remember(context) {

        WebView(context).apply {

            // Permitir JavaScript para los controles HTML.
            settings.javaScriptEnabled = true

            settings.domStorageEnabled = true

            // Evitar acceso innecesario a archivos.
            settings.allowFileAccess = false
            settings.allowContentAccess = false

            // Mantener el portal dentro de la aplicación.
            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?
                ): Boolean {

                    val url =
                        request?.url?.toString().orEmpty()

                    // Solo permitir la página local del portal.
                    return url.substringBefore("#") != direccionLocal
                }
            }

            loadUrl(direccionLocal)
        }
    }

    // Liberar recursos cuando se abandona la pantalla.
    DisposableEffect(webView) {

        onDispose {

            webView.stopLoading()
            webView.destroy()
        }
    }

    Scaffold(

        containerColor = Color(0xFFF4F7F5),

        topBar = {

            TopAppBar(

                title = {

                    Column {

                        Text(
                            text = "Centro de ayuda",
                            color = verde
                        )

                        Text(
                            text = "Portal integrado EcoRecicla",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },

                navigationIcon = {

                    TextButton(
                        onClick = onBackClick
                    ) {

                        Text(
                            text = "‹ Volver",
                            color = verde
                        )
                    }
                },

                actions = {

                    TextButton(
                        onClick = {
                            webView.reload()
                        }
                    ) {

                        Text(
                            text = "Recargar",
                            color = verde
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }

    ) { padding ->

        AndroidView(

            factory = {
                webView
            },

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

// ======================================================
// FIN DEL ARCHIVO
// ECORECICLA MOBILE
// ======================================================
