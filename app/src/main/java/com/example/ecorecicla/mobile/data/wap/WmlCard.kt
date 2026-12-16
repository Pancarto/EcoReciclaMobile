package com.example.ecorecicla.mobile.data.wap

/**
 * Representa una tarjeta individual de un Deck WML.
 */
data class WmlCard(
    val id: String,
    val title: String,
    val body: String,
    val nextCardId: String,
    val actionLabel: String = "Continuar"
)