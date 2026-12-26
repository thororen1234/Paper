import org.gradle.process.ExecOperations

abstract class PrepareServer : DefaultTask() {
    @get:Inject
    abstract val exec: ExecOperations

    @get:Input
    abstract val revision: Property<String>

    @get:Internal
    abstract val checkout: DirectoryProperty

    @get:Internal
    abstract val repository: DirectoryProperty

    @get:InputFile
    abstract val imports: RegularFileProperty

    @TaskAction
    fun prepare() {
        val dir = checkout.get().asFile
        if (!dir.exists()) {
            exec.exec {
                commandLine("git", "clone", "--quiet", "--local", "--no-checkout", "--revision=${revision.get()}",
                    "-c", "core.longpaths=true", repository.get().asFile, dir)
            }
            exec.exec {
                workingDir(dir)
                commandLine("git", "sparse-checkout", "set", "--no-cone", "/*", "!/paper-server/patches/")
            }
            exec.exec {
                workingDir(dir)
                commandLine("git", "checkout", "--quiet", "--detach", revision.get())
            }
        }
        check(dir.resolve(".git/HEAD").readText().trim() == revision.get() && !dir.resolve("paper-server/patches").exists()) {
            "Unexpected checkout at $dir. Clean the version build directory."
        }
        val access = dir.resolve("build-data/paper.at")
        val rules = access.readLines().dropWhile { it.startsWith('#') }.joinToString("\n", postfix = "\n")
        if (rules != access.readText()) {
            access.writeText(rules)
        }
        dir.resolve("build-data/dev-imports.txt").writeText(
            imports.get().asFile.readText() + "jline-terminal org/jline/utils/ShutdownHooks.java\n"
        )
    }
}

val mixins = layout.projectDirectory.dir("paper-mixins")
val root = layout.projectDirectory
val legacy = layout.buildDirectory.dir("versions/26.3")
val prepare = tasks.register<PrepareServer>("prepareServer26.3") {
    revision.set("d03ab77e914d61aa060b81646b40ac4221391ba9")
    imports.set(root.file("build-data/dev-imports.txt"))
    checkout.set(legacy)
    repository.set(root)
}
val previous = tasks.register<JavaExec>("createPaperclipJar26.3") {
    dependsOn(prepare, gradle.includedBuild("paper-mixins").task(":26.3:stonecutterGenerate"))
    workingDir(legacy)
    classpath(legacy.map { it.file("gradle/wrapper/gradle-wrapper.jar") })
    mainClass.set("org.gradle.wrapper.GradleWrapperMain")
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    args("createPaperclipJar", "--no-configuration-cache", "--init-script", mixins.file("init.gradle.kts").asFile,
        "-PpaperMixins=${mixins.asFile}")
}
val current = tasks.register("createPaperclipJar${providers.gradleProperty("mcVersion").get()}") {
    dependsOn(":paper-server:createPaperclipJar")
}

tasks.register("buildAll") {
    group = "build"
    description = "Build Paperclip jars for every supported Minecraft version"
    dependsOn(previous, current)
}
