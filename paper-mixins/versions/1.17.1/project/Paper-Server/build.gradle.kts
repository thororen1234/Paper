import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer
import com.github.jengelman.gradle.plugins.shadow.transformers.Transformer
import io.papermc.paperweight.tasks.BaseTask
import io.papermc.paperweight.util.*
import shadow.org.apache.logging.log4j.core.config.plugins.processor.PluginProcessor.PLUGIN_CACHE_FILE
import java.nio.file.Files
import java.util.Locale

plugins {
    java
    `maven-publish`
    id("com.github.johnrengelman.shadow")
}

dependencies {
    implementation(project(":Paper-API"))
    implementation(project(":Paper-MojangAPI"))
    // Paper start
    implementation("org.jline:jline-terminal-jansi:3.21.0")
    implementation("net.minecrell:terminalconsoleappender:1.3.0")
    /*
          Required to add the missing Log4j2Plugins.dat file from log4j-core
          which has been removed by Mojang. Without it, log4j has to classload
          all its classes to check if they are plugins.
          Scanning takes about 1-2 seconds so adding this speeds up the server start.
     */
    implementation("org.apache.logging.log4j:log4j-core:2.17.1") // Paper - implementation
    annotationProcessor("org.apache.logging.log4j:log4j-core:2.17.1") // Paper - Needed to generate meta for out hex color converter plugin
    // Paper end
    implementation("org.apache.logging.log4j:log4j-iostreams:2.17.1") // Paper
    implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.17.1") // Paper
    implementation("org.apache.logging.log4j:log4j-api:2.17.1") // Paper
    implementation("org.ow2.asm:asm:9.2")
    implementation("org.ow2.asm:asm-commons:9.2") // Paper - ASM event executor generation
    implementation("com.googlecode.json-simple:json-simple:1.1.1") {
        // This includes junit transitively for whatever reason
        isTransitive = false
    }
    runtimeOnly("org.xerial:sqlite-jdbc:3.34.0")
    runtimeOnly("mysql:mysql-connector-java:8.0.23") // Paper
    runtimeOnly("com.lmax:disruptor:3.4.4") // Paper

    runtimeOnly("org.apache.maven:maven-resolver-provider:3.8.1")
    runtimeOnly("org.apache.maven.resolver:maven-resolver-connector-basic:1.7.0")
    runtimeOnly("org.apache.maven.resolver:maven-resolver-transport-http:1.7.0")

    implementation("io.netty:netty-all:4.1.65.Final") // Paper

    implementation("net.fabricmc:mapping-io:0.3.0") // Paper - needed to read mappings for stacktrace deobfuscation
    implementation("com.velocitypowered:velocity-native:1.1.0-SNAPSHOT") // Paper

    testImplementation("io.github.classgraph:classgraph:4.8.47") // Paper - mob goal test
    testImplementation("junit:junit:4.13.1")
    testImplementation("org.hamcrest:hamcrest-library:1.3")
}

tasks.jar {
    archiveClassifier.set("dev")

    manifest {
        val git = Git(rootProject.layout.projectDirectory.path)
        val gitHash = git("rev-parse", "--short=7", "HEAD").getText().trim()
        val implementationVersion = System.getenv("BUILD_NUMBER") ?: "\"$gitHash\""
        val date = git("show", "-s", "--format=%ci", gitHash).getText().trim() // Paper
        val gitBranch = git("rev-parse", "--abbrev-ref", "HEAD").getText().trim() // Paper
        attributes(
            "Main-Class" to "org.bukkit.craftbukkit.Main",
            "Implementation-Title" to "CraftBukkit",
            "Implementation-Version" to "git-Paper-$implementationVersion",
            "Implementation-Vendor" to date, // Paper
            "Specification-Title" to "Bukkit",
            "Specification-Version" to project.version,
            "Specification-Vendor" to "Bukkit Team",
            "Multi-Release" to "true", // Paper
            "Git-Branch" to gitBranch, // Paper
            "Git-Commit" to gitHash, // Paper
        )
        for (tld in setOf("net", "com", "org")) {
            attributes("$tld/bukkit", "Sealed" to true)
        }
    }
}

publishing {
    publications.create<MavenPublication>("maven") {
        artifactId = rootProject.name.toLowerCase(Locale.ENGLISH)
        artifact(tasks.reobfJar) {
            classifier = null
        }
        artifact(tasks.shadowJar)
    }
}

