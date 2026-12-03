plugins {
    id("com.android.application")
}

android {
    namespace = "com.payment.song.capturedebug"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.payment.song.capturedebug"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0-409"

        ndk {
            // 抖音同时存在 64 位与 32 位进程，LSPosed 注入 32 位进程时会按 abi 查找
            // 对应目录下的 libdycapture.so，缺失会直接跳过整个模块。两套都编。
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }

        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++17")
                arguments += listOf("-DANDROID_STL=c++_static")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // 本地 jar（api.xposed.info 官方 api-82），避免远程仓库缺失导致构建失败
    compileOnly(files("libs/XposedBridgeAPI-82.jar"))
}