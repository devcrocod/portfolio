import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        allWarningsAsErrors = true
        extraWarnings = true
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName = "composeApp"
        browser {
            commonWebpackConfig {
                outputFileName = "composeApp.js"
            }
            testTask {
                useKarma {
                    // Chrome's sandbox needs privileges that CI runners do not hand out.
                    if (providers.environmentVariable("CI").isPresent) {
                        useChromeHeadlessNoSandbox()
                    } else {
                        useChromeHeadless()
                    }
                }
                // Makes the log say what a failed test expected and what it got, not only its name:
                // on CI the log is all there is. The stack trace is Wasm frames with no line numbers.
                testLogging {
                    exceptionFormat = TestExceptionFormat.FULL
                    showStackTraces = false
                }
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.haze)
            implementation(libs.haze.blur)
            implementation(libs.haze.blur.materials)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
