import java.util.Properties
import java.util.jar.JarFile

gradle.afterProject {
    if (path != ":paper-server") return@afterProject

    val root = file(providers.gradleProperty("paperMixins").get())
    apply(from = root.resolve("resources.gradle.kts"))
    val targets = Properties().apply {
        root.resolve("targets.properties").inputStream().use { load(it) }
    }.stringPropertyNames().sorted()
    val sources = extensions.getByType<SourceSetContainer>()
    val main = sources.getByName("main")
    val mixins = sources.create("paperMixins") {
        java.setSrcDirs(listOf(root.resolve("src/main/java"), root.resolve("src/transformer/java")))
        resources.setSrcDirs(listOf(root.resolve("src/main/resources"), root.resolve("src/transformer/resources")))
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
    val toolchains = extensions.getByType<JavaToolchainService>()
    val transform = tasks.register<JavaExec>("applyMixins") {
        classpath = mixins.runtimeClasspath
        mainClass.set("io.papermc.paper.transformer.Transform")
        javaLauncher.set(toolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        })
        args(classes.get().asFile, output.get().asFile)
        args(targets)
        outputs.dir(output)
    }
    tasks.named<Jar>("jar") {
        dependsOn(transform)
        val paths = targets.map { it.replace('.', '/') + ".class" }.toSet()
        eachFile {
            if (path in paths && file.startsWith(classes.get().asFile)) exclude()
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
            JarFile(archiveFile.get().asFile).use { jar ->
                for (path in paths) {
                    val expected = output.get().file(path).asFile.readBytes()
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
}
