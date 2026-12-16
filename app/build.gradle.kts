plugins {
    id("com.android.application")
}
android {
    namespace = "com.example.sensordemesa"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.sensordemesa"
        minSdk = 23
        targetSdk = 31
        versionCode = 4
        versionName = "4.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        // Esta práctica solicita Android 12 como objetivo y se entrega por GitHub.
        // La comprobación de la política de publicación de Play no aplica aquí.
        disable += "ExpiredTargetSdkVersion"
    }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    testImplementation("junit:junit:4.13.2")
}
