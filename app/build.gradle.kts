plugins {
    alias(libs.plugins.android.application)
    //【Room】手順１--- KSP を使う -----
    // ★意図: KSP は、ビルドのときに @Dao や @Database を読んで、中身のコードを自動で作る道具。
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.pokesample"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.pokesample"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.okhttp)
    implementation(libs.gson)
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.recyclerview)
    //【Room】手順１--- Room を入れる -----
    // ★意図: room-runtime … Room の本体 / room-ktx … suspend や Flow で使えるようにする部品
    //   room-compiler … DAO などの中身を自動で作る部品。アプリには入らず、ビルドのときだけ使うので ksp(...) で書く
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
