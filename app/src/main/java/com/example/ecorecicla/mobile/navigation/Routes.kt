package com.example.ecorecicla.mobile.navigation

// ======================================================
// ECORECICLA MOBILE
// ARCHIVO: Routes.kt
// RESPONSABILIDAD: Centralizar las rutas de navegación.
// ======================================================

sealed class Routes(val route: String) {

    // Autenticación.
    object Login : Routes("login")
    object Register : Routes("register")

    // Dashboard principal.
    object Dashboard : Routes("dashboard")

    // Registro de reciclajes.
    object Recycling : Routes("recycling")

    // Catálogo de recompensas.
    object Rewards : Routes("rewards")

    // Historial de movimientos.
    object History : Routes("history")

    // Premios adquiridos.
    object MyRewards : Routes("my_rewards")

    // Perfil independiente.
    object Profile : Routes("profile")

    // Módulo Web.
    object PortalWeb : Routes("portal_web")

    // Centro de datos JSON y XML.
    object CentroDatos : Routes("centro_datos")

    // Laboratorio WAP y WML.
    object WapSimulator : Routes("wap_simulator")
}