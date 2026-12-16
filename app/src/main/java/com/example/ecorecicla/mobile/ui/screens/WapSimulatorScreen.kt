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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecorecicla.mobile.R
import com.example.ecorecicla.mobile.data.wap.WmlCard
import com.example.ecorecicla.mobile.data.wap.WmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val WVerde = Color(0xFF166534)
private val WFondo = Color(0xFFF4F8F5)
private val WClaro = Color(0xFFE4F2E8)
private val WTexto = Color(0xFF172B21)

@Composable
fun WapSimulatorScreen(
    onBackClick: () -> Unit = {}
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var tarjetas by remember {
        mutableStateOf<List<WmlCard>>(emptyList())
    }

    var tarjetaActual by remember {
        mutableStateOf("")
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var resultadoPrueba by remember {
        mutableStateOf<String?>(null)
    }

    var transiciones by remember {
        mutableIntStateOf(0)
    }

    // Cargar el Deck una sola vez.
    LaunchedEffect(Unit) {

        try {

            val resultado = withContext(Dispatchers.IO) {

                WmlParser.auditarPayload(context)
                WmlParser.cargarDeck(context)
            }

            tarjetas = resultado

            tarjetaActual =
                resultado.firstOrNull()?.id.orEmpty()

            if (resultado.isEmpty()) {
                error = "El Deck no contiene tarjetas."
            }

        } catch (e: Exception) {

            error = e.message ?: "Error al cargar WML"

        } finally {

            cargando = false
        }
    }

    val card = tarjetas.find {
        it.id == tarjetaActual
    }

    val posicion = tarjetas.indexOfFirst {
        it.id == tarjetaActual
    } + 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WFondo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // Encabezado institucional.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onBackClick) {
                Text("←", color = WVerde, fontSize = 24.sp)
            }

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = "Simulador WAP",
                    color = WVerde,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "EcoRecicla · Laboratorio móvil",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Image(
                painter = painterResource(
                    R.drawable.logo_ecorecicla
                ),
                contentDescription = "Logo EcoRecicla",
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        // Presentacion del laboratorio.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = WVerde
            )
        ) {

            Column(Modifier.padding(22.dp)) {

                Text(
                    "TECNOLOGÍA MÓVIL LEGACY",
                    color = Color(0xFFBBF7D0),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Modo bajo ancho de banda",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Explora el modelo Deck & Cards mediante un micro-intérprete nativo WML.",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Indicadores de funcionamiento.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IndicadorWap(
                titulo = "Tarjetas cargadas",
                valor = tarjetas.size.toString(),
                modifier = Modifier.weight(1f)
            )

            IndicadorWap(
                titulo = "Transiciones",
                valor = transiciones.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        if (cargando) {

            CircularProgressIndicator(color = WVerde)

        } else if (error != null) {

            Text(
                text = error.orEmpty(),
                color = Color.Red
            )

        } else if (card != null) {

            // Simulacion de un dispositivo movil compacto.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF183B26)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "ECORECICLA WAP 1.x",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(14.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFEAF5D9)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                "CARD $posicion / ${tarjetas.size}",
                                color = WVerde,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "♻",
                                color = WVerde,
                                fontSize = 42.sp
                            )

                            Text(
                                text = card.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = WTexto,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = card.body,
                                fontSize = 15.sp,
                                color = WTexto,
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp
                            )

                            Spacer(Modifier.height(22.dp))

                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WVerde
                                ),
                                onClick = {

                                    val destino = tarjetas.find {
                                        it.id == card.nextCardId
                                    }

                                    if (destino != null) {

                                        WmlParser.registrarTransicion(
                                            card.id,
                                            destino.id
                                        )

                                        tarjetaActual = destino.id
                                        transiciones++

                                    } else {

                                        error = "Destino WML no encontrado."
                                    }
                                }
                            ) {

                                Text(card.actionLabel)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Navegación local · Sin HTTP",
                        color = Color(0xFFBBF7D0),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        XhtmlPreview()

        Spacer(Modifier.height(20.dp))

        // Informacion tecnica y auditoria.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(Modifier.padding(18.dp)) {

                Text(
                    "Auditoría técnica",
                    color = WVerde,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Analizador: XmlPullParser",
                    color = WTexto
                )

                Text(
                    "Modelo: Deck & Cards",
                    color = WTexto
                )

                Text(
                    "Origen: assets locales",
                    color = WTexto
                )

                Text(
                    "Logcat: TALLER_WAP",
                    color = WVerde,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {

                        scope.launch {

                            try {

                                val detectado = withContext(
                                    Dispatchers.IO
                                ) {
                                    WmlParser.probarErrorSintactico(
                                        context
                                    )
                                }

                                resultadoPrueba = if (detectado) {
                                    "Prueba superada: error XML detectado correctamente."
                                } else {
                                    "No se detectó el error esperado."
                                }

                            } catch (e: Exception) {

                                resultadoPrueba = e.message
                            }
                        }
                    }
                ) {

                    Text(
                        "Probar error sintáctico",
                        color = WVerde
                    )
                }

                resultadoPrueba?.let {

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = it,
                        color = WTexto,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Simulación académica. No modifica los puntos ni los reciclajes reales.",
            color = Color.Gray,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun IndicadorWap(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = WClaro
        )
    ) {

        Column(Modifier.padding(16.dp)) {

            Text(
                titulo,
                color = WTexto,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                valor,
                color = WVerde,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}