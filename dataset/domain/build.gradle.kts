plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "dev.alexcawl.rift.dataset.domain"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    ksp(project(":mutator:processor"))
    add("kspTest", project(":mutator:processor"))
    api(project(":mutator:engine"))
    api(project(":mutator:annotations"))
    api(libs.androidx.annotation)
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.foundation)
    testImplementation(kotlin("test-junit"))
}

dependencyLocking { lockAllConfigurations() }
