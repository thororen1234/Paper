import org.gradle.process.ExecOperations

abstract class PrepareServer : DefaultTask() {
    @get:Inject
    abstract val exec: ExecOperations

    @get:Inject
    abstract val files: FileSystemOperations

    @get:Inject
    abstract val archives: ArchiveOperations

    @get:Optional
    @get:InputDirectory
    abstract val template: DirectoryProperty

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
        val archive = template.isPresent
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
        val access = dir.resolve("build-data/paper.at")
        val rules = accessRules.orNull?.asFile?.readText()
            ?: access.readLines().dropWhile { it.startsWith('#') }.joinToString("\n", postfix = "\n")
        if (rules != access.readText()) {
            access.writeText(rules)
        }
        if (archive) {
            for (module in listOf("Paper-API", "Paper-Server")) {
                val source = template.dir(module).get().asFile
                val destination = dir.resolve(module)
                val snapshot = temporaryDir.resolve("$module.zip")
                exec.exec {
                    workingDir(repository)
                    commandLine("git", "archive", "--format=zip", "--output=$snapshot",
                        "${apiRevision.get()}:${module.lowercase()}/src")
                }
                val overrides = source.resolve("src")
                val excluded = source.resolve("exclude.txt").readLines().map { it.removePrefix("src/") }
                files.sync {
                    into(destination.resolve("src"))
                    from(archives.zipTree(snapshot)) {
                        exclude(excluded)
                        exclude("main/java/ca/**")
                        exclude { !it.isDirectory && overrides.resolve(it.path).exists() }
                    }
                    from(overrides)
                }
                files.copy {
                    from(source.resolve("build.gradle.kts"))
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
val previous = mapOf(
    "1.21.3" to "d6c81daebcec6c595dda004bdc13f3cfb305c9ed",
    "1.21.4" to "d0d0efee028f9c26bacbb14b8c8422adb257baa5",
    "26.3" to "d03ab77e914d61aa060b81646b40ac4221391ba9",
).map { (minecraft, commit) ->
    val archive = minecraft.startsWith("1.21.")
    val spigot = minecraft == "1.21.3"
    val legacy = layout.buildDirectory.dir("versions/$minecraft")
    val prepare = tasks.register<PrepareServer>("prepareServer$minecraft") {
        revision.set(commit)
        extraImports.convention("")
        if (spigot) {
            template.set(mixins.dir("versions/$minecraft/project"))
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
            languageVersion.set(JavaLanguageVersion.of(if (archive) 21 else 25))
        })
        jvmArgs("--enable-native-access=ALL-UNNAMED")
        args(task,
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
        runBuild(if (archive) "createMojmapPaperclipJar" else "createPaperclipJar")
    }
}
val current = tasks.register("createPaperclipJar${providers.gradleProperty("mcVersion").get()}") {
    dependsOn(":paper-server:createPaperclipJar")
}

tasks.register("buildAll") {
    group = "build"
    description = "Build Paperclip jars for every supported Minecraft version"
    dependsOn(previous, current)
}
