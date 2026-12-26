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
            "minecraft:chest" -> {
                val entries = (json["pools"] as List<*>).flatMap { (it as Map<*, *>)["entries"] as List<*> }
                val compass = entries.filterIsInstance<Map<*, *>>().single { it["name"] == "minecraft:compass" }
                val modifiers = compass["modifier"] as MutableList<*>
                val damage = modifiers.single { (it as Map<*, *>)["type"] == "minecraft:set_damage" }
                modifiers.remove(damage)
            }
            else -> error("Unexpected Minecraft resource type ${json["type"]}")
        }
        input.close()
        this.`in` = StringReader(JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n")
    }
}

gradle.projectsEvaluated {
    val project = rootProject.project(":paper-server")
    val resources = project.extensions.getByType<SourceSetContainer>().getByName("main").resources
    resources.setSrcDirs(resources.srcDirs - project.file("src/minecraft/resources"))
    resources.srcDir(project.tasks.named("extractMacheResources"))
    project.tasks.named<ProcessResources>("processResources") {
        filesMatching(listOf(
            "data/minecraft/worldgen/material_rule/bedrock_floor.json",
            "data/minecraft/worldgen/material_rule/bedrock_roof.json",
            "data/minecraft/loot_table/chests/trial_chambers/intersection_barrel.json",
        )) {
            filter<MinecraftResource>()
        }
    }
}
