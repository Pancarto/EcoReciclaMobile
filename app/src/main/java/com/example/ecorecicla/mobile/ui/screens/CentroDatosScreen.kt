package com.example.ecorecicla.mobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.ecorecicla.mobile.R
import com.example.ecorecicla.mobile.data.soa.dao.RecompensaDao
import com.example.ecorecicla.mobile.data.soa.dao.RecompensaDaoImpl
import com.example.ecorecicla.mobile.data.soa.model.RecompensaDominio

import kotlinx.coroutines.CancellationException

// ======================================================
// ECORECICLA MOBILE
// MODULO: Centro de datos
// TALLER: Cierre Unidad 3
// RESPONSABILIDAD: Visualizar datos mediante el patron DAO.
// ======================================================

private val DatosVerde = Color(0xFF166534)
private val DatosFondo = Color(0xFFF4F8F5)
private val DatosClaro = Color(0xFFE4F2E8)
private val DatosTexto = Color(0xFF172B21)
private val DatosGris = Color(0xFF52645A)

@Composable
fun CentroDatosScreen(
    onBackClick: () -> Unit = {}
) {

    val context = LocalContext.current

    // La pantalla depende del contrato DAO.
    val dao: RecompensaDao = remember(context) {
        RecompensaDaoImpl(context)
    }

    // Estados de la interfaz.
    var fuente by remember {
        mutableStateOf("JSON")
    }

    var recompensas by remember {
        mutableStateOf<List<RecompensaDominio>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var actualizacion by remember {
        mutableStateOf(0)
    }

    // Consultar nuevamente cuando cambia la fuente.
    // El DAO ejecuta la lectura en Dispatchers.IO.
    LaunchedEffect(fuente, actualizacion) {

        cargando = true
        error = null
        recompensas = emptyList()

        try {

            recompensas = when (fuente) {

                "JSON" -> dao.obtenerDesdeJson()

                else -> dao.obtenerDesdeXml()
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = e.message
                ?: "No fue posible consultar los datos."

        } finally {

            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DatosFondo)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ==============================================
        // ENCABEZADO INSTITUCIONAL
        // ==============================================

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onBackClick) {
                Text(
                    text = "←",
                    fontSize = 26.sp,
                    color = DatosVerde
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Centro de datos",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DatosVerde
                )

                Text(
                    text = "EcoRecicla · Integración SOA",
                    fontSize = 12.sp,
                    color = DatosGris
                )
            }

            Surface(
                modifier = Modifier.size(55.dp),
                shape = RoundedCornerShape(15.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.logo_ecorecicla
                    ),
                    contentDescription = "Logo EcoRecicla",
                    modifier = Modifier.padding(5.dp)
                )
            }
        }

        // ==============================================
        // PRESENTACION DEL MODULO
        // ==============================================

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DatosVerde,
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "EXPLORADOR DE DATOS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBBF7D0)
                )

                Text(
                    text = "Recompensas ecológicas",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "Consulta información desde JSON y XML mediante una capa de acceso a datos independiente.",
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color.White
                )
            }
        }

        // ==============================================
        // SELECTOR DE FUENTE
        // ==============================================

        Text(
            text = "Fuente de información",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DatosTexto
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            listOf("JSON", "XML").forEach { opcion ->

                val seleccionado = fuente == opcion

                Button(
                    onClick = {
                        fuente = opcion
                    },

                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seleccionado) {
                            DatosVerde
                        } else {
                            DatosClaro
                        },

                        contentColor = if (seleccionado) {
                            Color.White
                        } else {
                            DatosVerde
                        }
                    )
                ) {

                    Text(
                        text = "Fuente $opcion",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==============================================
        // RESULTADOS DEL PROCESAMIENTO
        // ==============================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IndicadorDatos(
                titulo = "Formato seleccionado",
                valor = fuente,
                modifier = Modifier.weight(1f)
            )

            IndicadorDatos(
                titulo = "Registros activos",
                valor = if (cargando || error != null) {
                    "—"
                } else {
                    recompensas.size.toString()
                },
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DatosClaro,
            shape = RoundedCornerShape(15.dp)
        ) {

            Column(
                modifier = Modifier.padding(15.dp)
            ) {

                Text(
                    text = "Transformación de datos",
                    fontWeight = FontWeight.Bold,
                    color = DatosVerde
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = "Filtro: recompensas activas\n" +
                        "Orden: alfabético ascendente",
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                    color = DatosTexto
                )
            }
        }

        Text(
            text = "Resultados de la consulta",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DatosTexto
        )

        when {

            cargando -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(25.dp),

                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = DatosVerde
                    )
                }
            }

            error != null -> {

                Surface(
                    color = Color(0xFFFEE2E2),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = error.orEmpty(),
                            color = Color(0xFFB91C1C)
                        )

                        TextButton(
                            onClick = {
                                actualizacion++
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            recompensas.isEmpty() -> {

                Text(
                    text = "No hay recompensas activas.",
                    color = DatosGris
                )
            }

            else -> {

                recompensas.forEach { recompensa ->

                    TarjetaRecompensaDatos(
                        recompensa = recompensa
                    )
                }
            }
        }

        // ==============================================
        // INFORMACION TECNICA
        // ==============================================

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 1.dp
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Información técnica",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DatosVerde
                )

                Text(
                    text = "Patrón arquitectónico: DAO",
                    color = DatosTexto
                )

                Text(
                    text = if (fuente == "JSON") {
                        "Procesador: JSONArray / JSONObject"
                    } else {
                        "Procesador: XmlPullParser"
                    },
                    color = DatosTexto
                )

                Text(
                    text = "Métricas reales: bytes y tiempo en milisegundos.",
                    fontSize = 13.sp,
                    color = DatosGris
                )

                Text(
                    text = "Logcat: CIERRE_U3",
                    fontWeight = FontWeight.Bold,
                    color = DatosVerde
                )

                OutlinedButton(
                    onClick = {
                        actualizacion++
                    },

                    enabled = !cargando,

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DatosVerde
                    )
                ) {

                    Text("Volver a procesar datos")
                }
            }
        }

        // El laboratorio no modifica puntos ni inventario.
        Text(
            text = "Módulo académico de interoperabilidad. " +
                "Los datos de prueba no modifican el catálogo " +
                "ni los puntos almacenados en SQLite.",

            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = DatosGris
        )

        Spacer(Modifier.height(16.dp))
    }
}

// ======================================================
// COMPONENTE REUTILIZABLE: INDICADOR
// ======================================================

@Composable
private fun IndicadorDatos(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            Text(
                text = titulo,
                fontSize = 12.sp,
                color = DatosGris
            )

            Text(
                text = valor,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DatosVerde
            )
        }
    }
}

// ======================================================
// COMPONENTE REUTILIZABLE: RECOMPENSA
// ======================================================

@Composable
private fun TarjetaRecompensaDatos(
    recompensa: RecompensaDominio
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        DatosClaro,
                        RoundedCornerShape(16.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = when (recompensa.id) {
                        1 -> "📓"
                        2 -> "🛍️"
                        3 -> "🍶"
                        else -> "🎁"
                    },
                    fontSize = 28.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = recompensa.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DatosTexto
                )

                Text(
                    text = "Registro #${recompensa.id} · ${recompensa.estado}",
                    fontSize = 12.sp,
                    color = DatosGris
                )

                Text(
                    text = "${recompensa.puntos} puntos",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DatosVerde
                )
            }
        }
    }
}