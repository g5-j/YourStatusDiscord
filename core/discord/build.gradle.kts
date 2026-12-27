plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

val discordSdkAar = layout.projectDirectory.file("libs/discord_partner_sdk.aar").asFile
val hasDiscordSdk = discordSdkAar.exists()

android {
    namespace = "com.g5j.yourstatusdiscord.discord"
    compileSdk = 37
    ndkVersion = "27.2.12479018"

    defaultConfig {
        minSdk = 26

        if (hasDiscordSdk) {
            ndk {
                abiFilters += setOf("arm64-v8a")
            }
            externalNativeBuild {
                cmake {
                    cppFlags += "-std=c++17"
                }
            }
        }
    }

    if (hasDiscordSdk) {
        buildFeatures {
            prefab = true
        }
        externalNativeBuild {
            cmake {
                path = file("src/main/cpp/CMakeLists.txt")
                version = "3.22.1"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
}

dependencies {
    if (hasDiscordSdk) {
        implementation(files(discordSdkAar))
    }
}
