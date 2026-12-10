buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    //【Room】手順１--- KSP を使えるように登録する(ここでは登録だけ。実際に使うのは app のほう) -----
    alias(libs.plugins.ksp) apply false
}
