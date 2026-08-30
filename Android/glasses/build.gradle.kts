plugins {
    // Kotlin support is built into AGP 9 — no separate Kotlin plugin needed.
    alias(libs.plugins.android.library)
}

// The upstream repository cannot redistribute VITURE's proprietary libglasses.so.
// Build the JNI bridge only when that SDK binary is present locally. GS WEAR and other
// display-only glasses do not need it; they run the workspace in PINNED mode instead.
val vitureSdkPresent = file("src/main/jniLibs/arm64-v8a/libglasses.so").isFile

android {
    namespace = "com.uxspace.glasses"
    compileSdk = 36
    ndkVersion = "30.0.14904198"

    defaultConfig {
        minSdk = 26

        if (vitureSdkPresent) {
            // The VITURE SDK ships arm64 binaries; this phone is arm64.
            ndk {
                abiFilters += "arm64-v8a"
            }
            externalNativeBuild {
                cmake {
                    cppFlags += "-std=c++17"
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    if (vitureSdkPresent) {
        // Builds libglasses_bridge.so — the JNI bridge to the native VITURE SDK.
        externalNativeBuild {
            cmake {
                path = file("src/main/cpp/CMakeLists.txt")
                version = "4.1.2"
            }
        }
    } else {
        logger.lifecycle("VITURE libglasses.so not present: building display-only glasses module")
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}
