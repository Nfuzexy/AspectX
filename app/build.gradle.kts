plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
// Release signing comes only from the environment. No key or password is stored in the repository.
val keystorePath = System.getenv("ASPECTX_KEYSTORE")?.takeIf { it.isNotBlank() }
android {
    namespace = "com.aspectx"
    compileSdk = 34
    defaultConfig { applicationId = "com.aspectx"; minSdk = 30; targetSdk = 34; versionCode = 10; versionName = "0.5.4" }
    if (keystorePath != null) {
        signingConfigs.create("release") {
            storeFile = file(keystorePath)
            storePassword = System.getenv("ASPECTX_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("ASPECTX_KEY_ALIAS")
            keyPassword = System.getenv("ASPECTX_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false // Shizuku services are loaded by class name
            signingConfig = signingConfigs.findByName("release")
        }
    }
    buildFeatures { compose = true; buildConfig = true; aidl = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("androidx.core:core-ktx:1.13.1")
    testImplementation("junit:junit:4.13.2")
}
