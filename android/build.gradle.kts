plugins {
    alias(libs.plugins.android.application) apply false
    // Fija Kotlin 2.5.0: sin esto AGP usaría su Kotlin interno.
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
