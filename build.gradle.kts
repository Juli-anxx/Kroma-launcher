// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

// Temporary CI diagnostic: surface the exact build failure as a GitHub
// Actions annotation so it is readable without admin log access.
gradle.buildFinished {
    val failure = failure
    if (failure != null) {
        var cause: Throwable? = failure
        var depth = 0
        while (cause != null && depth < 6) {
            val msg = (cause.message ?: cause.javaClass.name).replace("\n", " | ")
            println("::error::KROMA_BUILD_FAILURE[$depth] ${cause.javaClass.name}: $msg")
            cause = cause.cause
            depth++
        }
    }
}
