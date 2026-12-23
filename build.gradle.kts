plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
    id("com.gradleup.shadow") version "8.3.5"
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

group = "com.mahjongplay"
version = "1.4.1"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    // Paper API
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")

    // Kotlin coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Mahjong4j - core rules engine (pure Java)
    implementation("com.github.mahjong4j:mahjong4j:0.3.2")

    // GlowingEntities - per-player entity glow without ProtocolLib
    // 2.x reads the server version via Paper's ServerBuildInfo, so 26.x version strings parse correctly
    implementation("fr.skytasul:glowingentities:2.1.0")
}

kotlin {
    jvmToolchain(21)
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveFileName.set("MahjongPlay-${project.version}.jar")

        relocate("org.mahjong4j", "com.mahjongplay.libs.mahjong4j")
        relocate("fr.skytasul.glowingentities", "com.mahjongplay.libs.glowingentities")
        relocate("fr.skytasul.reflection", "com.mahjongplay.libs.reflection")
        relocate("kotlinx.serialization", "com.mahjongplay.libs.serialization")
        relocate("kotlinx.coroutines", "com.mahjongplay.libs.coroutines")

        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    processResources {
        val props = mapOf("version" to version)
        inputs.properties(props)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    runServer {
        minecraftVersion("1.21.4")
    }
}
