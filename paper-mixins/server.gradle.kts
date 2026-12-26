import java.util.jar.JarFile

val root = providers.gradleProperty("paperMixins").map { file(it) }.getOrElse(rootProject.file("paper-mixins"))
apply(from = root.resolve("resources.gradle.kts"))
val minecraft = providers.gradleProperty("mcVersion").get()
val archive = minecraft.startsWith("1.")
val spigot = archive && minecraft != "1.21.4"
val shadow = spigot && !minecraft.startsWith("1.21.") && minecraft != "1.20.6"
val targets = root.resolve("targets.txt").readLines().filter(String::isNotBlank)
    .filterNot { archive && it == "net.minecraft.world.effect.MobEffect" }
val sources = extensions.getByType<SourceSetContainer>()
val main = sources.getByName("main")
val launcher = extensions.getByType<JavaToolchainService>().launcherFor {
    languageVersion.set(JavaLanguageVersion.of(if (archive) 21 else 25))
}

val version = root.resolve("versions/$minecraft")
val local = version.resolve("src/main")
val shared = version.resolve("build/generated/stonecutter/main")
val legacy = version.resolve("build/generated/stonecutter/legacy")
fun sharedSources(name: String) = files(shared.resolve(name)).apply {
    if (!providers.gradleProperty("paperMixins").isPresent) {
        builtBy(gradle.includedBuild("paper-mixins").task(":$minecraft:stonecutterGenerate"))
    }
}
val structural = sources.create("structural") {
    java.setSrcDirs(listOf(sharedSources("transforms"), local.resolve("transforms"), root.resolve("src/structural/java")))
    if (archive) java.srcDir(legacy.resolve("transforms"))
}
dependencies.add(structural.compileOnlyConfigurationName, "org.jspecify:jspecify:1.0.0")

tasks.withType<Checkstyle>().matching { it.name == "checkstyleStructural" }.configureEach {
    setSource(root.resolve("src/structural/java"))
}

val compiler = tasks.named<JavaCompile>(structural.compileJavaTaskName) {
    if (shadow) {
        javaCompiler.set(project.extensions.getByType<JavaToolchainService>().compilerFor {
            languageVersion.set(JavaLanguageVersion.of(21))
        })
        options.release.set(21)
    }
}
val included = version.resolve("shared.txt").takeIf { it.exists() }
val paths = mutableSetOf<String>().apply {
    val dirs = mutableListOf(local.resolve("transforms"))
    if (included == null) {
        dirs.add(root.resolve("src/main/transforms"))
    } else {
        for (path in included.readLines()) {
            val relative = path.removePrefix("legacy/")
            val source = if (relative.startsWith("1.")) relative.substringAfter('/') else relative
            if (source.startsWith("transforms/")) add(source.removePrefix("transforms/"))
        }
    }
    for (dir in dirs) {
        fileTree(dir).matching { include("**/*.java") }.files.mapTo(this) { it.relativeTo(dir).invariantSeparatorsPath }
    }
}
val vanilla = if (spigot) {
    apply(from = root.resolve("spigot.gradle.kts"))
    tasks.named<Sync>("prepareSpigotSources") {
        val decompiled = rootProject.tasks.named("decompileJar").map { it.outputs.files.singleFile }
        val required = paths + targets.map { it.replace('.', '/') + ".java" }
        inputs.file(decompiled)
        inputs.property("required", required)
        doLast {
            JarFile(decompiled.get()).use { jar ->
                for (entry in jar.entries()) {
                    if (entry.name !in required && !entry.name.endsWith("/package-info.java")) continue
                    val file = destinationDir.resolve(entry.name)
                    require(file.normalize().startsWith(destinationDir))
                    if (!file.exists()) {
                        file.parentFile.mkdirs()
                        jar.getInputStream(entry).use { input -> file.outputStream().use { input.copyTo(it) } }
                    }
                }
            }
        }
    }
} else {
    tasks.named("setupMacheSources") {
        (property("atFile") as RegularFileProperty).set(rootProject.file("build-data/paper.at"))
    }
    tasks.named(if (archive) "setupMacheSources" else "extractMacheSources")
}
val generated = layout.buildDirectory.dir("generated/minecraft")
val generate = tasks.register<JavaExec>("generateMinecraftSources") {
    dependsOn(vanilla, compiler)
    classpath = structural.runtimeClasspath
    mainClass.set("io.papermc.paper.structural.Generate")
    javaLauncher.set(launcher)
    maxHeapSize = "1G"
    val input = vanilla.get().outputs.files.singleFile
    val recipes = compiler.get().destinationDirectory.get().dir("io/papermc/paper/transforms")
    inputs.dir(input)
    outputs.dir(generated)
    args(minecraft, input, recipes.asFile, generated.get().asFile)
}
val server = project
gradle.projectsEvaluated {
    val base = vanilla.get().outputs.files.singleFile
    val selected = paths
    main.java.setSrcDirs(main.java.srcDirs - server.file("src/minecraft/java"))
    main.java.srcDir(vanilla)
    main.java.srcDir(generate)
    main.java.srcDir(sharedSources("server"))
    main.java.srcDir(local.resolve("server"))
    if (archive) main.java.srcDir(legacy.resolve("server"))
    val result = generated.get().asFile
    val extracted = version
    server.tasks.withType<Checkstyle>().matching { it.name == "checkstyleMain" }.configureEach {
        exclude { it.file.startsWith(base) || it.file.startsWith(result) || it.file.startsWith(extracted) }
    }
    main.java.exclude {
        !it.isDirectory && ((it.file.startsWith(base) && it.path in selected) ||
            (it.file.startsWith(result) && it.path !in selected))
    }
}

