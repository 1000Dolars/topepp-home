import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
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
        // Pruebas en el ordenador, sin teléfono: :compartido:testAndroidHostTest
        withHostTest {}
    }
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// Las pruebas leen el catálogo real, para detectar datos que la app no entienda.
val catalogo = rootProject.layout.projectDirectory.dir("app/src/main/assets")

tasks.withType<Test>().configureEach {
    systemProperty("catalogo", catalogo.asFile.path)
    inputs.dir(catalogo)
}
tasks.withType<KotlinNativeSimulatorTest>().configureEach {
    // El simulador quita el prefijo SIMCTL_CHILD_: la prueba lee CATALOGO.
    environment("SIMCTL_CHILD_CATALOGO", catalogo.asFile.path)
    inputs.dir(catalogo)
}
