pluginManagement {
    repositories {
        google()
        jcenter()
        mavenCentral()
        gradlePluginPortal()
        maven{url=uri("https://maven.aliyun.com/nexus/content/repositories/google")}
        maven{url=uri("https://maven.aliyun.com/nexus/content/repositories/jcenter")}

        maven { url =uri("https://jitpack.io") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven{url=uri("https://maven.aliyun.com/nexus/content/repositories/google")}
        maven{url=uri("https://maven.aliyun.com/nexus/content/repositories/jcenter")}

        maven { url =uri("https://jitpack.io") }
    }
}

rootProject.name = "Market"
include(":app")
 