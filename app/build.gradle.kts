plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.gif2sticker.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.ugra.audiolab"
        minSdk = 33
        ndk { abiFilters += "arm64-v8a" }
        targetSdk = 34
        versionCode = 1
        versionName = "1.0-audio-lab"
    }
    packaging { jniLibs { useLegacyPackaging = true; keepDebugSymbols += "**/libgifffmpeg.so" } }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.11.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("io.github.kyant0:backdrop:1.0.6")
    implementation("io.github.kyant0:shapes:1.2.0")
}
