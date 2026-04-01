import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
    id("org.jetbrains.compose") version "1.10.2"
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

kotlin {
    jvmToolchain(17)
}

val outputsDir = layout.buildDirectory.dir("outputs")

val printOutputsDir by tasks.registering {
    outputs.upToDateWhen { false }
    doLast {
        val dir = outputsDir.get().asFile.absolutePath
        println("========================================")
        println("Output directory: $dir")
        println("========================================")
    }
}

val copyReleaseDmgToOutputs by tasks.registering(Copy::class) {
    dependsOn("packageReleaseDmg")
    from(layout.buildDirectory.dir("compose/binaries/main-release/dmg")) {
        include("*.dmg")
    }
    into(outputsDir)
    finalizedBy(printOutputsDir)
}

val copyReleaseExeToOutputs by tasks.registering(Copy::class) {
    dependsOn("packageReleaseExe")
    from(layout.buildDirectory.dir("compose/binaries/main-release/exe")) {
        include("*.exe")
    }
    into(outputsDir)
    finalizedBy(printOutputsDir)
}

val copyReleaseMsiToOutputs by tasks.registering(Copy::class) {
    dependsOn("packageReleaseMsi")
    from(layout.buildDirectory.dir("compose/binaries/main-release/msi")) {
        include("*.msi")
    }
    into(outputsDir)
    finalizedBy(printOutputsDir)
}

afterEvaluate {
    tasks.named("packageReleaseDmg") {
        finalizedBy(copyReleaseDmgToOutputs)
    }

    tasks.named("packageReleaseExe") {
        finalizedBy(copyReleaseExeToOutputs)
    }

    tasks.named("packageReleaseMsi") {
        finalizedBy(copyReleaseMsiToOutputs)
    }
}

tasks.register("packageMac") {
    group = "compose desktop"
    description = "Packages the macOS DMG and prints the output directory."
    dependsOn(copyReleaseDmgToOutputs)
    finalizedBy(printOutputsDir)
}

compose.desktop {
    application {
        mainClass = "com.mactools.MainKt"

        buildTypes.release.proguard {
            isEnabled = false
        }

        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg,
                TargetFormat.Exe,
                TargetFormat.Msi,
            )
            packageName = "MacTools"
            packageVersion = "1.0.0"
            macOS {
                iconFile.set(project.file("src/main/resources/macos/AppIcon.icns"))
            }
        }
    }
}
