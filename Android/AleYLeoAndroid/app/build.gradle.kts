plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val apiUrl = providers.gradleProperty("aleyleo.apiUrl").orElse("http://127.0.0.1:8080/api/").get()
val signingStore = providers.environmentVariable("ALEYLEO_KEYSTORE").orNull
require(apiUrl.matches(Regex("https://[^\\s\"]+/|http://127\\.0\\.0\\.1:8080/api/"))) {
    "Indica una URL HTTPS terminada en / o usa el laboratorio por ADB"
}

android {
    namespace = "cl.aleyleo.app"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "cl.aleyleo.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    if (signingStore != null) {
        signingConfigs {
            create("entrega") {
                storeFile = file(signingStore)
                storePassword = providers.environmentVariable("ALEYLEO_STORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ALEYLEO_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ALEYLEO_KEY_PASSWORD").get()
            }
        }
        buildTypes.named("release") {
            signingConfig = signingConfigs.getByName("entrega")
        }
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.navigation:navigation-compose:2.9.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.room:room-runtime:2.8.3")
    implementation("androidx.room:room-ktx:2.8.3")
    ksp("androidx.room:room-compiler:2.8.3")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    testImplementation("junit:junit:4.13.2")
}
