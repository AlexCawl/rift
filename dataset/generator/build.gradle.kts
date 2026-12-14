plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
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
    api(project(":mutator:engine"))
    api(project(":core"))
    testImplementation(kotlin("test-junit"))
}

dependencyLocking { lockAllConfigurations() }

tasks.register<JavaExec>("dataset") {
    classpath = tasks.named<Test>("testDebugUnitTest").get().classpath
    mainClass.set("dev.alexcawl.rift.dataset.generator.GenerateDatasetKt")
    workingDir(rootProject.layout.projectDirectory)
    systemProperties(providers.gradlePropertiesPrefixedBy("dataset.").get())
    maxHeapSize = "3g"
}
