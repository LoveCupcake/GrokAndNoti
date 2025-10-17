import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // REMOVED: No kapt or ksp needed!
}

android {
    namespace = "com.example.twitter"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.twitter"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true

        // Enable multidex for API 24
        multiDexEnabled = true

        // Load API keys from local.properties with error handling
        val localProperties = Properties()
        val localPropertiesFile = project.rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localProperties.load(localPropertiesFile.reader())
        } else {
            logger.warn("local.properties file not found. BuildConfig fields will be empty.")
        }
        buildConfigField("String", "X_BEARER_TOKEN", "\"${localProperties.getProperty("X_BEARER_TOKEN", "")}\"")
        buildConfigField("String", "GROK_API_KEY", "\"${localProperties.getProperty("GROK_API_KEY", "")}\"")
        buildConfigField("String", "X_API_KEY", "\"${localProperties.getProperty("X_API_KEY", "")}\"")
        buildConfigField("String", "X_API_SECRET", "\"${localProperties.getProperty("X_API_SECRET", "")}\"")
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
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
        isCoreLibraryDesugaringEnabled = true  // Enable desugaring for Java 8+ features
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    // Fix duplicate class issues
    packagingOptions {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Desugaring - MUST be first
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // AndroidX - Stable versions
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.activity:activity:1.8.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Networking - Proven stable versions
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("com.google.code.gson:gson:2.10.1")

    // OAuth
    implementation("com.github.scribejava:scribejava-apis:8.3.3")

    // OpenAI/Grok - Stable proven versions
    implementation("com.aallam.openai:openai-client:3.8.1")
    implementation("io.ktor:ktor-client-android:2.3.7")

    // Kotlin Coroutines - Stable versions
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // UI - Glide with KSP (modern annotation processing)
    implementation("com.github.bumptech.glide:glide:4.15.1")
    implementation("com.github.bumptech.glide:ksp:4.15.1")
}

// Add this at the bottom to resolve conflicts
configurations.all {
    resolutionStrategy {
        force("com.github.bumptech.glide:annotations:4.15.1")
        force("com.github.bumptech.glide:compiler:4.15.1")
    }
}