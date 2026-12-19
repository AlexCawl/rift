plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "dev.alexcawl.rift.dataset.generator"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    api(project(":domain"))
    api(project(":core"))
    testImplementation(kotlin("test-junit"))
}

dependencyLocking { lockAllConfigurations() }
