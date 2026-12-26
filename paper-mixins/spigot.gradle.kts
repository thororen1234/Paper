val access = rootProject.file("build-data/paper.at")
val remap = rootProject.tasks.named("remapSpigotSources") {
    (property("additionalAts") as RegularFileProperty).set(access)
}
if (rootProject.tasks.findByName("mergePaperAts") != null) rootProject.tasks.named("mergeAdditionalAts") {
    val inputs = listOf("firstFile", "secondFile").map { property(it) as RegularFileProperty }
    inputs.single { it.get().asFile.name == "mergePaperAts.at" }.set(access)
}

val libraries = rootProject.tasks.named("downloadMcLibrariesSources")
val imports = rootProject.file("build-data/dev-imports.txt").readLines().groupBy(
    { it.substringBefore(' ') }, { it.substringAfter(' ') }
)
val sources = tasks.register<Sync>("prepareSpigotSources") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    into(layout.buildDirectory.dir("spigot/sources"))
    from(zipTree(remap.map { (it.property("sourcesOutputZip") as RegularFileProperty).get() })) {
        include("net/minecraft/**/*.java", "com/mojang/**/*.java")
    }
    for ((library, paths) in imports) {
        from(zipTree(libraries.map { task ->
            task.outputs.files.singleFile.listFiles().orEmpty().single {
                it.name.startsWith("$library-") && it.name.endsWith("-sources.jar")
            }
        })) {
            include(paths)
        }
    }
}
val resources = tasks.register<Sync>("prepareSpigotResources") {
    into(layout.buildDirectory.dir("spigot/resources"))
    from(zipTree(rootProject.tasks.named("decompileJar").map { it.outputs.files.singleFile })) {
        include("data/minecraft/loot_table/chests/trial_chambers/intersection_barrel.json")
        include(listOf("amplified", "caves", "large_biomes", "nether", "overworld").map {
            "data/minecraft/worldgen/noise_settings/$it.json"
        })
    }
}
tasks.matching { it.name == "filterPatchedFiles" }.configureEach {
    (property("inputSrcDir") as DirectoryProperty).fileProvider(sources.map { it.destinationDir })
    (property("inputResourcesDir") as DirectoryProperty).fileProvider(resources.map { it.destinationDir })
}
