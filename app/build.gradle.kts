plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.pullnotify.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.pullnotify.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.datastore:datastore-preferences:1.1.1")
}
// Build audit refresh: rebuild the current default-branch source for APK verification.


// Optional stable CI debug signing. Keep a unique signing key for this app.
val persistentDebugStoreFile = System.getenv("ANDROID_KEYSTORE_PATH")
val persistentDebugStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val persistentDebugKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val persistentDebugKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
val hasPersistentDebugSigning = !persistentDebugStoreFile.isNullOrBlank() &&
    !persistentDebugStorePassword.isNullOrBlank() &&
    !persistentDebugKeyAlias.isNullOrBlank() &&
    !persistentDebugKeyPassword.isNullOrBlank() &&
    file(persistentDebugStoreFile!!).isFile

android {
    if (hasPersistentDebugSigning) {
        signingConfigs.create("persistentDebug") {
            storeFile = file(persistentDebugStoreFile!!)
            storePassword = persistentDebugStorePassword
            keyAlias = persistentDebugKeyAlias
            keyPassword = persistentDebugKeyPassword
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("persistentDebug")
    }
}
