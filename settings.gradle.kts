pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "FinanceApp"

includeBuild("build-logic")

include(":app")
include(":core:common")
include(":core:domain")
include(":core:data")
include(":feature:auth")
include(":feature:dashboard")
include(":feature:transaction")
include(":feature:budget")
include(":feature:report")
include(":feature:account")
include(":feature:goal")
include(":feature:settings")