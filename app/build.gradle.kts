// AGP 9 trae Kotlin integrado: no se aplica org.jetbrains.kotlin.android.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "io.github.thiagotaboada.stopwasting"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "io.github.thiagotaboada.stopwasting"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        // Se instala junto a la app normal, con sus propios datos: para probar el primer uso sin borrar nada.
        create("preview") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".preview"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // Sin los demás idiomas de las librerías, un teléfono en francés y español usa el español.
        localeFilters += listOf("en", "es", "pt", "pt-rBR", "pt-rPT")
    }

    buildFeatures {
        compose = true
    }
}

ksp {
    // Room guarda aquí el esquema de cada versión de la base de datos, para escribir migraciones.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
}
