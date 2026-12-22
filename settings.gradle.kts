pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "Kroma"

include(":app")

// Temporary CI diagnostic: surface exact build failure as Actions annotation.
println("::warning::KROMA_DIAG settings evaluated")
gradle.buildFinished {
    val failure = failure
    if (failure != null) {
        var cause: Throwable? = failure
        var depth = 0
        while (cause != null && depth < 8) {
            val msg = (cause.message ?: cause.javaClass.name).replace("\n", " | ")
            println("::error::KROMA_BUILD_FAILURE[$depth] ${cause.javaClass.name}: $msg")
            cause = cause.cause
            depth++
        }
    } else {
        println("::warning::KROMA_DIAG build finished ok")
    }
}
