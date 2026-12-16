package com.example.ecorecicla.mobile.data.wap

import android.content.Context
import android.util.Log
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.ByteArrayInputStream

/**
 * Micro-interprete WML para EcoRecicla Mobile.
 *
 * Procesa documentos locales mediante XmlPullParser
 * sin realizar peticiones HTTP.
 */
object WmlParser {

    private const val TAG = "TALLER_WAP"

    // Carga el Deck original desde assets.
    fun cargarDeck(context: Context): List<WmlCard> {

        val bytes = context.assets
            .open("flujo_wap.wml")
            .use { it.readBytes() }

        val tarjetas = interpretar(bytes)

        Log.i(TAG, "Cards cargadas: ${tarjetas.size}")

        return tarjetas
    }

    // Interpreta los eventos del documento XML.
    fun interpretar(bytes: ByteArray): List<WmlCard> {

        val tarjetas = mutableListOf<WmlCard>()

        try {

            val parser = Xml.newPullParser()

            // No procesar declaraciones DTD externas.
            parser.setFeature(
                XmlPullParser.FEATURE_PROCESS_DOCDECL,
                false
            )

            parser.setInput(
                ByteArrayInputStream(bytes),
                "UTF-8"
            )

            var id = ""
            var titulo = ""
            var destino = ""
            var accion = "Continuar"

            var dentroCard = false
            var dentroParrafo = false

            val cuerpo = StringBuilder()

            var evento = parser.eventType

            while (evento != XmlPullParser.END_DOCUMENT) {

                when (evento) {

                    XmlPullParser.START_TAG -> {

                        when (parser.name) {

                            "card" -> {

                                dentroCard = true

                                id = parser.getAttributeValue(
                                    null, "id"
                                ).orEmpty()

                                titulo = parser.getAttributeValue(
                                    null, "title"
                                ).orEmpty()

                                destino = ""
                                accion = "Continuar"

                                cuerpo.clear()
                            }

                            "p" -> {
                                dentroParrafo = dentroCard
                            }

                            "do" -> {

                                if (dentroCard) {
                                    accion = parser.getAttributeValue(
                                        null, "label"
                                    ) ?: "Continuar"
                                }
                            }

                            "go" -> {

                                if (dentroCard) {

                                    val href =
                                        parser.getAttributeValue(
                                            null, "href"
                                        ).orEmpty()

                                    if (href.startsWith("#")) {
                                        destino = href.removePrefix("#")
                                    }
                                }
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {

                        if (dentroCard && dentroParrafo) {
                            cuerpo.append(parser.text)
                        }
                    }

                    XmlPullParser.END_TAG -> {

                        when (parser.name) {

                            "p" -> {

                                dentroParrafo = false

                                if (dentroCard) {
                                    cuerpo.append("\n")
                                }
                            }

                            "card" -> {

                                tarjetas.add(
                                    WmlCard(
                                        id = id,
                                        title = titulo,
                                        body = cuerpo.toString().trim(),
                                        nextCardId = destino,
                                        actionLabel = accion
                                    )
                                )

                                dentroCard = false
                            }
                        }
                    }
                }

                evento = parser.next()
            }

            return tarjetas

        } catch (error: XmlPullParserException) {

            Log.e(
                TAG,
                "Error sintactico XML: ${error.message}",
                error
            )

            throw error
        }
    }

    // Registra el peso exacto de los recursos locales.
    fun auditarPayload(context: Context) {

        val archivos = listOf(
            "flujo_wap.wml",
            "flujo_xhtml.xhtml"
        )

        archivos.forEach { archivo ->

            val bytes = context.assets
                .open(archivo)
                .use { it.readBytes().size }

            Log.i(TAG, "Payload $archivo: $bytes bytes")
        }
    }

    // Registra la navegacion entre tarjetas en memoria.
    fun registrarTransicion(origen: String, destino: String) {

        Log.i(
            TAG,
            "Transicion local: $origen -> $destino | Sin HTTP"
        )
    }

    // Prueba controlada sin modificar los archivos originales.
    fun probarErrorSintactico(context: Context): Boolean {

        val original = context.assets
            .open("flujo_wap.wml")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        // Elimina intencionalmente un cierre de parrafo.
        val incorrecto = original.replaceFirst("</p>", "")

        return try {

            interpretar(
                incorrecto.toByteArray(Charsets.UTF_8)
            )

            Log.w(TAG, "No se detecto el error esperado")

            false

        } catch (error: XmlPullParserException) {

            Log.i(TAG, "Prueba de rigor sintactico: SUPERADA")

            true
        }
    }
}