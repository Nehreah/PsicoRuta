import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.kotlin.serialization)
}

// Las compilaciones de prueba funcionan incluso antes de publicar el mapa en Pages.
val prepararMapaDebug by tasks.registering(Sync::class) {
    from(rootProject.file("docs/mapa")) { include("melendez-v1.mbtiles") }
    into(layout.buildDirectory.dir("generated/mapaDebug"))
}

android {
    sourceSets.getByName("debug").assets.srcDir(layout.buildDirectory.dir("generated/mapaDebug").get().asFile)
    namespace = "com.renea.psicologiauv"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.renea.psicologiauv"
        minSdk = 24
        targetSdk = 37
        versionCode = 12
        versionName = "Brisa"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ARM para teléfonos y tablets. Las x86/x86_64 quedan solo para pruebas en emulador.
    // Opcional: -PpsicoRutaAbi=arm64-v8a,armeabi-v7a (release nunca incluye x86).
    val abisArm = listOf("arm64-v8a", "armeabi-v7a")
    val abisTodas = abisArm + listOf("x86_64", "x86")
    val abisSolicitadas = providers.gradleProperty("psicoRutaAbi").orNull
        ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
    require(abisSolicitadas == null || (abisSolicitadas.isNotEmpty() && abisSolicitadas.all { it in abisTodas })) {
        "Arquitectura Android no admitida: ${abisSolicitadas?.joinToString(",")}"
    }


    // ------------------------------------------------------------------
    // FIRMA DE RELEASE
    // Las credenciales NO van en el repositorio: se leen de
    // `keystore.properties` (en la raíz, ignorado por git). Ver
    // `keystore.properties.example` y `PUBLICAR_EN_PLAY.md`.
    // ------------------------------------------------------------------
    val keystorePropertiesFile = rootProject.file("keystore.properties")
    val keystoreProperties = Properties()
    val tieneKeystore = keystorePropertiesFile.exists()
    if (tieneKeystore) {
        FileInputStream(keystorePropertiesFile).use { keystoreProperties.load(it) }
    }

    signingConfigs {
        if (tieneKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    // Google Play entrega el idioma del dispositivo sin dividirlo en
    // paquetes aparte, evitando problemas si el usuario cambia de idioma.
    bundle {
        language {
            enableSplit = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // La compilación final siempre es ARM: nunca incluye emuladores x86.
            ndk {
                abiFilters.addAll(
                    abisSolicitadas
                        ?.filter { it in abisArm }
                        ?.takeIf { it.isNotEmpty() }
                        ?: abisArm
                )
            }
            if (tieneKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            if (providers.gradleProperty("pruebaMapa").orNull == "true") {
                applicationIdSuffix = ".pruebamapa"
                versionNameSuffix = "-mapa"
            }
            isMinifyEnabled = false
            // Las pruebas sí pueden usar emuladores x86/x86_64.
            ndk {
                abiFilters.addAll(abisSolicitadas ?: abisTodas)
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(fileTree("libs") { include("tesseract4android-4.9.0.aar") })
    implementation(project(":core:academico"))
    implementation(project(":core:diseno"))
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.pdfbox.android)
    implementation(libs.play.app.update)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

tasks.matching { it.name == "mergeDebugAssets" || it.name.contains("lint", ignoreCase = true) }.configureEach {
    dependsOn(prepararMapaDebug)
}
