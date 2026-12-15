plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {

    // Identificador de EcoRecicla Mobile.
    namespace = "com.example.ecorecicla.mobile"

    compileSdk {
        version = release(37)
    }

    defaultConfig {

        applicationId = "com.example.ecorecicla.mobile"

        // Compatibilidad con Android 8.0 en adelante.
        minSdk = 26
        targetSdk = 37

        // Version corregida del aplicativo.
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            // Desactivar la minificacion de codigo.
            isMinifyEnabled = false

            // Desactivar la eliminacion de recursos.
            isShrinkResources = false

            // Desactivar la optimizacion que posiblemente
            // provoca el IllegalAccessError en Android.
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Habilitar Jetpack Compose.
    buildFeatures {
        compose = true
    }
}

dependencies {

    // Componentes principales de Android.
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Jetpack Compose y Material Design 3.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Iconos para las interfaces.
    implementation(libs.androidx.material.icons.extended)

    // Navegacion entre pantallas.
    implementation(libs.androidx.navigation.compose)

    // Gestion de estados y ciclo de vida.
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Comunicacion con el backend Flask.
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Persistencia local.
    implementation(libs.androidx.datastore.preferences)

    // Carga de imagenes de recompensas.
    implementation(libs.coil.compose)

    // Operaciones asincronas.
    implementation(libs.kotlinx.coroutines.android)

    // Pruebas unitarias.
    testImplementation(libs.junit)

    // Pruebas instrumentadas.
    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Herramientas de desarrollo.
    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}