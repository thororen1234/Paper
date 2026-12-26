import java.util.jar.JarFile

val root = providers.gradleProperty("paperMixins").map { file(it) }.getOrElse(rootProject.file("paper-mixins"))
apply(from = root.resolve("resources.gradle.kts"))
val minecraft = providers.gradleProperty("mcVersion").get()
val archive = minecraft.startsWith("1.")
val spigot = archive && minecraft != "1.21.4"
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

val compiler = tasks.named<JavaCompile>(structural.compileJavaTaskName)
val included = version.resolve("shared.txt").takeIf { it.exists() }
val paths = buildSet {
    val dirs = mutableListOf(local.resolve("transforms"))
    if (included == null) {
        dirs.add(root.resolve("src/main/transforms"))
    } else {
        for (path in included.readLines()) {
            val source = path.removePrefix("legacy/")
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
        from(zipTree(rootProject.tasks.named("decompileJar").map { it.outputs.files.singleFile })) {
            include(paths)
            include("**/package-info.java")
            include(targets.map { it.replace('.', '/') + ".java" })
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

val mixins = sources.create("paperMixins") {
    java.setSrcDirs(listOf(sharedSources("java"), local.resolve("java"), root.resolve("src/transformer/java")))
    resources.setSrcDirs(listOf(sharedSources("resources"), local.resolve("resources"), root.resolve("src/transformer/resources")))
    if (archive) resources.srcDir(legacy.resolve("resources"))
    compileClasspath += main.output + main.compileClasspath
    runtimeClasspath += main.runtimeClasspath
}
repositories.exclusiveContent {
    forRepository { repositories.maven("https://maven.fabricmc.net/") }
    filter { includeModule("net.fabricmc", "sponge-mixin") }
}
val library = configurations.create("mixinLibrary") {
    isTransitive = false
}
dependencies.add(library.name, "net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
configurations.getByName(mixins.implementationConfigurationName).extendsFrom(library)
tasks.named<JavaCompile>(mixins.compileJavaTaskName) {
    options.compilerArgs.add("-proc:none")
}

val classes = tasks.named<JavaCompile>("compileJava").flatMap { it.destinationDirectory }
val output = layout.buildDirectory.dir("transformed")
val transform = tasks.register<JavaExec>("applyMixins") {
    classpath = mixins.runtimeClasspath
    mainClass.set("io.papermc.paper.transformer.Transform")
    javaLauncher.set(launcher)
    args(classes.get().asFile, output.get().asFile)
    args(targets)
    outputs.dir(output)
}
tasks.named<Jar>("jar") {
    dependsOn(transform)
    val originalDir = classes.get().asFile
    val transformedDir = output.get().asFile
    val result = archiveFile
    val paths = targets.map { it.replace('.', '/') + ".class" }.toSet()
    eachFile {
        if (path in paths && file.startsWith(originalDir)) exclude()
    }
    from(output) { include(paths) }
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
                check(jar.getInputStream(entry).use { it.readBytes() }.contentEquals(expected)) {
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
