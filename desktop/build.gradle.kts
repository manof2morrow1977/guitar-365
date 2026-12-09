import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Same course, audio analysis and screens as the Android app
sourceSets {
    main { kotlin.srcDir("../shared/src") }
    test { kotlin.srcDir("../shared/test") }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.jetbrains.compose.material:material-icons-core:1.7.3")
    implementation("org.json:json:20240303")
    testImplementation("junit:junit:4.13.2")
}

compose.desktop {
    application {
        mainClass = "com.manof2morrow.guitar365.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "Guitar365"
            packageVersion = "1.0.0"
            description = "Learn guitar from day 1 to day 365"
            vendor = "manof2morrow"
            modules("java.desktop", "java.logging")
            windows {
                menuGroup = "Guitar 365"
                shortcut = true
                menu = true
                perUserInstall = true
                dirChooser = true
                upgradeUuid = "5b8f0d2e-6a1c-4b7e-9f35-2c9d4e7a1b60"
                iconFile.set(project.file("icons/icon.ico"))
            }
        }
    }
}
