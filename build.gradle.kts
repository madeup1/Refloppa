import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.apache.commons.lang3.SystemUtils
import java.net.HttpURLConnection
import java.nio.file.Files
import java.nio.charset.StandardCharsets
import java.io.OutputStreamWriter
import java.net.URL


plugins {
    idea
    java
    id("gg.essential.loom") version "0.10.0.5"
    id("dev.architectury.architectury-pack200") version "0.1.3"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

//Constants:

val baseGroup: String by project
val mcVersion: String by project
val version: String by project
val mixinGroup = "$baseGroup.mixin"
val modid: String by project
val transformerFile = file("src/main/resources/accesstransformer.cfg")

val buildNumberFile = project.file("build.txt")

fun readBuildNumber(): Int {
    if (!buildNumberFile.exists()) {
        buildNumberFile.writeText("0")
        return 0
    }
    return buildNumberFile.readText().trim().toIntOrNull() ?: 0
}

fun writeBuildNumber(number: Int) {
    buildNumberFile.writeText(number.toString())
}

val incrementBuildNumber by tasks.registering {
    doLast {
        val current = readBuildNumber()
        val next = current + 1
        println("Build number: $next")
        writeBuildNumber(next)
        // Store it in a project extra property for later use
        project.extensions.extraProperties["build"] = next
    }
}

val buildNum: Int = if (project.extensions.extraProperties.has("build")) {
    project.extensions.extraProperties["build"] as? Int ?: 0
} else {
    0
}

// Toolchains:
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

// Minecraft configuration:
loom {
    log4jConfigs.from(file("log4j2.xml"))
    launchConfigs {
        "client" {
            // If you don't want mixins, remove these lines
            property("mixin.debug", "true")
            arg("--tweakClass", "org.spongepowered.asm.launch.MixinTweaker")
        }
    }
    runConfigs {
        "client" {
            if (SystemUtils.IS_OS_MAC_OSX) {
                // This argument causes a crash on macOS
                vmArgs.remove("-XstartOnFirstThread")
            }
        }
        remove(getByName("server"))
    }
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
        // If you don't want mixins, remove this lines
        mixinConfig("mixins.$modid.json")
	    if (transformerFile.exists()) {
			println("Installing access transformer")
		    accessTransformer(transformerFile)
	    }
    }
    // If you don't want mixins, remove these lines
    mixin {
        defaultRefmapName.set("mixins.$modid.refmap.json")
    }
}

sourceSets.main {
    output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory })
}

// Dependencies:

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/maven/")
    // If you don't want to log in with your real minecraft account, remove this line
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
    maven("https://repo.polyfrost.cc/releases")
    maven("https://jcenter.bintray.com/")
}

val shadowImpl: Configuration by configurations.creating {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")

    // If you don't want mixins, remove these lines
    shadowImpl("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
        isTransitive = false
    }
    annotationProcessor("org.spongepowered:mixin:0.8.5-SNAPSHOT")

    compileOnly("cc.polyfrost:oneconfig-1.8.9-forge:0.2.2-alpha+")
    shadowImpl("cc.polyfrost:oneconfig-wrapper-launchwrapper:1.0.0-beta+")

    compileOnly("cc.polyfrost:oneconfig-1.8.9-forge:0.2.2-alpha+") // Should not be included in jar
    // include should be replaced with a configuration that includes this in the jar
    shadowImpl("cc.polyfrost:oneconfig-wrapper-launchwrapper:1.0.0-beta+") // Should be included in jar

    // https://mvnrepository.com/artifact/org.reflections/reflections
    shadowImpl("org.reflections:reflections:0.10.2")
}

// Tasks:

tasks.withType(JavaCompile::class) {
    options.encoding = "UTF-8"
}

tasks.withType(org.gradle.jvm.tasks.Jar::class) {
    archiveBaseName.set(modid)
    manifest.attributes.run {
        this["FMLCorePluginContainsFMLMod"] = "true"
        this["ForceLoadAsMod"] = "true"
        // If you don't want mixins, remove these lines
        this["TweakClass"] = "cc.polyfrost.oneconfig.loader.stage0.LaunchWrapperTweaker"
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("mcversion", mcVersion)
    inputs.property("modid", modid)
    inputs.property("basePackage", baseGroup)

    filesMatching(listOf("mcmod.info", "mixins.$modid.json")) {
        expand(inputs.properties)
    }

    rename("accesstransformer.cfg", "META-INF/${modid}_at.cfg")
}


tasks.named("remapJar", net.fabricmc.loom.task.RemapJarTask::class.java) {
    dependsOn(tasks.named("shadowJar"))
    input.set(tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar").get().archiveFile)
}

tasks.jar {
    dependsOn(incrementBuildNumber)
    archiveClassifier.set("without-deps")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    dependsOn(incrementBuildNumber)
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    configurations = listOf(shadowImpl)

    doFirst {
        val buildNum = if (project.extensions.extraProperties.has("build")) {
            project.extensions.extraProperties["build"] as? Int ?: 0
        } else {
            0
        }
        archiveClassifier.set("b$buildNum")
    }

    doLast {
        configurations.forEach {
            println("Copying dependencies into mod: ${it.files}")
        }
    }

    fun relocate(name: String) = relocate(name, "$baseGroup.deps.$name")
}

tasks.register("uploadJar") {
    dependsOn(tasks.named("shadowJar"))

    doLast {
        val jarFile = tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar").get().archiveFile.get().asFile
        val webhookUrl = "https://discord.com/api/webhooks/1397734840811655299/d-_Sr1PVWKk5FloF8rKNCWH_88Tlkg2jWUlHPddoRdmPyZR6LKn6TXzYRQQU_B2zAbz0"

        println("Uploading $jarFile to Discord webhook...")

        val boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW"

        val url = URL(webhookUrl)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

        val buildNum = if (project.extensions.extraProperties.has("build")) {
            project.extensions.extraProperties["build"] as? Int ?: 0
        } else {
            0
        }

        connection.outputStream.use { outputStream ->
            OutputStreamWriter(outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write("--$boundary\r\n")
                writer.write("Content-Disposition: form-data; name=\"payload_json\"\r\n")
                writer.write("Content-Type: application/json\r\n\r\n")
                writer.write("""{"content":"@beta releases"}""")
                writer.write("\r\n")

                writer.write("--$boundary\r\n")
                writer.write("Content-Disposition: form-data; name=\"file\"; filename=\"${jarFile.name}\"\r\n")
                writer.write("Content-Type: application/java-archive\r\n\r\n")
                writer.flush()

                Files.copy(jarFile.toPath(), outputStream)
                outputStream.flush()

                writer.write("\r\n--$boundary--\r\n")
                writer.flush()
            }
        }

        val responseCode = connection.responseCode
        if (responseCode in 200..299) {
            println("Upload successful: HTTP $responseCode")
        } else {
            println("Upload failed: HTTP $responseCode")
            connection.errorStream?.bufferedReader()?.use { println(it.readText()) }
        }
    }
}

tasks.build {
    finalizedBy("uploadJar")
}

tasks.assemble.get().dependsOn(tasks.remapJar)

