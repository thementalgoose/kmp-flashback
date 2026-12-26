plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.crashlytics)
    alias(libs.plugins.koinCompiler)
}

koinCompiler {
    compileSafety.set(true)
}

val versionCodeProperty: Int = try {
    System.getenv("VERSION_CODE").toInt()
} catch (e: Exception) {
    1
}
val versionNameProperty: String = try {
    System.getenv("VERSION_NAME")
} catch (e: Exception) {
    "1.0.0"
}

android {
    namespace = "tmg.flashback"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "tmg.flashback"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = versionCodeProperty
        versionName = versionNameProperty

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildFeatures {
        resValues = true
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE") ?: "flashback.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEYSTORE_ALIAS")
            keyPassword = System.getenv("KEYSTORE_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_25
        targetCompatibility = JavaVersion.VERSION_25
    }

    flavorDimensions.add("variant")

    productFlavors {
        create("sandbox") {
            dimension = "variant"
            isDefault = true
            applicationIdSuffix = ".sandbox"
            resValue("string", "app_name", "Flashback Sandbox")
        }

        create("production") {
            dimension = "variant"
            resValue("string", "app_name", "Flashback")
        }
    }

    sourceSets {
        getByName("sandbox") {
            res.srcDirs("src/sandbox/res")
        }
        getByName("production") {
            res.srcDirs("src/production/res")
        }
    }
}

dependencies {
    implementation(projects.composeApp)

    implementation(projects.core.configuration)
    implementation(projects.core.device)
    implementation(projects.core.metrics.analytics)
    implementation(projects.core.metrics.crashlytics)
    implementation(projects.core.notifications)
    implementation(projects.core.preferences)
    implementation(projects.core.webbrowser)

    implementation(projects.data.flashback)
    implementation(projects.data.network.flashback)
    implementation(projects.data.network.flashbackNews)
    implementation(projects.data.network.rss)
    implementation(projects.data.persistence.flashback)

    implementation(projects.domain.formula1)

    implementation(projects.eastereggs)

    implementation(projects.feature.about)
    implementation(projects.feature.circuits)
    implementation(projects.feature.constructors)
    implementation(projects.feature.drivers)
    implementation(projects.feature.glossary)
    implementation(projects.feature.highlights)
    implementation(projects.feature.lineup)
    implementation(projects.feature.maintenance)
    implementation(projects.feature.notifications)
    implementation(projects.feature.paddock)
    implementation(projects.feature.privacypolicy)
    implementation(projects.feature.reactiongame)
    implementation(projects.feature.rss)
    implementation(projects.feature.sandbox)
    implementation(projects.feature.search)
    implementation(projects.feature.season)
    implementation(projects.feature.weekend)
    implementation(projects.feature.widgetUpnext)

    implementation(projects.infrastructure)

    implementation(projects.presentation.localisation)
    implementation(projects.presentation.navigation)
    implementation(projects.presentation.style)
    implementation(projects.presentation.ui)
    implementation(projects.presentation.xr)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.remoteconfig)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.installations)

    // Android UI
    implementation(libs.androidx.splashscreen)

    // XR Support
    implementation(libs.bundles.androidx.xr)
    implementation(libs.androidx.core)
    compileOnly(libs.androidx.xr.extensions)
    
    implementation(libs.androidx.browser)
    implementation(libs.androidx.webkit)

    implementation(libs.compose.resources)
    implementation(libs.navigation.compose)
    implementation(libs.cmptoast)
    implementation(libs.bundles.compose)
    implementation(libs.bundles.kotlin)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.koin.core)
    implementation(libs.koin.annotations)
    implementation(libs.bundles.koin.compose)
    implementation(libs.ksoup)

    debugImplementation(libs.compose.uiTooling)

    // Android UI Testing
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
