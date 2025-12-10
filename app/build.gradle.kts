plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "1.9.23-1.0.20"
}

android {
    namespace = "com.example.examu3"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.examu3"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // ----------------------------------------------------
    // NUEVAS DEPENDENCIAS PARA RICK & MORTY APP (Room, Retrofit, Coroutines)
    // ----------------------------------------------------

    // 1. CORRUTINAS
    // Para operaciones asíncronas
    val coroutinesVersion = "1.8.0"
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutinesVersion")

    // 2. RETROFIT (API)
    // Para el consumo de la API de Rick and Morty
    val retrofitVersion = "2.9.0"
    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-gson:$retrofitVersion") // Conversor JSON (Gson)

    // Logging (Opcional, pero muy útil para ver las peticiones en el logcat)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // 3. ROOM (Base de Datos Local - Offline)
    // Para la funcionalidad de Favoritos (sin conexión)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion") // Soporte para Coroutines (Flow/suspend)

    // Compilador de Room (IMPORTANTE: Usamos KSP)
    ksp("androidx.room:room-compiler:$roomVersion")

    // 4. JETPACK & COMPOSE EXTRAS
    // Para el ViewModel en Compose (Necesario para la arquitectura MVVM)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Para la navegación entre pantallas (Loading -> Buscador -> Detalles)
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // 5. IMÁGENES (COIL)
    // Para cargar imágenes desde URLs (Retrofit) en Compose
    implementation("io.coil-kt:coil-compose:2.6.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}