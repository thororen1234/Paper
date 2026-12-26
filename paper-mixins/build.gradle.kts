plugins {
    id("dev.kikugie.stonecutter")
}

val shared = layout.projectDirectory.file("shared.txt").asFile
if (shared.exists()) {
    sourceSets.create("legacy")
    val (legacy, paths) = shared.readLines().partition { it.startsWith("legacy/") }
    for (path in legacy + paths.map { "main/$it" }) {
        check(rootProject.file("src/$path").isFile) { "Missing shared source $path for $name" }
    }
    tasks.named<Sync>("stonecutterGenerateLegacy") {
        include(legacy.map { it.removePrefix("legacy/") })
    }
    tasks.named<Sync>("stonecutterGenerate") {
        dependsOn("stonecutterGenerateLegacy")
        if (paths.isEmpty()) exclude("**/*") else include(paths)
    }
}
