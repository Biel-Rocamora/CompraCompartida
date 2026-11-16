plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val hasFirebaseConfiguration = file("google-services.json").isFile
if (hasFirebaseConfiguration) {
    apply(plugin = "com.google.gms.google-services")
}

tasks.matching { it.name.startsWith("processEmulator") && it.name.endsWith("GoogleServices") }.configureEach {
    enabled = false
}

android {
    namespace = "cat.bielmatias.compracompartida"
    compileSdk = 37
    defaultConfig {
        applicationId = "cat.bielmatias.compracompartida"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }
    flavorDimensions += "backend"
    productFlavors {
        create("live") {
            dimension = "backend"
            buildConfigField("boolean", "USE_EMULATORS", "false")
        }
        create("emulator") {
            dimension = "backend"
            applicationIdSuffix = ".emulator"
            versionNameSuffix = "-emulator"
            buildConfigField("boolean", "USE_EMULATORS", "true")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    beforeVariants(selector().withFlavor("backend" to "emulator").withBuildType("release")) {
        it.enable = false
    }
}

tasks.matching { it.name.startsWith("preLive") && it.name.endsWith("Build") }.configureEach {
    doFirst {
        check(hasFirebaseConfiguration) {
            "Falta app/google-services.json. Segueix docs/PASSOS_PENDENTS_BIEL.md o selecciona emulatorDebug."
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.preview)
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.tasks)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    debugImplementation(libs.androidx.compose.tooling)
    testImplementation(libs.junit)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
}

