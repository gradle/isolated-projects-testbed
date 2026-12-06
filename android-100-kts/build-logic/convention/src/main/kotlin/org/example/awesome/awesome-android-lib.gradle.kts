import com.android.build.api.dsl.LibraryExtension
import org.example.awesome.asProjectNameToNamespace
import org.example.awesome.javaToolchainVersion
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
    id("dagger.hilt.android.plugin")
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<LibraryExtension> {
    namespace = "com.awesome." + project.name.asProjectNameToNamespace()
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        minSdk = 24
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
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(javaToolchainVersion)
        targetCompatibility = JavaVersion.toVersion(javaToolchainVersion)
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
