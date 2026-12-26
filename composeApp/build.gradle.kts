import org.jetbrains.compose.desktop.application.dsl.TargetFormat

group = "tmg.flashback"

plugins {
    alias(libs.plugins.flashback.kotlinMultiplatform)
    alias(libs.plugins.flashback.composeMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.mokkery)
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

kotlin {
    // iosX64()
    iosArm64()
    iosSimulatorArm64()
    wasmJs {
        binaries.executable()
    }

    jvmToolchain(25)

    swiftPMDependencies {
        iosMinimumDeploymentTarget.set("27.1")

        swiftPackage(
            url = url("https://github.com/firebase/firebase-ios-sdk.git"),
            version = from("13.0.0"),
            products = listOf(
                product("FirebaseCore"),
                product("FirebaseCrashlytics"),
                product("FirebaseRemoteConfig"),
                product("FirebaseMessaging"),
                product("FirebaseAnalytics"),
                product("FirebaseInstallations"),
            )
        )
    }

    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.remoteconfig)
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.analytics)
            implementation(libs.androidx.splashscreen)
            implementation(libs.firebase.messaging)
            implementation(libs.firebase.installations)

            implementation(libs.bundles.androidx.xr)
            compileOnly(libs.androidx.xr.extensions)
        }
        commonMain.dependencies {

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
            implementation(projects.feature.privacypolicy)
            implementation(projects.feature.paddock)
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

            implementation(libs.compose.resources)
            implementation(compose.material3AdaptiveNavigationSuite)
            implementation(libs.navigation.compose)
            implementation(libs.cmptoast)
            implementation(libs.bundles.compose)
            implementation(libs.bundles.kotlin)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.koin.core)
            implementation(libs.bundles.koin.compose)
            implementation(libs.ksoup)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.turbine)
        }
        desktopMain.dependencies {

        }
    }
}

// Ensure Kotlin JVM target matches libraries compiled with newer JVM target (fix inlining errors)
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions {
        // Match the JVM target used by the toolchain (25) to avoid producing class files newer than the runtime
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget("25"))
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "flashback.composeapp.generated.resources"
}

compose.desktop {
    application {
        mainClass = "tmg.flashback.composeApp.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Flashback"
            packageVersion = versionNameProperty
            description = "Flashback by TheMentalGoose"
            copyright = "Copyright (c) 2025, TheMentalGoose"
            licenseFile.set(project.file("../LICENSE.txt"))

            macOS {
                bundleID = "tmg.flashback"
                dockName = "Flashback"
                entitlementsFile.set(project.file("default.entitlements"))
            }
        }

        version = versionNameProperty

        buildTypes.release {
            proguard {
                obfuscate.set(true)
                configurationFiles.from("proguard-rules.pro")
            }
        }
    }
}

tasks.named("generateComposeResClass") {
//    dependsOn("updatePlistVersion")
}

tasks.register("updatePlistVersion") {
    val plistFile = project.file("../iosApp/iosApp/Info.plist") // Path to your `Info.plist` file

    doLast {
        if (!plistFile.exists()) {
            throw GradleException("Info.plist not found at ${plistFile.absolutePath}")
        }

        val appVersion: String = versionNameProperty
        val buildVersion: String = versionCodeProperty.toString()

        var plistContent = plistFile.readText()

        plistContent = plistContent.replace(
            Regex("<key>CFBundleShortVersionString</key>\\s*<string>.*?</string>"),
            "<key>CFBundleShortVersionString</key>\n    <string>$appVersion</string>"
        )
        plistContent = plistContent.replace(
            Regex("<key>CFBundleVersion</key>\\s*<string>.*?</string>"),
            "<key>CFBundleVersion</key>\n    <string>$buildVersion</string>"
        )

        plistFile.writeText(plistContent)
    }
}