import org.gradle.process.ExecOperations

abstract class PrepareServer : DefaultTask() {
    @get:Inject
    abstract val exec: ExecOperations

    @get:Inject
    abstract val files: FileSystemOperations

    @get:Inject
    abstract val archives: ArchiveOperations

    @get:InputFiles
    abstract val templates: ListProperty<Directory>

    @get:Optional
    @get:InputDirectory
    abstract val sharedProject: DirectoryProperty

    @get:Optional
    @get:InputFile
    abstract val accessRules: RegularFileProperty

    @get:Input
    abstract val revision: Property<String>

    @get:Internal
    abstract val checkout: DirectoryProperty

    @get:Internal
    abstract val repository: DirectoryProperty

    @get:Input
    @get:Optional
    abstract val apiRevision: Property<String>

    @get:Input
    abstract val extraImports: Property<String>

    @get:InputFile
    abstract val imports: RegularFileProperty

    @TaskAction
    fun prepare() {
        val dir = checkout.get().asFile
        val layers = templates.get()
        val archive = layers.isNotEmpty()
        val patches = if (archive) "patches" else "paper-server/patches"
        if (!dir.exists()) {
            exec.exec {
                val origin = if (archive) "https://github.com/PaperMC/Paper-archive.git" else repository.get().asFile.absolutePath
                commandLine("git", "clone", "--quiet", if (archive) "--depth=1" else "--local",
                    "--no-checkout", "--revision=${revision.get()}", "-c", "core.longpaths=true", origin, dir)
            }
            exec.exec {
                workingDir(dir)
                commandLine("git", "sparse-checkout", "set", "--no-cone", "/*", "!/$patches/")
            }
            exec.exec {
                workingDir(dir)
                commandLine("git", "checkout", "--quiet", "--detach", revision.get())
            }
        }
        check(dir.resolve(".git/HEAD").readText().trim() == revision.get() && !dir.resolve(patches).exists()) {
            "Unexpected checkout at $dir. Clean the version build directory."
        }
        if (dir.name == "1.17.1") {
            for (name in listOf("build.gradle.kts", "settings.gradle.kts")) {
                val script = dir.resolve(name)
                val content = script.readText()
                val updated = content.replace("https://papermc.io/repo/repository/", "https://repo.papermc.io/repository/")
                if (updated != content) script.writeText(updated)
            }
        }
        val access = dir.resolve("build-data/paper.at")
        val rules = accessRules.orNull?.asFile?.readText()
            ?: access.readLines().dropWhile { it.startsWith('#') }.joinToString("\n", postfix = "\n")
        if (rules != access.readText()) {
            access.writeText(rules)
        }
        if (archive) {
            for (module in listOf("Paper-API", "Paper-Server")) {
                val shared = sharedProject.dir(module.removePrefix("Paper-").lowercase()).get().asFile
                val modules = layers.map { it.dir(module).asFile }
                val destination = dir.resolve(module)
                val snapshot = temporaryDir.resolve("$module.zip")
                exec.exec {
                    workingDir(repository)
                    commandLine("git", "archive", "--format=zip", "--output=$snapshot",
                        "${apiRevision.get()}:${module.lowercase()}/src")
                }
                val overrides = mutableMapOf<String, File?>()
                for (layer in modules) {
                    for (path in layer.resolve("exclude.txt").readLines()) {
                        overrides[path.removePrefix("src/")] = null
                    }
                    val src = layer.resolve("src")
                    src.walkTopDown().filter { it.isFile }.forEach {
                        overrides[it.relativeTo(src).invariantSeparatorsPath] = it
                    }
                }
                shared.walkTopDown().filter { it.isFile }.forEach {
                    overrides["main/java/" + it.relativeTo(shared).invariantSeparatorsPath] = it
                }
                files.sync {
                    into(destination.resolve("src"))
                    from(shared) { into("main/java") }
                    from(archives.zipTree(snapshot)) {
                        exclude("main/java/ca/**")
                        exclude { !it.isDirectory && it.path in overrides }
                    }
                    for (layer in modules) {
                        from(layer.resolve("src")) {
                            exclude { !it.isDirectory && overrides[it.path] != it.file }
                        }
                    }
                }
                files.copy {
                    from(layers.last().file("$module/build.gradle.kts"))
                    into(destination)
                }
            }
        } else if (apiRevision.isPresent) {
            exec.exec {
                workingDir(dir)
                commandLine("git", "restore", "--source=${apiRevision.get()}", "--worktree", "--", "paper-api/src/main")
            }
        }
        dir.resolve("build-data/dev-imports.txt").writeText(imports.get().asFile.readText() + extraImports.get())
    }
}

