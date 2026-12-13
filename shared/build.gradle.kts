import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.buildkonfig)
}

val supabaseProperties = Properties().apply {
    val contents = providers.fileContents(
        rootProject.layout.projectDirectory.file("supabase.local.properties")
    ).asText.orElse("").get()

    contents.reader().use { load(it) }
}

buildkonfig {
    packageName = "com.example.duofinder"

    defaultConfigs {
        // Enable only for eligible builds. The Gemini key lives exclusively in Supabase.
        buildConfigField(
            STRING,
            "PROFILE_GEMINI_ENABLED",
            providers.environmentVariable("PROFILE_GEMINI_ENABLED")
                .orElse(supabaseProperties.getProperty("PROFILE_GEMINI_ENABLED", "false"))
                .get().toBoolean().toString()
        )
        buildConfigField(
            STRING,
            "SUPABASE_URL",
            providers.environmentVariable("SUPABASE_URL")
                .orElse(supabaseProperties.getProperty("SUPABASE_URL", ""))
                .get()
        )

        buildConfigField(
            STRING,
            "SUPABASE_PUBLISHABLE_KEY",
            providers.environmentVariable("SUPABASE_PUBLISHABLE_KEY")
                .orElse(
                    supabaseProperties.getProperty("SUPABASE_PUBLISHABLE_KEY", "")
                )
                .get()
        )
    }
}

kotlin {
    jvm()
    js {
        browser { testTask { useKarma { useChromeHeadless() } } }
        binaries.executable()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser { testTask { useKarma { useChromeHeadless() } } }
        binaries.executable()
    }
    android {
       namespace = "com.example.duofinder.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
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
            implementation(libs.ktor.client.okhttp)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(libs.supabase.kt)
            implementation(libs.supabase.auth)
            implementation(libs.supabase.functions)
            implementation(libs.supabase.postgrest)
            implementation(libs.supabase.realtime)
            implementation(libs.supabase.functions)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)

            implementation(libs.navigation3.ui)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.filekit.dialogs.compose)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jsMain.dependencies {
            implementation(libs.ktor.client.js)
            implementation(libs.wrappers.browser)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
