package com.example.ecorecicla.mobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecorecicla.mobile.R
import com.example.ecorecicla.mobile.viewmodel.RegisterViewModel

// ======================================================
// PROYECTO: ECORECICLA MOBILE
// ARCHIVO: RegisterScreen.kt
// ARQUITECTURA: MVVM
// PATRÓN DE COMPORTAMIENTO: OBSERVER
// RESPONSABILIDAD: Interfaz gráfica de registro.
// IDENTIDAD VISUAL: Logo oficial de EcoRecicla.
// ======================================================

@Composable
fun RegisterScreen(
    onLoginClick: () -> Unit = {},
    registerViewModel: RegisterViewModel = viewModel()
) {

    // ==================================================
    // PATRÓN OBSERVER
    // ==================================================

    // Observa los cambios del estado del ViewModel.
    // Compose actualiza automáticamente la interfaz.

    val uiState by registerViewModel.uiState.collectAsState()

    // ==================================================
    // IDENTIDAD VISUAL
    // ==================================================

    val verde = MaterialTheme.colorScheme.primary
    val fondo = MaterialTheme.colorScheme.background
    val textoOscuro = MaterialTheme.colorScheme.onSurface
    val textoSecundario = MaterialTheme.colorScheme.onSurfaceVariant

    // ==================================================
    // COLORES DE LOS CAMPOS
    // ==================================================

    val coloresCampos = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = verde,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = verde,
        cursorColor = verde
    )

    // ==================================================
    // CONTENEDOR PRINCIPAL
    // ==================================================

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 24.dp
            ),

        horizontalAlignment = Alignment.CenterHorizontally

    ) {

        // ==============================================
        // LOGOTIPO OFICIAL
        // ==============================================

        LogoRegistroEcoRecicla()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "EcoRecicla",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = verde
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Recicla · Gana · Transforma",
            style = MaterialTheme.typography.bodyMedium,
            color = textoSecundario
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ==============================================
        // TARJETA DE REGISTRO
        // ==============================================

        Card(

            modifier = Modifier.fillMaxWidth(),

            shape = MaterialTheme.shapes.large,

            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )

        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "Crea tu cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = textoOscuro
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Únete a nuestra comunidad y comienza a transformar el planeta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textoSecundario
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ======================================
                // CAMPO: NOMBRE COMPLETO
                // ======================================

                OutlinedTextField(

                    value = uiState.nombre,

                    onValueChange =
                        registerViewModel::onNombreChange,

                    label = {
                        Text("Nombre completo")
                    },

                    placeholder = {
                        Text("Ingresa tu nombre")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !uiState.isLoading,

                    isError = uiState.errorNombre != null,

                    shape = MaterialTheme.shapes.medium,

                    colors = coloresCampos,

                    supportingText =
                        if (uiState.errorNombre != null) {
                            {
                                Text(
                                    uiState.errorNombre.orEmpty()
                                )
                            }
                        } else null
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ======================================
                // CAMPO: CORREO ELECTRÓNICO
                // ======================================

                OutlinedTextField(

                    value = uiState.correo,

                    onValueChange =
                        registerViewModel::onCorreoChange,

                    label = {
                        Text("Correo electrónico")
                    },

                    placeholder = {
                        Text("Ingresa tu correo")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !uiState.isLoading,

                    isError = uiState.errorCorreo != null,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),

                    shape = MaterialTheme.shapes.medium,

                    colors = coloresCampos,

                    supportingText =
                        if (uiState.errorCorreo != null) {
                            {
                                Text(
                                    uiState.errorCorreo.orEmpty()
                                )
                            }
                        } else null
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ======================================
                // CAMPO: CONTRASEÑA
                // ======================================

                OutlinedTextField(

                    value = uiState.password,

                    onValueChange =
                        registerViewModel::onPasswordChange,

                    label = {
                        Text("Contraseña")
                    },

                    placeholder = {
                        Text("Crea una contraseña")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !uiState.isLoading,

                    isError = uiState.errorPassword != null,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),

                    shape = MaterialTheme.shapes.medium,

                    colors = coloresCampos,

                    // Visibilidad controlada por el ViewModel.

                    visualTransformation =
                        if (uiState.passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },

                    trailingIcon = {

                        TextButton(

                            onClick =
                                registerViewModel::togglePasswordVisibility,

                            enabled = !uiState.isLoading

                        ) {

                            Text(

                                text = if (uiState.passwordVisible)
                                    "Ocultar"
                                else
                                    "Ver",

                                color = verde,

                                fontSize = 12.sp
                            )
                        }
                    },

                    supportingText =
                        if (uiState.errorPassword != null) {
                            {
                                Text(
                                    uiState.errorPassword.orEmpty()
                                )
                            }
                        } else null
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ======================================
                // CAMPO: CONFIRMAR CONTRASEÑA
                // ======================================

                OutlinedTextField(

                    value = uiState.confirmarPassword,

                    onValueChange =
                        registerViewModel::onConfirmarPasswordChange,

                    label = {
                        Text("Confirmar contraseña")
                    },

                    placeholder = {
                        Text("Repite tu contraseña")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !uiState.isLoading,

                    isError =
                        uiState.errorConfirmacion != null,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),

                    shape = MaterialTheme.shapes.medium,

                    colors = coloresCampos,

                    visualTransformation =
                        if (uiState.confirmarVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },

                    trailingIcon = {

                        TextButton(

                            onClick =
                                registerViewModel::toggleConfirmarVisibility,

                            enabled = !uiState.isLoading

                        ) {

                            Text(

                                text = if (uiState.confirmarVisible)
                                    "Ocultar"
                                else
                                    "Ver",

                                color = verde,

                                fontSize = 12.sp
                            )
                        }
                    },

                    supportingText =
                        if (uiState.errorConfirmacion != null) {
                            {
                                Text(
                                    uiState.errorConfirmacion.orEmpty()
                                )
                            }
                        } else null
                )

                Spacer(modifier = Modifier.height(22.dp))

                // ======================================
                // BOTÓN: CREAR CUENTA
                // ======================================

                Button(

                    // La validación y el registro se realizan
                    // desde el ViewModel y la capa de datos.

                    onClick = registerViewModel::register,

                    enabled = !uiState.isLoading,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    shape = MaterialTheme.shapes.medium,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = verde,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )

                ) {

                    // Indicador durante el registro.

                    if (uiState.isLoading) {

                        CircularProgressIndicator(

                            modifier = Modifier.size(22.dp),

                            color = MaterialTheme.colorScheme.onPrimary,

                            strokeWidth = 2.dp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text("Creando cuenta...")

                    } else {

                        Text(
                            text = "Crear cuenta",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ======================================
                // MENSAJE INFORMATIVO
                // ======================================

                uiState.mensaje?.let { mensaje ->

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(

                        text = mensaje,

                        color = if (uiState.isRegistered) {
                            verde
                        } else {
                            MaterialTheme.colorScheme.error
                        },

                        style = MaterialTheme.typography.bodySmall,

                        textAlign = TextAlign.Center,

                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ======================================
                // REGRESAR AL INICIO DE SESIÓN
                // ======================================

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.Center,

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(
                        text = "¿Ya tienes cuenta?",
                        style = MaterialTheme.typography.bodySmall,
                        color = textoSecundario
                    )

                    TextButton(

                        onClick = {

                            // Limpia los datos del registro
                            // antes de regresar al login.

                            registerViewModel.clearState()

                            onLoginClick()
                        },

                        enabled = !uiState.isLoading

                    ) {

                        Text(
                            text = "Inicia sesión",
                            color = verde,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ==============================================
        // PIE DE PÁGINA
        // ==============================================

        Text(
            text = "Cada acción cuenta para un futuro sostenible.",
            style = MaterialTheme.typography.bodySmall,
            color = textoSecundario,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "EcoRecicla Mobile · V1.0",
            style = MaterialTheme.typography.labelSmall,
            color = textoSecundario
        )
    }
}

// ======================================================
// COMPONENTE: LOGO OFICIAL DE ECORECICLA
// RESPONSABILIDAD: Identidad visual del registro.
// RECURSO: res/drawable/logo_ecorecicla.png
// DISPONIBILIDAD: Local, sin conexión a Internet.
// ======================================================

@Composable
private fun LogoRegistroEcoRecicla() {

    Box(

        modifier = Modifier
            .size(138.dp)
            .background(

                color = MaterialTheme.colorScheme.primary.copy(
                    alpha = 0.08f
                ),

                shape = RoundedCornerShape(36.dp)
            ),

        contentAlignment = Alignment.Center

    ) {

        // Contenedor principal con bordes y elevación.

        Surface(

            modifier = Modifier.size(110.dp),

            shape = RoundedCornerShape(28.dp),

            color = Color.White,

            shadowElevation = 8.dp

        ) {

            // Imagen oficial almacenada en drawable.

            Image(

                painter = painterResource(
                    id = R.drawable.logo_ecorecicla
                ),

                contentDescription =
                    "Logo oficial de EcoRecicla",

                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(
                        RoundedCornerShape(24.dp)
                    ),

                contentScale = ContentScale.Fit
            )
        }
    }
}