import com.github.jk1.license.render.TextReportRenderer

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.github.jk1.dependency-license-report") version "3.1.4"
}

val licenseDir = layout.buildDirectory.dir("generated/licenses")

licenseReport {
    outputDir = licenseDir.get().asFile.absolutePath
    renderers = arrayOf(TextReportRenderer("licenses.txt"))
}

tasks.named("preBuild") {
    dependsOn("generateLicenseReport")
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addStaticSourceDirectory(
            licenseDir.get().asFile.absolutePath
        )
    }
}

android {
    namespace = "net.buildabrowser.droided"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "net.buildabrowser.droided"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        create("noAssertions") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks.add("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            merges += "META-INF/LICENSE*"
            pickFirsts += "META-INF/licenses/**"
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = project.findProperty("BAB_RELEASE_STORE_FILE") as? String
            if (storeFilePath != null) {
                storeFile = file(storeFilePath)
                storePassword = project.findProperty("BAB_RELEASE_STORE_PASSWORD") as? String
                keyAlias = project.findProperty("BAB_RELEASE_KEY_ALIAS") as? String
                keyPassword = project.findProperty("BAB_RELEASE_KEY_PASSWORD") as? String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

}

dependencies {
    implementation(libs.renderer)
    implementation(project(":EmbeddingAndroid"))
    implementation(libs.okhttp)
    implementation(libs.t2003.logger.impl)
    implementation(libs.t2003.logger.binder)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}