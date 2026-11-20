// Top-level build file where you can add configuration options common to all sub-projects/modules.

// The KSP version is set HERE and nowhere else (the version catalog is not available
// in a buildscript block). AGP 9 ships with an older KSP; this line makes the newer one win.
// This block must stay ABOVE the plugins block.
// KSP is deliberately NOT listed in the plugins block below: a plugin request there is
// looked up in the plugin repositories and would need a version. The app module applies
// KSP without a version because it inherits this classpath.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.10")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}