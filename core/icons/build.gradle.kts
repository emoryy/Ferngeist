import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
}

// The Material icons the app uses beyond material-icons-core, copied from the official sources by
// scripts/vendor-icons.sh instead of depending on the whole material-icons-extended library.
// They live in src/main/generated so ktlint and detekt skip them.
android {
    namespace = "com.tamimarafat.ferngeist.core.icons"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 30
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets {
        getByName("main") {
            kotlin.directories.add("src/main/generated")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget("17")
        allWarningsAsErrors = true
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.material.icons.core)
    implementation(libs.androidx.ui)
}
