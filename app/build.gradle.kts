import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// Read the API key from local.properties (this file is not on GitHub)
val localProperties = Properties()
val localFile = rootProject.file("local.properties")
if (localFile.exists()) {
    localProperties.load(localFile.inputStream())
}
val apiKey = localProperties.getProperty("deepseek.apiKey", "")
val aiBaseUrl = localProperties.getProperty("ai.baseUrl", "https://api.deepseek.com/")
val aiModel = localProperties.getProperty("ai.model", "deepseek-chat")

android {
    namespace = "fr.isep.interviewmirror"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "fr.isep.interviewmirror"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "DEEPSEEK_API_KEY", "\"$apiKey\"")
        buildConfigField("String", "AI_BASE_URL", "\"$aiBaseUrl\"")
        buildConfigField("String", "AI_MODEL", "\"$aiModel\"")
    }

    // demo = fake AI (no internet needed), prod = real DeepSeek
    flavorDimensions += "ai"
    productFlavors {
        create("demo") {
            dimension = "ai"
            applicationIdSuffix = ".demo"
            buildConfigField("Boolean", "USE_FAKE_AI", "true")
        }
        create("prod") {
            dimension = "ai"
            buildConfigField("Boolean", "USE_FAKE_AI", "false")
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Camera, ML Kit and charts (used later)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.compose)
    implementation(libs.mlkit.face.detection)
    implementation(libs.vico.compose.m3)

    // Tests
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Custom task: check that every string exists in French and Chinese
// Run it with: gradlew checkTranslations
tasks.register("checkTranslations") {
    group = "verification"
    val resFolder = file("src/main/res")
    doLast {
        // returns the names of the strings in one strings.xml file
        fun readNames(path: String): Set<String> {
            val names = mutableSetOf<String>()
            for (line in File(resFolder, path).readLines()) {
                if (line.contains("<string name=") && !line.contains("translatable=\"false\"")) {
                    names.add(line.substringAfter("name=\"").substringBefore("\""))
                }
            }
            return names
        }
        val english = readNames("values/strings.xml")
        val french = readNames("values-fr/strings.xml")
        val chinese = readNames("values-zh/strings.xml")

        val missingFr = english - french
        val missingZh = english - chinese
        if (missingFr.isNotEmpty() || missingZh.isNotEmpty()) {
            throw GradleException("Missing in French: $missingFr\nMissing in Chinese: $missingZh")
        }
        println("All ${english.size} strings are translated in French and Chinese")
    }
}
tasks.named("check") { dependsOn("checkTranslations") }
