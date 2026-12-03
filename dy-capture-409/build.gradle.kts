// 顶层 build script —— 用 plugins DSL，避免 buildscript classpath 解析失败
plugins {
    id("com.android.application") version "8.2.1" apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}