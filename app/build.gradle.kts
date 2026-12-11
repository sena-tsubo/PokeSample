plugins {
    alias(libs.plugins.android.application)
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
    //【第2章 準備】手順１--- ViewBinding を有効にする -----
    // ★意図: XML の部品を findViewById で1個ずつ探す代わりに、
    //   レイアウトごとに「部品の一覧表(Binding クラス)」を自動で作ってもらう。現場の標準のやり方。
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
    //【第2章 準備】手順１--- ライブラリを libs.versions.toml でまとめて管理する -----
    // ★意図: バージョン番号を1か所(gradle/libs.versions.toml)に集めておくと、
    //   更新するときにそこだけ直せばよい。現場ではこの書き方が標準。
    // 1. 音声再生（ExoPlayer）
    implementation(libs.androidx.media3.exoplayer)
    // 2. コルーチン（非同期処理）
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // 3. API通信（OkHttp）
    implementation(libs.okhttp)
    // 4. JSON変換（Gson）
    implementation(libs.gson)
    // 5. 画像表示（Coil 3）
    // ★意図: Coil 3 は「画像を読み込む本体」と「インターネットから取ってくる係」が別々の部品。
    //   coil-network-okhttp を入れ忘れると、URL の画像がエラーも出さずに表示されない。
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)
    // 6. 一覧表示（RecyclerView）… 第2章で使う
    implementation(libs.androidx.recyclerview)
}