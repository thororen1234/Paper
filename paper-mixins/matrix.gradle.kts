import java.io.ByteArrayOutputStream
import java.util.Properties
import org.gradle.process.ExecOperations

abstract class PrepareMixins : DefaultTask() {
    @get:Inject
    abstract val exec: ExecOperations

    @get:Input
    abstract val revision: Property<String>

    @get:InputFile
    abstract val targets: RegularFileProperty

    @get:Internal
    abstract val checkout: DirectoryProperty

    @get:Internal
    abstract val repository: DirectoryProperty

    @TaskAction
    fun prepare() {
        val dir = checkout.get().asFile
        if (!dir.exists()) {
            exec.exec {
                commandLine("git", "clone", "--quiet", "--local", "--revision=${revision.get()}",
                    "-c", "core.longpaths=true", repository.get().asFile, dir)
            }
        }
        check(dir.resolve(".git/HEAD").readText().trim() == revision.get()) {
            "Unexpected checkout at $dir. Clean the matrix build directory."
        }
        val patches = Properties()
        targets.get().asFile.inputStream().use { patches.load(it) }
        val paths = patches.stringPropertyNames().associateWith {
            "paper-server/patches/sources/${it.replace('.', '/')}.java.patch"
        }
        val removed = ByteArrayOutputStream()
        exec.exec {
            workingDir(dir)
            commandLine("git", "diff", "--name-only", "--diff-filter=D", "HEAD", "--", "paper-server/patches")
            standardOutput = removed
        }
        for (path in removed.toString().lineSequence().filter { it.isNotBlank() }) {
            check(path in paths.values) { "Unexpected missing patch $path in $dir. Clean the matrix build directory." }
        }
        for ((name, path) in paths) {
            val hash = ByteArrayOutputStream()
            exec.exec {
                workingDir(dir)
                commandLine("git", "rev-parse", "HEAD:$path")
                standardOutput = hash
            }
            check(hash.toString().trim() == patches.getProperty(name)) {
                "Review the changed patch for $name before replacing it"
            }
            val patch = dir.resolve(path)
            if (patch.exists()) {
                exec.exec {
                    workingDir(dir)
                    commandLine("git", "diff", "--quiet", "HEAD", "--", path)
                }
                check(patch.delete()) { "Could not remove $patch" }
            }
        }
    }
}

val versions = mapOf(
    "26.3" to "d03ab77e914d61aa060b81646b40ac4221391ba9",
    "26.4.1" to "2f41c8a75997fae4a1195aed684acedab2a017c4",
)
val buildAll = tasks.register("buildAll") {
    group = "build"
    description = "Build Paperclip jars with shared mixins for every pinned Paper revision"
}
val mixins = layout.projectDirectory.dir("paper-mixins")
val root = layout.projectDirectory
for ((version, commit) in versions) {
    val dir = layout.buildDirectory.dir("matrix/$version")
    val prepare = tasks.register<PrepareMixins>("prepareMixins$version") {
        revision.set(commit)
        targets.set(mixins.file("targets.properties"))
        checkout.set(dir)
        repository.set(root)
    }
    var previous: TaskProvider<out Task> = prepare
    for (phase in listOf("applyPatches", "createPaperclipJar")) {
        val dependency = previous
        previous = tasks.register<JavaExec>("$phase$version") {
            dependsOn(dependency)
            workingDir(dir)
            classpath(dir.map { it.file("gradle/wrapper/gradle-wrapper.jar") })
            mainClass.set("org.gradle.wrapper.GradleWrapperMain")
            jvmArgs("--enable-native-access=ALL-UNNAMED")
            args(phase, "--no-configuration-cache", "--init-script", mixins.file("init.gradle.kts").asFile,
                "-PpaperMixins=${mixins.asFile}")
        }
    }
    buildAll.configure { dependsOn(previous) }
}
