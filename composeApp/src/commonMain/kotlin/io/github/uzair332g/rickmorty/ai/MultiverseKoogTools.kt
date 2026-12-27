package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.tools.SimpleTool
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.serialization.typeToken
import kotlinx.serialization.Serializable

// Koog wrappers that expose MultiverseTools to the model. Names and descriptions are what the model reads.
fun multiverseToolRegistry(tools: MultiverseTools): ToolRegistry = ToolRegistry {
    tool(SearchCharactersTool(tools))
    tool(GetCharacterTool(tools))
    tool(GetCharactersByIdsTool(tools))
    tool(SearchLocationsTool(tools))
    tool(SearchEpisodesTool(tools))
    tool(GetCharactersInSeasonTool(tools))
}

class SearchCharactersTool(private val tools: MultiverseTools) :
    SimpleTool<SearchCharactersTool.Args>(
        argsType = typeToken<Args>(),
        name = "search_characters",
        description = "Search Rick and Morty characters. All filters are optional and combined. " +
            "Returns at most 20 plus totalCount, the number of all matches.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Part of the character name, e.g. \"rick\"")
        val name: String? = null,
        @property:LLMDescription("alive, dead or unknown")
        val status: String? = null,
        @property:LLMDescription("Species, e.g. \"Human\" or \"Alien\"")
        val species: String? = null,
        @property:LLMDescription("female, male, genderless or unknown")
        val gender: String? = null,
    )

    override suspend fun execute(args: Args): String =
        tools.searchCharacters(args.name, args.status, args.species, args.gender)
}

class GetCharacterTool(private val tools: MultiverseTools) :
    SimpleTool<GetCharacterTool.Args>(
        argsType = typeToken<Args>(),
        name = "get_character",
        description = "Get one character by ID.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Character ID")
        val id: Int,
    )

    override suspend fun execute(args: Args): String = tools.getCharacter(args.id)
}

class GetCharactersByIdsTool(private val tools: MultiverseTools) :
    SimpleTool<GetCharactersByIdsTool.Args>(
        argsType = typeToken<Args>(),
        name = "get_characters_by_ids",
        description = "Get up to 20 characters by ID, e.g. the characterIds of an episode " +
            "or residentIds of a location.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Character IDs, at most 20")
        val ids: List<Int>,
    )

    override suspend fun execute(args: Args): String = tools.getCharactersByIds(args.ids)
}

class SearchLocationsTool(private val tools: MultiverseTools) :
    SimpleTool<SearchLocationsTool.Args>(
        argsType = typeToken<Args>(),
        name = "search_locations",
        description = "Search locations (planets, stations, dimensions). All filters are optional. " +
            "Returns at most 20 plus totalCount, the number of all matches.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Part of the location name, e.g. \"earth\"")
        val name: String? = null,
        @property:LLMDescription("Location type, e.g. \"Planet\" or \"Space station\"")
        val type: String? = null,
        @property:LLMDescription("Dimension, e.g. \"C-137\"")
        val dimension: String? = null,
    )

    override suspend fun execute(args: Args): String = tools.searchLocations(args.name, args.type, args.dimension)
}

class SearchEpisodesTool(private val tools: MultiverseTools) :
    SimpleTool<SearchEpisodesTool.Args>(
        argsType = typeToken<Args>(),
        name = "search_episodes",
        description = "Search episodes by name and/or code. Without filters it covers all episodes. " +
            "Returns at most 20 plus totalCount, the number of all matches.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Part of the episode name, e.g. \"pilot\"")
        val name: String? = null,
        @property:LLMDescription("Episode code: \"S02\" for a whole season, \"S02E01\" for one episode")
        val code: String? = null,
    )

    override suspend fun execute(args: Args): String = tools.searchEpisodes(args.name, args.code)
}

class GetCharactersInSeasonTool(private val tools: MultiverseTools) :
    SimpleTool<GetCharactersInSeasonTool.Args>(
        argsType = typeToken<Args>(),
        name = "get_characters_in_season",
        description = "All characters appearing in a season, optionally filtered by status, in one call. " +
            "Prefer this over looking up episodes one by one. Status is the character's current status, " +
            "not the episode they died in. Returns at most 20 plus matchingCount.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Season code, e.g. \"S02\"")
        val season: String,
        @property:LLMDescription("alive, dead or unknown")
        val status: String? = null,
    )

    override suspend fun execute(args: Args): String = tools.getCharactersInSeason(args.season, args.status)
}
