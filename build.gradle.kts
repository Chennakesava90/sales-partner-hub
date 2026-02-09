// Top-level build file

buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Firebase / Google Services plugin
        classpath("com.google.gms:google-services:4.4.1")
    }
}

plugins {
    // Android plugin (do NOT apply here)
    id("com.android.application") version "8.2.2" apply false
    alias(libs.plugins.kotlin.android) apply false
}
