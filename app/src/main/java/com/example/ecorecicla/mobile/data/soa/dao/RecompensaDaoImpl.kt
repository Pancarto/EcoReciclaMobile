package com.example.ecorecicla.mobile.data.soa.dao

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.util.Xml

import com.example.ecorecicla.mobile.data.soa.model.RecompensaDominio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser

/**
 * Implementacion del DAO para el taller de cierre.
 *
 * Responsabilidades:
 * 1. Leer archivos desde assets.
 * 2. Procesar registros JSON y XML.
 * 3. Transformar los datos al modelo de dominio.
 * 4. Filtrar recompensas activas.
 * 5. Ordenar alfabeticamente.
 * 6. Registrar metricas reales en Logcat.
 */
class RecompensaDaoImpl(
    context: Context
) : RecompensaDao {

    private val assets = context.applicationContext.assets

    companion object {

        private const val TAG = "CIERRE_U3"

        private const val ARCHIVO_JSON = "datos_app.json"

        private const val ARCHIVO_XML = "datos_app.xml"
    }

    /**
     * Lectura y procesamiento de JSON.
     */
    override suspend fun obtenerDesdeJson():
        List<RecompensaDominio> = withContext(Dispatchers.IO) {

        val inicio = SystemClock.elapsedRealtimeNanos()

        // Lectura del archivo original en bytes.
        val bytes = assets.open(ARCHIVO_JSON).use {
            it.readBytes()
        }

        val contenido = bytes.toString(Charsets.UTF_8)
            .removePrefix("\uFEFF")

        val arreglo = JSONArray(contenido)

        val registros = mutableListOf<RecompensaDominio>()

        // Conversion de objetos JSON al modelo Kotlin.
        for (i in 0 until arreglo.length()) {

            val objeto = arreglo.getJSONObject(i)

            registros.add(
                RecompensaDominio(
                    id = objeto.getInt("id"),
                    nombre = objeto.getString("nombre"),
                    estado = objeto.getString("estado"),
                    puntos = objeto.getInt("puntos")
                )
            )
        }

        val resultado = manipularDatos(registros)

        registrarMetricas(
            fuente = "JSON",
            bytes = bytes.size,
            inicio = inicio,
            originales = registros.size,
            resultado = resultado
        )

        resultado
    }

    /**
     * Lectura y procesamiento de XML.
     */
    override suspend fun obtenerDesdeXml():
        List<RecompensaDominio> = withContext(Dispatchers.IO) {

        val inicio = SystemClock.elapsedRealtimeNanos()

        val bytes = assets.open(ARCHIVO_XML).use {
            it.readBytes()
        }

        val registros = mutableListOf<RecompensaDominio>()

        val parser = Xml.newPullParser()

        bytes.inputStream().use { entrada ->

            parser.setInput(entrada, "UTF-8")

            var id = 0
            var nombre = ""
            var estado = ""
            var puntos = 0

            var evento = parser.eventType

            while (evento != XmlPullParser.END_DOCUMENT) {

                when (evento) {

                    XmlPullParser.START_TAG -> {

                        when (parser.name) {

                            "recompensa" -> {
                                id = 0
                                nombre = ""
                                estado = ""
                                puntos = 0
                            }

                            "id" -> {
                                id = parser.nextText().trim().toInt()
                            }

                            "nombre" -> {
                                nombre = parser.nextText().trim()
                            }

                            "estado" -> {
                                estado = parser.nextText().trim()
                            }

                            "puntos" -> {
                                puntos = parser.nextText().trim().toInt()
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {

                        if (parser.name == "recompensa") {

                            registros.add(
                                RecompensaDominio(
                                    id = id,
                                    nombre = nombre,
                                    estado = estado,
                                    puntos = puntos
                                )
                            )
                        }
                    }
                }

                evento = parser.next()
            }
        }

        val resultado = manipularDatos(registros)

        registrarMetricas(
            fuente = "XML",
            bytes = bytes.size,
            inicio = inicio,
            originales = registros.size,
            resultado = resultado
        )

        resultado
    }

    /**
     * Manipulacion de datos mediante operaciones Kotlin.
     */
    private fun manipularDatos(
        registros: List<RecompensaDominio>
    ): List<RecompensaDominio> {

        return registros

            // Operacion 1: filtrar recompensas activas.
            .filter { it.estaActiva }

            // Operacion 2: ordenar alfabeticamente.
            .sortedBy { it.nombre }
    }

    /**
     * Registro de evidencias y metricas reales.
     */
    private fun registrarMetricas(
        fuente: String,
        bytes: Int,
        inicio: Long,
        originales: Int,
        resultado: List<RecompensaDominio>
    ) {

        val tiempoMs =
            (SystemClock.elapsedRealtimeNanos() - inicio) /
                1_000_000.0

        Log.i(TAG, "================================")

        Log.i(TAG, "Fuente: $fuente")

        Log.i(TAG, "Tamano del archivo: $bytes bytes")

        Log.i(TAG, "Tiempo de procesamiento: $tiempoMs ms")

        Log.i(TAG, "Registros originales: $originales")

        Log.i(TAG, "Registros activos: ${resultado.size}")

        Log.i(TAG, "Registros excluidos: ${originales - resultado.size}")

        Log.i(TAG, "Ordenamiento: alfabetico ascendente")

        resultado.forEach { recompensa ->

            Log.i(
                TAG,
                "ID: ${recompensa.id} | " +
                    "${recompensa.nombre} | " +
                    "${recompensa.puntos} puntos"
            )
        }

        Log.i(TAG, "================================")
    }
}