val classes = tasks.named<JavaCompile>("compileJava").flatMap { it.destinationDirectory }
val mixins = sources.create("paperMixins") {
    java.setSrcDirs(listOf(sharedSources("java"), local.resolve("java"), root.resolve("src/transformer/java")))
    resources.setSrcDirs(listOf(sharedSources("resources"), local.resolve("resources"), root.resolve("src/transformer/resources")))
    if (archive) resources.srcDir(legacy.resolve("resources"))
    compileClasspath += files(classes) + main.compileClasspath
    runtimeClasspath += files(classes, main.output.resourcesDir) + configurations.getByName(main.runtimeClasspathConfigurationName)
}
repositories.exclusiveContent {
    forRepository { repositories.maven("https://maven.fabricmc.net/") }
    filter { includeModule("net.fabricmc", "sponge-mixin") }
}
dependencies.add(mixins.compileOnlyConfigurationName, "org.jspecify:jspecify:1.0.0")
val library = configurations.create("mixinLibrary") {
    isTransitive = false
}
dependencies.add(library.name, "net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
configurations.getByName(mixins.implementationConfigurationName).extendsFrom(library)
tasks.named<JavaCompile>(mixins.compileJavaTaskName) {
    options.compilerArgs.add("-proc:none")
}

val output = layout.buildDirectory.dir("transformed")
val transform = tasks.register<JavaExec>("applyMixins") {
    dependsOn("processResources")
    classpath = mixins.runtimeClasspath
    mainClass.set("io.papermc.paper.transformer.Transform")
    javaLauncher.set(launcher)
    args(classes.get().asFile, output.get().asFile)
    args(targets)
    outputs.dir(output)
}
if (shadow) {
    val merged = tasks.register<Sync>("mergeMixinClasses") {
        dependsOn(transform)
        into(layout.buildDirectory.dir("mixedClasses"))
        from(output)
        from(classes) { exclude(targets.map { it.replace('.', '/') + ".class" }) }
    }
    (main.output.classesDirs as ConfigurableFileCollection).setFrom(merged)
}
tasks.withType<Jar>().matching { it.name == "jar" || (shadow && it.name == "shadowJar") }.configureEach {
    dependsOn(transform)
    val originalDir = classes.get().asFile
    val transformedDir = output.get().asFile
    val result = archiveFile
    val paths = targets.map { it.replace('.', '/') + ".class" }.toSet()
    val relocated = name == "shadowJar"
    if (!shadow) {
        eachFile {
            if (path in paths && file.startsWith(originalDir)) exclude()
        }
        from(output) { include(paths) }
    }
    val callbacks = listOf("Cancellable", "CallbackInfo", "CancellationException").map {
        "org/spongepowered/asm/mixin/injection/callback/$it.class"
    }
    from(provider { zipTree(library.singleFile) }) {
        include(callbacks + "LICENSE.txt")
        rename("LICENSE.txt", "LICENSE-mixin.txt")
    }
    doLast {
        JarFile(result.get().asFile).use { jar ->
            for (path in paths) {
                val expected = transformedDir.resolve(path).readBytes()
                val entry = checkNotNull(jar.getEntry(path)) { "Missing $path" }
                val bytes = jar.getInputStream(entry).use { it.readBytes() }
                check(if (relocated) bytes.toString(Charsets.ISO_8859_1).contains("MixinMerged") else bytes.contentEquals(expected)) {
                    "Server jar contains the wrong bytecode for $path"
                }
            }
            for (path in callbacks) {
                check(jar.getEntry(path) != null) { "Missing $path" }
            }
        }
    }
}

val serverJar = tasks.named<Jar>("jar")
val testServer = if (archive) {
    tasks.register<Sync>("unpackTestServer") {
        from(zipTree(serverJar.flatMap { it.archiveFile }))
        into(layout.buildDirectory.dir("test-server"))
    }
} else {
    serverJar
}
tasks.named<Test>("test") {
    classpath = files(sources.getByName("test").output, testServer, configurations.getByName("testRuntimeClasspath"))
}
