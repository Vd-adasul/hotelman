// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Requirement a.ii: Register KSP (for Room code generation) and Kotlin Serialization (for Type-Safe Navigation)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
