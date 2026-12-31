package io.github.uzair332g.rickmorty.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

// Something from the app's data that an answer mentions, shown as a tappable chip.
sealed interface EntityReference {
    val id: Int
    val name: String

    data class Character(override val id: Int, override val name: String) : EntityReference
    data class Episode(override val id: Int, override val name: String, val code: String) : EntityReference
}

// Reads the characters and episodes out of a MultiverseTools JSON result. Error results give nothing.
internal fun entitiesInToolResult(result: String): List<EntityReference> {
    val root = runCatching { Json.parseToJsonElement(result) }.getOrElse { return emptyList() }
    return buildList { collectEntities(root) }
}

private fun MutableList<EntityReference>.collectEntities(element: JsonElement) {
    when (element) {
        is JsonArray -> element.forEach { collectEntities(it) }

        is JsonObject -> {
            element.toReference()?.let(::add)
            element.values.forEach { collectEntities(it) }
        }

        is JsonPrimitive -> Unit
    }
}

// Character summaries carry a status and episode summaries a code; locations have no screen, so they're skipped.
private fun JsonObject.toReference(): EntityReference? {
    val id = (get("id") as? JsonPrimitive)?.intOrNull ?: return null
    val name = (get("name") as? JsonPrimitive)?.contentOrNull ?: return null
    val code = (get("code") as? JsonPrimitive)?.contentOrNull
    return when {
        "status" in this -> EntityReference.Character(id, name)
        code != null -> EntityReference.Episode(id, name, code)
        else -> null
    }
}

/**
 * The entities from [seen] that [answer] mentions, in order of first mention.
 *
 * Only entities that tools actually returned can be linked, so the model can't invent one.
 * Characters match by full name, episodes by name or code. Longer names win over names inside them,
 * and a name shared by different entities is skipped rather than linked to the wrong one.
 */
fun referencesIn(answer: String, seen: Collection<EntityReference>): List<EntityReference> {
    val terms = seen.distinct()
        .flatMap { reference -> reference.searchTerms().map { it.normalized() to reference } }
        .groupBy({ it.first }, { it.second })
        .mapNotNull { (term, references) -> references.distinct().singleOrNull()?.let { term to it } }
        .sortedByDescending { (term, _) -> term.length }

    val text = answer.normalized()
    val taken = BooleanArray(text.length)
    val firstMention = mutableMapOf<EntityReference, Int>()
    for ((term, reference) in terms) {
        val first = text.claimMatches(term, taken).minOrNull() ?: continue
        firstMention[reference] = minOf(first, firstMention[reference] ?: first)
    }
    return firstMention.entries.sortedBy { it.value }.map { it.key }
}

// Models often write "Rick D-99" with a special hyphen or a curly apostrophe, which would break the match.
private fun String.normalized(): String = lowercase()
    .replace(SPECIAL_HYPHENS, "-")
    .replace(CURLY_APOSTROPHES, "'")
    .replace(SPECIAL_SPACES, " ")

private val SPECIAL_HYPHENS = Regex("[\\u2010-\\u2013]")
private val CURLY_APOSTROPHES = Regex("[\\u2018\\u2019]")
private val SPECIAL_SPACES = Regex("[\\u00A0\\u202F]")

// Start indexes of whole-word matches of [term] that don't overlap text already linked. Marks them as taken.
private fun String.claimMatches(term: String, taken: BooleanArray): List<Int> {
    val starts = mutableListOf<Int>()
    var start = indexOf(term)
    while (start >= 0) {
        val end = start + term.length
        if (isWordBoundary(start - 1) && isWordBoundary(end) && (start until end).none { taken[it] }) {
            for (index in start until end) taken[index] = true
            starts += start
        }
        start = indexOf(term, start + 1)
    }
    return starts
}

private fun EntityReference.searchTerms(): List<String> = when (this) {
    is EntityReference.Character -> listOf(name)
    is EntityReference.Episode -> listOf(name, code)
}.filter { it.isNotBlank() }

private fun String.isWordBoundary(index: Int): Boolean = index !in indices || !this[index].isLetterOrDigit()

/**
 * The entities with the given IDs, characters first, each in the given order.
 * IDs that no tool returned during this answer are dropped, so the model can't link something it made up.
 */
fun referencesById(
    characterIds: List<Int>,
    episodeIds: List<Int>,
    seen: Collection<EntityReference>,
): List<EntityReference> {
    val characters = seen.filterIsInstance<EntityReference.Character>().associateBy { it.id }
    val episodes = seen.filterIsInstance<EntityReference.Episode>().associateBy { it.id }
    return characterIds.distinct().mapNotNull(characters::get) + episodeIds.distinct().mapNotNull(episodes::get)
}
