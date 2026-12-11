import dev.detekt.gradle.extensions.DetektExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.google.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.androidx.room3) apply false
    alias(libs.plugins.detekt) apply false
}

// Static analysis: every module with a build file gets detekt, the shared config,
// the Compose rules, and its own baseline (<module>/detekt-baseline.xml).
subprojects {
    if (!buildFile.exists()) return@subprojects

    apply(plugin = rootProject.libs.plugins.detekt.get().pluginId)

    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        buildUponDefaultConfig = true
        parallel = true
        baseline = file("detekt-baseline.xml")
        basePath.set(rootProject.projectDir)
    }

    dependencies {
        "detektPlugins"(rootProject.libs.compose.rules.detekt)
    }
}
