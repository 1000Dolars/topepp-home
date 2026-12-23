plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.topepp.app"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        // No se puede cambiar una vez publicada en Google Play.
        applicationId = "com.topepp.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        release {
            // R8: reduce y optimiza el código en la versión final.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // DELICADO: clave de pruebas, solo para medir en un teléfono propio.
            // Antes de publicar hay que firmar con una clave privada de TopEpp.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":compartido"))
    implementation(libs.androidx.activity.compose)
}
