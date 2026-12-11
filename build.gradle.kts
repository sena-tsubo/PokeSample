// Top-level build file where you can add configuration options common to all sub-projects/modules.

//【第2章 準備】手順１--- Kotlin のバージョンを指定する -----
// ★意図: AGP 9.5 に内蔵された Kotlin は 2.2 系で、新しいライブラリ(Coil 3.6 など)は Kotlin 2.4 で作られている。
//   古い Kotlin では新しいライブラリを読めず、ビルドエラーになる。
//   そこで「この版の Kotlin を使って」と、ここで1か所だけ指定する(公式の手順)。
//   AGP 9.6 からは標準で 2.4 系になるので、AGP を上げたらこの指定は消してよい。
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
