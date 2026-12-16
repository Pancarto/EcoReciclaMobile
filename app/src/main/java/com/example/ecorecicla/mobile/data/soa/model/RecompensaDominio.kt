package com.example.ecorecicla.mobile.data.soa.model

/**
 * Modelo de dominio de las recompensas de EcoRecicla.
 *
 * Es independiente del formato de almacenamiento.
 * Puede representar datos provenientes de JSON,
 * XML, SQLite o servicios web.
 */
data class RecompensaDominio(

    val id: Int,

    val nombre: String,

    val estado: String,

    val puntos: Int

) {

    // Determina si la recompensa esta disponible.
    val estaActiva: Boolean
        get() = estado.equals("ACTIVO", ignoreCase = true)
}