relocation {
    // Order matters here - e.g. craftbukkit proper must be relocated before any of the libs are relocated into the cb package
    val packageVersion = "1_17_R1"
    relocate("org.bukkit.craftbukkit" to "org.bukkit.craftbukkit.v$packageVersion") {
        exclude("org.bukkit.craftbukkit.Main*")
    }

    fun cb(pack: String) = "org.bukkit.craftbukkit.libs.$pack"

    relocate("org.jline:jline-terminal-jansi", "org.jline" to cb("jline"))
    sequenceOf(
        "net.fabricmc:mapping-io" to "net.fabricmc.mappingio", // Paper
        "commons-codec:commons-codec" to "org.apache.commons.codec",
        "commons-io:commons-io" to "org.apache.commons.io",
        //"it.unimi.dsi:fastutil" to "it.unimi", // Paper - don't relocate fastutil
        "org.apache.commons:commons-lang3" to "org.apache.commons.lang3",
        "org.ow2.asm:asm" to "org.objectweb.asm"
    ).forEach { (owner, pack) ->
        relocate(owner, pack to cb(pack))
    }

    // runtimeOnly dependencies don't need an owner attached
    // owner is used for dev bundle generation, runtimeOnly deps are not included in dev bundle
    sequenceOf(
        "org.apache.http",
        "org.apache.maven",
        "org.codehaus.plexus",
        "org.eclipse.aether",
        "org.eclipse.sisu"
    ).forEach { pack ->
        relocate(pack to cb(pack))
    }
}

val generatePom = tasks.named<GenerateMavenPom>("generatePomFileForMavenPublication")

tasks.shadowJar {
    archiveClassifier.set("mojang-mapped")

    // Needed for Paperclip's install to maven local feature
    from(generatePom) {
        into("META-INF/maven/io.papermc.paper/paper")
        rename { "pom.xml" }
    }

    for (relocation in relocation.relocations.get()) {
        relocate(relocation.fromPackage, relocation.toPackage) {
            for (exclude in relocation.excludes) {
                exclude(exclude)
            }
        }
    }
    mergeServiceFiles()
    transform(ModifiedLog4j2PluginsCacheFileTransformer::class.java)
}

// Paper start - include reobf mappings in jar for stacktrace deobfuscation
abstract class IncludeMappings : BaseTask() {
    @get:InputFile
    abstract val inputJar: RegularFileProperty

    @get:InputFile
    abstract val mappings: RegularFileProperty

    @get:OutputFile
    abstract val outputJar: RegularFileProperty

    override fun init() {
        super.init()
        outputJar.convention(defaultOutput())
    }

    @TaskAction
    private fun addMappings() {
        outputJar.get().asFile.parentFile.mkdirs()
        inputJar.get().asFile.copyTo(outputJar.get().asFile, overwrite = true)
        outputJar.get().path.openZip().use { fs ->
            val dir = fs.getPath("META-INF/mappings/")
            Files.createDirectories(dir)
            val target = dir.resolve("reobf.tiny")
            Files.copy(mappings.path, target)
        }
    }
}

val includeMappings = tasks.register<IncludeMappings>("includeMappings") {
    inputJar.set(tasks.fixJarForReobf.flatMap { it.outputJar })
    mappings.set(tasks.reobfJar.flatMap { it.mappingsFile })
}

tasks.reobfJar {
    inputJar.set(includeMappings.flatMap { it.outputJar })
}
// Paper end - include reobf mappings in jar for stacktrace deobfuscation

tasks.test {
    exclude("org/bukkit/craftbukkit/inventory/ItemStack*Test.class")
}

fun TaskContainer.registerRunTask(
    name: String, block: JavaExec.() -> Unit
): TaskProvider<JavaExec> = register<JavaExec>(name) {
    group = "paper"
    standardInput = System.`in`
    workingDir = rootProject.layout.projectDirectory.dir(
        providers.gradleProperty("runWorkDir").forUseAtConfigurationTime().orElse("run")
    ).get().asFile

    if (rootProject.childProjects["test-plugin"] != null) {
        val testPluginJar = rootProject.project(":test-plugin").tasks.jar.flatMap { it.archiveFile }
        inputs.file(testPluginJar)
        args("-add-plugin=${testPluginJar.get().asFile.absolutePath}")
    }

    args("--nogui")
    systemProperty("net.kyori.adventure.text.warnWhenLegacyFormattingDetected", true)
    if (project.hasProperty("disableWatchdog")) {
        systemProperty("disable.watchdog", true)
    }
    doFirst {
        workingDir.mkdirs()
    }
    javaLauncher.set(project.javaToolchains.defaultJavaLauncher(project))
    block(this)
}

tasks.registerRunTask("runShadow") {
    description = "Spin up a test server from the shadowJar archiveFile"
    classpath(tasks.shadowJar.flatMap { it.archiveFile })
}

tasks.registerRunTask("runReobf") {
    description = "Spin up a test server from the reobfJar output jar"
    classpath(tasks.reobfJar.flatMap { it.outputJar })
}

tasks.registerRunTask("runDev") {
    description = "Spin up a non-shaded non-remapped test server"
    classpath = java.sourceSets.main.get().runtimeClasspath
    mainClass.set("org.bukkit.craftbukkit.Main")
}

class ModifiedLog4j2PluginsCacheFileTransformer : Transformer by Log4j2PluginsCacheFileTransformer() {
    override fun canTransformResource(element: FileTreeElement): Boolean {
        return PLUGIN_CACHE_FILE == element.name || element.name == "Log4j2Plugins.dat"
    }
}
