pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "YourStatusDiscord"

include(":app")
include(":core:design")
include(":core:common")
include(":core:preferences")
include(":core:monitoring")
include(":core:discord")
include(":feature:home")
include(":feature:settings")
