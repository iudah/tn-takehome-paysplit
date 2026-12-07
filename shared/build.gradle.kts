import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

// Kept out of source control: local.properties is git-ignored.
val generateApiConfig =
    tasks.register("generateApiConfig") {
        val localPropertiesFile = rootProject.layout.projectDirectory.file("local.properties")
        val outputDir = layout.buildDirectory.dir("generated/apiConfig/commonMain/kotlin")
        inputs.file(localPropertiesFile)
        outputs.dir(outputDir)
        doLast {
            // Read at execution time so the key is never baked into the configuration cache.
            val apiKey =
                Properties()
                    .apply {
                        if (localPropertiesFile.asFile.exists()) {
                            localPropertiesFile.asFile.inputStream().use { load(it) }
                        }
                    }.getProperty("PAYSPLIT_API_KEY").orEmpty()

            val sourceFile =
                outputDir
                    .get()
                    .file("ng/tnbuild/takehome/paysplit/data/ApiConfig.kt")
                    .asFile
            sourceFile.parentFile.mkdirs()
            sourceFile.writeText(
                """
                package ng.tnbuild.takehome.paysplit.data

                internal object ApiConfig {
                    const val PAYSPLIT_API_KEY: String = "${apiKey.replace("\\", "\\\\").replace("\"", "\\\"")}"
                }
                """.trimIndent() + "\n",
            )
        }
    }

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    android {
        namespace = "ng.tnbuild.takehome.paysplit.shared"
        compileSdk {
            version =
                release(
                    libs.versions.android.compileSdk
                        .get()
                        .toInt(),
                ) {
                    minorApiLevel =
                        libs.versions.android.compileSdkMinor
                            .get()
                            .toInt()
                }
        }
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.splashscreen)
            implementation(libs.ktor.client.okhttp)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.googlefonts)
            implementation(libs.navlib)
            implementation(libs.kermit)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.bundles.ktor.common)
        }
        commonMain {
            kotlin.srcDir(generateApiConfig)
        }
        iosMain.dependencies{
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
