plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.jazzdev.myapplication"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.jazzdev.myapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        resources {
            // Ini kunci agar tidak error duplicate saat running
            pickFirsts += "lib/*/libfilament-jni.so"
            pickFirsts += "lib/*/libbackend-test.so"
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

configurations.all {
    exclude(group = "com.google.ar.sceneform", module = "sceneform-base")
    exclude(group = "com.google.ar.sceneform", module = "core")
    exclude(group = "com.google.ar.sceneform", module = "rendering")
}
dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.core)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("io.github.sceneview:arsceneview:0.10.0"){
        // Memastikan tidak ada sisa-sisa sceneform lama yang ikut terbawa
        exclude(group = "com.google.ar.sceneform")
    }

}