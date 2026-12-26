plugins {
    id("dev.kikugie.stonecutter")
}

val shared = layout.projectDirectory.file("shared.txt").asFile
if (shared.exists()) {
    sourceSets.create("legacy")
    val (legacy, paths) = shared.readLines().partition { it.startsWith("legacy/") }
    val outputs = mutableSetOf<String>()
    for (path in legacy + paths.filterNot { it == "**/*" }.map { "main/$it" }) {
        check(rootProject.file("src/$path").isFile) { "Missing shared source $path for $name" }
        val relative = path.substringAfter('/')
        val target = if (relative.startsWith("1.")) relative.substringAfter('/') else relative
        check(outputs.add(target)) { "Duplicate shared source $target for $name" }
    }
    tasks.named<Sync>("stonecutterGenerateLegacy") {
        include(legacy.map { it.removePrefix("legacy/") })
        includeEmptyDirs = false
        eachFile {
            if (path.startsWith("1.")) path = path.substringAfter('/')
        }
    }
    tasks.named<Sync>("stonecutterGenerate") {
        dependsOn("stonecutterGenerateLegacy")
        if (paths.isEmpty()) exclude("**/*") else include(paths)
    }
}
