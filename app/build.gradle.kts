import java.util.Properties
import org.gradle.api.GradleException

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Optional Play Store upload keystore loaded from git-ignored keystore.properties OR env vars.
// Never commit keystores or passwords!
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}
val releaseStoreFile: String? =
    System.getenv("JADEPASS_KEYSTORE_PATH") ?: keystoreProps.getProperty("storeFile")
val releaseStorePassword: String? =
    System.getenv("JADEPASS_STORE_PASSWORD") ?: keystoreProps.getProperty("storePassword")
val releaseKeyAlias: String? =
    System.getenv("JADEPASS_KEY_ALIAS") ?: keystoreProps.getProperty("keyAlias")
val releaseKeyPassword: String? =
    System.getenv("JADEPASS_KEY_PASSWORD") ?: keystoreProps.getProperty("keyPassword")
val hasReleaseSigning = !releaseStoreFile.isNullOrBlank() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank() &&
    file(releaseStoreFile).exists()

// Hard release-signing gate (rc8): without release signing, release tasks fail unless a local smoke
// build explicitly opts in with -PallowDebugRelease=true. Debug and unit-test tasks are unaffected.
val allowDebugRelease: Boolean =
    project.findProperty("allowDebugRelease")?.toString()?.equals("true", ignoreCase = true) == true

android {
    namespace = "app.jadepass"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "app.jadepass"
        minSdk = 26
        targetSdk = 36
        // rc9 production candidate (B1.0): bumped from 8 / 1.0.0-rc8 after post-rc8 runtime changes.
        versionCode = 11
        versionName = "1.0.0-rc11"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Uses production upload keystore when configured. Without it there is NO silent debug
            // fallback: -PallowDebugRelease=true is required for a local smoke build, otherwise the
            // task-graph guard below fails release tasks before anything is built or signed.
            signingConfig = when {
                hasReleaseSigning -> signingConfigs.getByName("release")
                allowDebugRelease -> signingConfigs.getByName("debug")
                else -> null
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Release tasks that package/sign/publish the release variant (assembleRelease, bundleRelease,
// packageRelease*, signReleaseBundle, installRelease, publishReleaseBundle, ...). Debug and test
// tasks such as testDebugUnitTest / testReleaseUnitTest do not match and keep working.
val releasePackagingTask = Regex("^(assemble|bundle|package|sign|install|publish)[A-Za-z]*Release[A-Za-z]*$")

gradle.taskGraph.whenReady {
    if (hasReleaseSigning || allowDebugRelease) {
        return@whenReady
    }
    val blocked = allTasks.filter { releasePackagingTask.matches(it.name) }.map { it.path }.sorted()
    if (blocked.isNotEmpty()) {
        throw GradleException(
            "Release signing is not configured (need keystore.properties or JADEPASS_KEYSTORE_PATH / " +
                "JADEPASS_STORE_PASSWORD / JADEPASS_KEY_ALIAS / JADEPASS_KEY_PASSWORD; run " +
                "tools/preflight_check.sh --release to validate). Refusing to run release task(s): " +
                blocked.joinToString(", ") +
                ". Configure release signing (see tools/SIGNING_SETUP.md), or pass " +
                "-PallowDebugRelease=true for a local smoke build signed with the debug key."
        )
    }
}

dependencies {
    implementation(project(":core-srs"))
    implementation(project(":core-dsp"))
    implementation(project(":feature-social"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)

    // Room 2.7 + bundled SQLite 3.46+ for deterministic FTS5 across API 26–36
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.sqlite.bundled)
    ksp(libs.androidx.room.compiler)

    // Media3 ExoPlayer for pre-recorded Opus dialogue/story playback with 0.75x/1.0x/1.25x speed
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)

    // Pure-JVM unit test helpers (B2.3a): real org.json + SQLite JDBC for deterministic tests.
    testImplementation("org.json:json:20240303")
    testImplementation("org.xerial:sqlite-jdbc:3.46.1.3")

    // Compose UI smoke tests (B2.3b), run on emulator/device via connectedDebugAndroidTest only.
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    // API 37 (Android 17) compatibility: Espresso 3.5's InputManager.getInstance() reflection is gone;
    // use the androidx.test 1.7 / Espresso 3.7 line (runner 1.7.0, ext:junit 1.3.0).
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
