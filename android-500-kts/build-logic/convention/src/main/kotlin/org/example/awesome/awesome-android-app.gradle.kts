import org.example.awesome.asProjectNameToNamespace
import org.example.awesome.javaToolchainVersion
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
    id("dagger.hilt.android.plugin")
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
    namespace = "com.awesome." + project.name.asProjectNameToNamespace()
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "com.awesome." + project.name.asProjectNameToNamespace()
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        compose = true
    }
    lint {
        // Lint runs on the daemon JVM unless it gets its own toolchain
        toolchain.languageVersion.set(JavaLanguageVersion.of(javaToolchainVersion))
    }
}

extensions.getByType(KotlinAndroidProjectExtension::class.java).apply {
    jvmToolchain(javaToolchainVersion)
}

extensions.getByType(JavaPluginExtension::class.java).apply {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaToolchainVersion))
}

// Hilt missing Java Toolchain support https://github.com/google/dagger/issues/4623
val toolchains = extensions.getByType(JavaToolchainService::class.java)
tasks.withType<JavaCompile>()
    .matching { it.name.startsWith("hiltJavaCompile") }
    .configureEach {
        javaCompiler.set(
            toolchains.compilerFor {
                languageVersion.set(JavaLanguageVersion.of(javaToolchainVersion))
            }
        )
    }
