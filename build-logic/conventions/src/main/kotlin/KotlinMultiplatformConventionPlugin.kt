import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KotlinMultiplatformConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val libs = getLibs()
        plugins.apply(libs.findPlugin("kotlinMultiplatform").get().get().pluginId)
        plugins.apply(libs.findPlugin("androidKotlinMultiplatformLibrary").get().get().pluginId)
        plugins.apply(libs.findPlugin("koinCompiler").get().get().pluginId)

        extensions.configure<org.koin.compiler.plugin.KoinGradleExtension> {
            compileSafety.set(true)
        }

        extensions.configure<KotlinMultiplatformExtension> {

            this.extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                compileSdk {
                    version = release(libs.findVersion("android.compileSdk").get().toString().toInt()) {
                        minorApiLevel = libs.findVersion("android.compileSdkMinor").get().toString().toInt()
                    }
                }
                minSdk {
                    version = release(libs.findVersion("android.minSdk").get().toString().toInt())
                }
                androidResources {
                    enable = true
                }
                namespace = "tmg.flashback.$modulePackageName"
                compilerOptions {
                    freeCompilerArgs.add("-Xstring-concat=inline")
                    freeCompilerArgs.add("-Xexpect-actual-classes")
                }
            }

            listOf(
                // iosX64(),
                iosArm64(),
                iosSimulatorArm64()
            ).forEach { iosTarget ->
                iosTarget.binaries.framework {
                    baseName = moduleName
                    isStatic = true
                }
            }

            jvm("desktop") {
                testRuns.all {
                    executionTask.configure {
                        useJUnitPlatform()
                    }
                }
            }
            wasmJs {
                browser()
            }

            sourceSets.configureEach {
                when (name) {
                    "commonMain" -> dependencies {
                        implementation(libs.findLibrary("koin.core").get().get())
                        implementation(libs.findLibrary("koin.annotations").get().get())
                    }
                    "commonTest" -> dependencies {
                        implementation(kotlin("test"))
                    }
                    "desktopTest" -> dependencies {
                        implementation(libs.findLibrary("kotlin-test-junit5").get().get())
                        implementation(libs.findLibrary("junit-jupiter-api").get().get())
                        implementation(libs.findLibrary("junit-jupiter-params").get().get())
                        implementation(libs.findLibrary("junit-jupiter-engine").get().get())
                    }
                }
                languageSettings {
                    optIn("kotlin.time.ExperimentalTime")
                }
            }

            tasks.withType(org.gradle.api.tasks.testing.Test::class.java).configureEach {
                useJUnitPlatform()
            }
        }
    }
}