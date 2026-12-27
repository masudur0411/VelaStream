plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val appVersion = providers.gradleProperty("app.version").get()
val appVersionCode = providers.gradleProperty("app.versionCode").get().toInt()
val okHttpVersion = providers.gradleProperty("okhttp.version").get()

android {
    namespace = "app.tubehaus.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.velastream.tablet"
        minSdk = 25
        targetSdk = 36
        versionCode = appVersionCode
        versionName = providers.gradleProperty("app.versionName").orNull ?: appVersion
        val sabrOnly = (findProperty("sabrOnly") ?: "false").toString()
        manifestPlaceholders["sabrOnly"] = sabrOnly
        manifestPlaceholders["appLabel"] = if (sabrOnly == "true") "VelaStream-test" else "VelaStream"
        if (sabrOnly == "true") applicationIdSuffix = ".test"
        if (findProperty("arm64") == "true") ndk.abiFilters += "arm64-v8a"
    }
    if (findProperty("arm64") == "true") packaging.jniLibs.useLegacyPackaging = true

    // V8 for the SABR engine (arm64): built only when android/v8 holds the library
    if (file("v8/lib/libv8_monolith.a").exists()) {
        ndkVersion = "28.2.13676358"
        defaultConfig.externalNativeBuild.cmake { arguments += "-DANDROID_STL=c++_static"; abiFilters += "arm64-v8a" }
        externalNativeBuild.cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" }
    }

    sourceSets["main"].java.srcDirs("src/main/kotlin", "../common/src", "../common/jvm")
    sourceSets["test"].java.srcDirs("src/test/kotlin", "../common/test")
    sourceSets["main"].assets.srcDirs("../common/fonts", "../common/ejs", "../common/sabr")
    androidResources.ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~:!lite"
    androidResources.noCompress += listOf("wav")

    signingConfigs {
        val ks = providers.environmentVariable("VELASTREAM_KEYSTORE").orNull
        if (ks != null) create("release") {
            storeFile = file(ks)
            storePassword = providers.environmentVariable("VELASTREAM_KEYSTORE_PASSWORD").get()
            keyAlias = providers.environmentVariable("VELASTREAM_KEY_ALIAS").getOrElse("velastream")
            keyPassword = providers.environmentVariable("VELASTREAM_KEY_PASSWORD").orNull ?: storePassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        compose = true
        buildConfig = false
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    packaging {
        resources.excludes += setOf("META-INF/*.version", "META-INF/*.kotlin_module", "DebugProbesKt.bin", "kotlin-tooling-metadata.json")
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        optIn.addAll("androidx.compose.material3.ExperimentalMaterial3Api", "androidx.compose.foundation.layout.ExperimentalLayoutApi")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:$okHttpVersion")
    testImplementation("com.squareup.okhttp3:okhttp-tls:$okHttpVersion")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")

    val composeBom = platform("androidx.compose:compose-bom:2026.02.00")
    implementation(composeBom)
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:2.3.21"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.webkit:webkit:1.14.0")

    // Masud UI: elastic press deform, press glow, rubber-band overscroll, gel switches/sliders & Liquid Glass
    implementation("io.github.feice11:mochi-compose:0.8.1")
    implementation("io.github.feice11:mochi-icons:0.8.1")

    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.11.1")
    implementation("androidx.media3:media3-datasource-cronet:1.11.1") { exclude(group = "com.google.android.gms") }
    implementation("org.chromium.net:cronet-embedded:143.7445.0")
    implementation("androidx.media3:media3-session:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("com.squareup.okhttp3:okhttp:$okHttpVersion")
    implementation("io.github.dokar3:quickjs-kt:1.0.5")
    implementation("io.coil-kt.coil3:coil-compose:3.2.0")
    implementation("com.squareup.okio:okio:3.10.2")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.2.0")
}
