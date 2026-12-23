import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.topepp.app.compartido"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26
        // La misma versión de Java que :app; si no, tomaría la del equipo que compila.
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
        // Mete el catálogo, las fuentes y las imágenes en la app: sin esto compila, pero falla al abrirla.
        androidResources.enable = true
        // Pruebas en el ordenador, sin teléfono: :compartido:testAndroidHostTest
        withHostTest {}
    }
    // Solo simulador: para un iPhone de verdad hace falta añadir iosArm64 y una cuenta de Apple.
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "Compartido"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.resources)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
            implementation(libs.navigationevent.compose)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
        }
        // Coil descarga las fotos con Ktor, y Ktor con lo propio de cada sistema.
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.activity.compose)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

compose.resources {
    packageOfResClass = "com.topepp.app.recursos"
}

// Las pruebas leen el catálogo real, para detectar datos que la app no entienda.
val catalogo = layout.projectDirectory.dir("src/commonMain/composeResources/files")

tasks.withType<Test>().configureEach {
    systemProperty("catalogo", catalogo.asFile.path)
    inputs.dir(catalogo)
}
tasks.withType<KotlinNativeSimulatorTest>().configureEach {
    // El simulador quita el prefijo SIMCTL_CHILD_: la prueba lee CATALOGO.
    environment("SIMCTL_CHILD_CATALOGO", catalogo.asFile.path)
    inputs.dir(catalogo)
}
