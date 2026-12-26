plugins {
    id("dev.kikugie.stonecutter")
}

val shared = layout.projectDirectory.file("shared.txt").asFile
if (shared.exists()) {
    sourceSets.create("legacy")
    val paths = shared.readLines()
    val sources = rootProject.file("src/main")
    for (path in paths) {
        check(sources.resolve(path).isFile) { "Missing shared source $path for $name" }
    }
    tasks.named<Sync>("stonecutterGenerate") {
        dependsOn("stonecutterGenerateLegacy")
        include(paths)
    }
}
