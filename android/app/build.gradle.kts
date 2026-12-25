plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "id.ac.umy.umyfind"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.ac.umy.umyfind"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // Address of the backend API.
        // 10.0.2.2 is the computer running the emulator.
        // On a real phone, change it to your laptop's Wi-Fi IP (for example http://192.168.1.10:3000/api/)
        // and add that IP to src/debug/res/xml/network_security_config.xml.
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:3000/api/\"")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose (Guideline D.10)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // Navigation Compose (D.3)
    implementation(libs.androidx.navigation.compose)

    // Token storage (AUTH-6). No Room (D.8).
    implementation(libs.androidx.datastore.preferences)

    // REST API + JSON with kotlinx.serialization (D.7, SRS 4.3)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp.logging)

    // Loads report photos from the API (REP-6, REP-7)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    debugImplementation(libs.androidx.ui.tooling)
}
