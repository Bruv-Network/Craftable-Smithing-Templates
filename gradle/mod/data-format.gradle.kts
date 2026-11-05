import groovy.json.JsonOutput
import groovy.json.JsonSlurper

// Keeps one set of data files in src/ (the newest shape) and rewrites processResources' output into the shape this
// node's Minecraft reads. src/ is never touched. Set per node in versions/<node>/gradle.properties:
//
//   data.object_ingredients  true before 1.21.2: "minecraft:x" -> {"item": ...}, "#minecraft:x" -> {"tag": ...}
//   data.result_key          "item" before 1.20.5: the recipe result's id field
//   data.plural_folders      true before 1.21: recipe/ -> recipes/, advancement/ -> advancements/
//   data.icon_key            "item" before 1.20.5: the advancement icon's id field
//   data.exclude             recipes for items this version lacks (comma separated, without .json);
//                            also removed from the advancement's rewards

val modId = property("mod.id") as String
val objectIngredients = (property("data.object_ingredients") as String).toBoolean()
val resultKey = property("data.result_key") as String
val pluralFolders = (property("data.plural_folders") as String).toBoolean()
val iconKey = property("data.icon_key") as String
val excluded = (property("data.exclude") as String).split(',').map(String::trim).filter(String::isNotEmpty).toSet()

fun parse(file: File) = JsonSlurper().parse(file) as MutableMap<String, Any?>
fun write(file: File, json: Any?) = file.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n")

fun ingredient(value: Any?): Any? =
    if (value is String) (if (value.startsWith("#")) mapOf("tag" to value.drop(1)) else mapOf("item" to value)) else value

@Suppress("UNCHECKED_CAST")
fun convertRecipe(file: File) {
    val recipe = parse(file)
    if (objectIngredients) {
        val key = recipe["key"] as MutableMap<String, Any?>
        for (symbol in key.keys.toList()) key[symbol] = ingredient(key[symbol])
    }
    val result = recipe["result"] as MutableMap<String, Any?>
    if (resultKey != "id") result[resultKey] = result.remove("id")
    write(file, recipe)
}

@Suppress("UNCHECKED_CAST")
fun convertAdvancement(file: File) {
    val advancement = parse(file)
    val icon = (advancement["display"] as MutableMap<String, Any?>)["icon"] as MutableMap<String, Any?>
    if (iconKey != "id") icon[iconKey] = icon.remove("id")
    val rewards = advancement["rewards"] as MutableMap<String, Any?>
    rewards["recipes"] = (rewards["recipes"] as List<String>).filter { it.substringAfter(':') !in excluded }
    write(file, advancement)
}

tasks.named<ProcessResources>("processResources") {
    // The rewrite runs in doLast, so a changed setting must invalidate the task's output itself.
    inputs.property("data.format", listOf(objectIngredients, resultKey, pluralFolders, iconKey, excluded.sorted()))
    doLast {
        val data = destinationDir.resolve("data/$modId")
        val recipes = data.resolve("recipe")
        val advancements = data.resolve("advancement")
        for (name in excluded) {
            if (!recipes.resolve("$name.json").delete()) throw GradleException("data.exclude: no recipe named $name")
        }
        recipes.listFiles { f -> f.extension == "json" }!!.forEach(::convertRecipe)
        advancements.walkTopDown().filter { it.extension == "json" }.forEach(::convertAdvancement)
        if (pluralFolders) {
            recipes.renameTo(data.resolve("recipes"))
            advancements.renameTo(data.resolve("advancements"))
        }
    }
}
