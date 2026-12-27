import groovy.json.JsonSlurper

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// metadata.json is the single source of truth for the app version.
val metadata = JsonSlurper().parse(rootProject.file("metadata.json")) as Map<*, *>
val appVersionName = metadata["version"] as? String
    ?: error("metadata.json must contain a string version")
val versionParts = appVersionName.split(".")
require(versionParts.size == 3 && versionParts.all { it.matches(Regex("\\d+")) }) {
    "metadata.json version must use MAJOR.MINOR.PATCH"
}
val appVersionCode = versionParts[0].toInt() * 10000 +
    versionParts[1].toInt() * 100 + versionParts[2].toInt()

fun env(name: String): String? =
    providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }

android {
    namespace = "com.mahfuz0712.calculator"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mahfuz0712.calculator"
        minSdk = 26
        targetSdk = 34
        versionName = appVersionName
        versionCode = appVersionCode
    }

    val releaseStore = env("CALCULATOR_KEYSTORE_FILE")
    signingConfigs {
        if (releaseStore != null) {
            create("release") {
                storeFile = file(releaseStore)
                storePassword = env("CALCULATOR_KEYSTORE_PASSWORD")
                keyAlias = env("CALCULATOR_KEY_ALIAS")
                keyPassword = env("CALCULATOR_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // If no release keystore is supplied for an explicitly allowed unsigned build,
            // Gradle creates an unsigned APK. Normal automated releases require signing.
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
}
