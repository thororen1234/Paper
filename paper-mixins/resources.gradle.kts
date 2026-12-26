import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.FilterReader
import java.io.Reader
import java.io.StringReader

class MinecraftResource(input: Reader) : FilterReader(input) {
    init {
        val json = JsonSlurper().parse(input) as Map<*, *>
        when (json["type"]) {
            "minecraft:condition" -> {
                val condition = json["if_true"] as Map<*, *>
                val roof = condition["type"] == "minecraft:not"
                @Suppress("UNCHECKED_CAST")
                val gradient = (if (roof) condition["invert"] else condition) as MutableMap<String, Any>
                check(gradient["type"] == "minecraft:vertical_gradient")
                gradient["type"] = "paper:optionally_flat_bedrock_material_condition"
                gradient["is_roof"] = roof
            }
            null -> {
                val rules = (json["surface_rule"] as Map<*, *>)["sequence"] as List<*>
                val changed = mutableSetOf<Boolean>()
                for (rule in rules.filterIsInstance<Map<*, *>>()) {
                    val condition = rule["if_true"] as? Map<*, *> ?: continue
                    val roof = condition["type"] == "minecraft:not"
                    @Suppress("UNCHECKED_CAST")
                    val gradient = (if (roof) condition["invert"] else condition) as MutableMap<String, Any>
                    if (gradient["random_name"] !in listOf("minecraft:bedrock_floor", "minecraft:bedrock_roof")) continue
                    check(gradient["type"] == "minecraft:vertical_gradient" && changed.add(roof))
                    gradient["type"] = "paper:optionally_flat_bedrock_condition_source"
                    gradient["is_roof"] = roof
                }
                check(false in changed)
            }
            "minecraft:chest" -> {
                val entries = (json["pools"] as List<*>).flatMap { (it as Map<*, *>)["entries"] as List<*> }
                val compass = entries.filterIsInstance<Map<*, *>>().single { it["name"] == "minecraft:compass" }
                val modifiers = (compass["modifier"] ?: compass["functions"]) as MutableList<*>
                val damage = modifiers.filterIsInstance<Map<*, *>>().single {
                    (it["type"] ?: it["function"]) == "minecraft:set_damage"
                }
                modifiers.remove(damage)
            }
            else -> error("Unexpected Minecraft resource type ${json["type"]}")
        }
        input.close()
        this.`in` = StringReader(JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n")
    }
}

gradle.projectsEvaluated {
    val project = rootProject.subprojects.single { it.name.equals("paper-server", ignoreCase = true) }
    val resources = project.extensions.getByType<SourceSetContainer>().getByName("main").resources
    resources.setSrcDirs(resources.srcDirs - project.file("src/minecraft/resources"))
    val minecraft = project.providers.gradleProperty("mcVersion").get()
    val archive = minecraft.startsWith("1.")
    val task = when {
        minecraft == "1.21.4" -> "setupMacheResources"
        archive -> "prepareSpigotResources"
        else -> "extractMacheResources"
    }
    resources.srcDir(project.tasks.named(task))
    project.tasks.named<ProcessResources>("processResources") {
        val transformBedrock = minecraft !in setOf("1.17.1", "1.18.2", "1.19.4")
        inputs.property("transformBedrock", transformBedrock)
        if (!transformBedrock) return@named
        val bedrock = if (archive) {
            listOf("amplified", "caves", "large_biomes", "nether", "overworld").map { "data/minecraft/worldgen/noise_settings/$it.json" }
        } else {
            listOf("floor", "roof").map { "data/minecraft/worldgen/material_rule/bedrock_$it.json" }
        }
        filesMatching(bedrock + "data/minecraft/loot_table/chests/trial_chambers/intersection_barrel.json") {
            filter<MinecraftResource>()
        }
    }
}
