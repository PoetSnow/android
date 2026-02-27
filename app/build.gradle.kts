plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.nxunai.aipulsedevice"
    compileSdk {
        version = release(36)
    }
    lint {
        abortOnError = false
    }

    defaultConfig {
        applicationId = "com.nxunai.aipulsedevice"
        minSdk = 24
        targetSdk = 30
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../platform.keystore")  // 如果 keystore 在项目根目录
            // 或者使用: storeFile = file("platform.keystore")  // 如果 keystore 在 app 目录
            storePassword = "gzpeite"
            keyAlias = "platform"
            keyPassword = "gzpeite"
        }
        getByName("debug") {
            // 配置已存在的 debug SigningConfig
            storeFile = file("../platform.keystore")  // 如果 keystore 在项目根目录
            // 或者使用: storeFile = file("platform.keystore")  // 如果 keystore 在 app 目录
            storePassword = "gzpeite"
            keyAlias = "platform"
            keyPassword = "gzpeite"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// 强制覆盖依赖库的 minSdk 要求，确保支持 Android 7 (API 25)
configurations.all {
    resolutionStrategy {
        force("androidx.core:core-ktx:1.9.0")
    }
}

dependencies {
    // AppCompat for AppCompatActivity
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    
    // Navigation
    implementation(libs.androidx.navigation.compose)
    
    // Material Icons
    implementation("androidx.compose.material:material-icons-extended")
    
    // Network
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)
    
    // DataStore
    implementation(libs.androidx.datastore.preferences)
    
    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    
    // USB Serial
    implementation("com.github.mik3y:usb-serial-for-android:v3.7.0")
    
    // UVCAndroid - USB 摄像头库（使用本地 libuvccamera 模块）
    implementation(project(":libuvccamera"))
    
    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Telephoto - 图片查看器库，支持缩放和 Pager (Coil 2.x)
    implementation("me.saket.telephoto:zoomable-image-coil:0.18.0")
    
    // Glide for GIF loading (better GIF support)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    
    // QR Code generation
    implementation("com.google.zxing:core:3.5.2")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    
    // Media3 ExoPlayer for video playback
    val media3Version = "1.2.1"
    implementation("androidx.media3:media3-exoplayer:$media3Version")
    implementation("androidx.media3:media3-ui:$media3Version")
    implementation("androidx.media3:media3-common:$media3Version")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}