plugins {
    alias(libs.plugins.android.application) apply false
    // Fija la versión de Kotlin que usa AGP para que coincida con el plugin de Compose.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