val mixins = layout.projectDirectory.dir("paper-mixins")
val root = layout.projectDirectory
val toolchains = project(":paper-server").extensions.getByType<JavaToolchainService>()
abstract class VersionBuilds : BuildService<BuildServiceParameters.None>
val builds = gradle.sharedServices.registerIfAbsent("versionBuilds", VersionBuilds::class) {
    maxParallelUsages.set(2)
}
val spigotVersions = listOf("1.21.3", "1.21.1", "1.20.6", "1.20.4", "1.19.4", "1.18.2", "1.17.1")
val previous = mapOf(
    "1.21.3" to "d6c81daebcec6c595dda004bdc13f3cfb305c9ed",
    "1.21.1" to "3cb8529bdbeeec9ff51df2c94e93dbe7e41bb811",
    "1.20.6" to "a4f0f5ccd05592dc9be040d8c17d6795baa7b1b8",
    "1.20.4" to "9de3f75fa2af7c47dc2ed3bcec850b9e245dda21",
    "1.19.4" to "3e933fe49d526b6d5e671cb6314ade7e95d69d86",
    "1.18.2" to "fc9ee65a32622d03a91db39364b6f106cf88335b",
    "1.17.1" to "6625db387ea9fe5296a6c6f984975b387c3089f0",
    "1.21.4" to "d0d0efee028f9c26bacbb14b8c8422adb257baa5",
    "26.3" to "d03ab77e914d61aa060b81646b40ac4221391ba9",
).map { (minecraft, commit) ->
    val archive = minecraft.startsWith("1.")
    val spigot = minecraft in spigotVersions
    val legacy = layout.buildDirectory.dir("versions/$minecraft")
    val prepare = tasks.register<PrepareServer>("prepareServer$minecraft") {
        revision.set(commit)
        extraImports.convention("")
        if (spigot) {
            dependsOn(gradle.includedBuild("paper-mixins").task(":$minecraft:stonecutterGenerateLegacy"))
            sharedProject.set(mixins.dir("versions/$minecraft/build/generated/stonecutter/legacy"))
            templates.set(spigotVersions.take(spigotVersions.indexOf(minecraft) + 1).map { mixins.dir("versions/$it/project") })
            accessRules.set(mixins.file("versions/$minecraft/paper.at"))
        }
        if (archive) {
            apiRevision.set("4ea25cd504497ffe27adae101e2ae6caa649d0e1")
            imports.set(mixins.file("versions/$minecraft/dev-imports.txt"))
        } else {
            imports.set(root.file("build-data/dev-imports.txt"))
            extraImports.set("jline-terminal org/jline/utils/ShutdownHooks.java\n")
        }
        checkout.set(legacy)
        repository.set(root)
    }
    fun JavaExec.runBuild(task: String) {
        dependsOn(prepare)
        workingDir(legacy)
        classpath(legacy.map { it.file("gradle/wrapper/gradle-wrapper.jar") })
        mainClass.set("org.gradle.wrapper.GradleWrapperMain")
        javaLauncher.set(toolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(when {
                !archive -> 25
                minecraft.startsWith("1.21.") || minecraft == "1.20.6" -> 21
                else -> 17
            }))
        })
        usesService(builds)
        jvmArgs("--enable-native-access=ALL-UNNAMED")
        args(task, "--max-workers=3",
            "--no-configuration-cache", "--init-script", mixins.file("init.gradle.kts").asFile,
            "-PpaperMixins=${mixins.asFile}")
    }
    val sources = if (spigot) {
        tasks.register<JavaExec>("decompileServer$minecraft") {
            val decompiled = legacy.map { it.file(".gradle/caches/paperweight/taskCache/decompileJar.jar") }
            onlyIf { !decompiled.get().asFile.isFile }
            runBuild("decompileJar")
        }
    } else prepare
    tasks.register<JavaExec>("createPaperclipJar$minecraft") {
        dependsOn(sources, gradle.includedBuild("paper-mixins").task(":$minecraft:stonecutterGenerate"))
        runBuild(when {
            minecraft == "1.17.1" -> "mojangMappedPaperclipJar"
            archive -> "createMojmapPaperclipJar"
            else -> "createPaperclipJar"
        })
    }
}
val classic = listOf("1.16.5", "1.15.2", "1.14.4", "1.13.2", "1.12.2", "1.11.2", "1.10.2", "1.9.4", "1.8.8").map { minecraft ->
    tasks.register<JavaExec>("createPaperclipJar$minecraft") {
        dependsOn(gradle.includedBuild("paper-mixins").task(":$minecraft:stonecutterGenerate"))
        workingDir(root)
        classpath(root.file("gradle/wrapper/gradle-wrapper.jar"))
        mainClass.set("org.gradle.wrapper.GradleWrapperMain")
        usesService(builds)
        jvmArgs("--enable-native-access=ALL-UNNAMED")
        args("-p", "paper-mixins/classic", "-Pminecraft=$minecraft", "createPaperclipJar",
            "--project-cache-dir", root.dir("build/versions/$minecraft/.gradle").asFile,
            "--no-configuration-cache", "--max-workers=2")
    }
}
val current = tasks.register("createPaperclipJar${providers.gradleProperty("mcVersion").get()}") {
    dependsOn(":paper-server:createPaperclipJar")
}

tasks.register("buildAll") {
    group = "build"
    description = "Build Paperclip jars for every supported Minecraft version"
    dependsOn(previous, classic, current)
}
