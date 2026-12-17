plugins {
    id("com.android.application")
}

android {
    namespace = "com.wordcard.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.wordcard.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 33
        versionName = "2.13"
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
}
