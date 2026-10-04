plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.example.drivingcompanion"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.drivingcompanion"
        minSdk = 26
        targetSdk = 37
        versionCode = 11
        versionName = "0.1.10-prototype"
        testInstrumentationRunner = "com.example.drivingcompanion.SpectrumButtonProbe"
    }
    flavorDimensions += "source"
    productFlavors {
        create("demo") {
            dimension = "source"
            applicationIdSuffix = ".demo"
            buildConfigField("boolean", "DEMO_MODE", "true")
        }
        create("real") {
            dimension = "source"
            buildConfigField("boolean", "DEMO_MODE", "false")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
}
