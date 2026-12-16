package com.example.ecorecicla.mobile.data.soa.dao

import com.example.ecorecicla.mobile.data.soa.model.RecompensaDominio

/**
 * Contrato de acceso a datos.
 *
 * Permite consultar recompensas sin que la interfaz
 * grafica dependa directamente de JSON o XML.
 */
interface RecompensaDao {

    // Consulta de recompensas desde JSON.
    suspend fun obtenerDesdeJson(): List<RecompensaDominio>

    // Consulta de recompensas desde XML.
    suspend fun obtenerDesdeXml(): List<RecompensaDominio>
}