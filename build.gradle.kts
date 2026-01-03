// Location: /Users/venkatramanmuthukrishnan/Bizbrains/android/foliox-app/build.gradle.kts

plugins {
    // AGP 8.13.2 likely doesn't exist yet. 8.5.0 is a stable modern choice.
    id("com.android.application") version "8.5.0" apply false

    // Kotlin 2.3.0 likely doesn't exist yet. 2.0.0 is the first version with the new Compose plugin.
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false

    // The version here MUST match the Kotlin version above (2.0.0)
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false

    // KSP Plugin: The version MUST match the Kotlin version prefix (2.0.0)
    id("com.google.devtools.ksp") version "2.0.0-1.0.22" apply false

}