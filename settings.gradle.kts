pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Tamasbama"
include(":app", ":nashr-mahi-calls")
project(":nashr-mahi-calls").projectDir = file("nashr-mahi-calls/app")
