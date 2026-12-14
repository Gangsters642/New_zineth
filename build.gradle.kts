// Top-level build file. Plugin versions live in gradle/libs.versions.toml;
// the app module applies them in app/build.gradle.kts.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
