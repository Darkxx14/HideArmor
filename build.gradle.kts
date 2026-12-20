import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import net.minecrell.pluginyml.paper.PaperPluginDescription
import xyz.jpenilla.runpaper.task.RunServer
import xyz.jpenilla.runtask.task.AbstractRun

plugins {
    java
    alias(libs.plugins.run.paper)
    alias(libs.plugins.plugin.yml)
    alias(libs.plugins.shadow)
}

val hideArmorGroup: String by project
val hideArmorVersion: String by project

group = hideArmorGroup
version = hideArmorVersion

val buildVersion = BuildInformation.version(project)
val commitShort = BuildInformation.commitShort()

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
    maven("https://repo.extendedclip.com/releases/")
}

dependencies {
    annotationProcessor(libs.lombok)
    compileOnly(libs.lombok)

    compileOnly(libs.paper.api)
    compileOnly(libs.packetevents.spigot) { isTransitive = false }
    compileOnly(libs.packetevents.api) { isTransitive = false }
    compileOnly(libs.packetevents.netty) { isTransitive = false }
    compileOnly(libs.placeholder.api) { isTransitive = false }

    paperLibrary(libs.caffeine)
    paperLibrary(libs.cloud.paper)
    paperLibrary(libs.cloud.annotations)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.withType<AbstractArchiveTask>().configureEach {
    archiveVersion.set(buildVersion)
    archiveClassifier.set(commitShort)
}

tasks.shadowJar {
    archiveClassifier.set(commitShort)
}

tasks.jar {
    enabled = false
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}

val plugins = runPaper.downloadPluginsSpec {
    modrinth("packetevents", "2.14.0+spigot")
    modrinth("placeholderapi", "2.11.7")
}

tasks.withType<RunServer>().configureEach {
    minecraftVersion("1.21.11")
    downloadPlugins.from(plugins)
}

tasks.named<RunServer>("runServer") {
    runDirectory.set(layout.projectDirectory.dir("servers/paper"))
}

@Suppress("UnstableApiUsage")
tasks.withType<AbstractRun>().configureEach {
    javaLauncher = javaToolchains.launcherFor {
        vendor = JvmVendorSpec.JETBRAINS
        languageVersion = JavaLanguageVersion.of(21)
    }

    jvmArgs(
        "-XX:+AllowEnhancedClassRedefinition",
        "-Dnet.kyori.ansi.colorLevel=truecolor"
    )
}

paper {
    name = "HideArmor"
    version = "$buildVersion-$commitShort"
    apiVersion = "1.21.11"

    description = "Hide your armor and show off your skin"
    authors = listOf("darkxx")

    main = "com.rainbowsmp.hidearmor.HideArmorPlugin"
    loader = "com.rainbowsmp.hidearmor.loader.HideArmorLibraryLoader"

    generateLibrariesJson = true

    serverDependencies {
        register("packetevents") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = true
        }
        register("PlaceholderAPI") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = false
        }
    }

    permissions {
        register("hidearmor.use") {
            default = BukkitPluginDescription.Permission.Default.TRUE
        }
        register("hidearmor.reload") {
            default = BukkitPluginDescription.Permission.Default.OP
        }
        register("hidearmor.bypass_cooldown") {
            default = BukkitPluginDescription.Permission.Default.OP
        }
    }
}

tasks.generatePaperPluginDescription {
    useDefaultCentralProxy()
}
