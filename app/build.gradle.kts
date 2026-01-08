plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.heima.headlines"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.heima.headlines"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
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
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.okhttp3.okhttp)
    implementation(libs.gson)
    implementation(libs.eddsa)

    implementation (libs.glide)

    // 网络请求核心库
    implementation (libs.retrofit)
    implementation (libs.converter.gson) // Gson解析
    implementation (libs.logging.interceptor) // 网络日志

    // Room (SQLite 封装，替代原生 SQLite)
    implementation(libs.androidx.room.runtime)

    // 协程
    implementation (libs.kotlinx.coroutines.android)

    implementation (libs.circleimageview) // 检查最新版本

    implementation(libs.flexbox)


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}