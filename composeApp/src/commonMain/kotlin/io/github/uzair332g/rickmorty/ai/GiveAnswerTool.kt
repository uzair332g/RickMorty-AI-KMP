package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.entity.AIAgentGraphStrategy
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeExecuteTools
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.nodeLLMSendToolResults
import ai.koog.agents.core.dsl.extension.onTextMessage
import ai.koog.agents.core.dsl.extension.onToolCalls
import ai.koog.agents.core.tools.SimpleTool
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.serialization.typeToken
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The model ends a question by calling this tool, so the answer arrives as data: the text plus the IDs of the
 * characters and episodes it mentions. Groq can't combine a JSON response format with tool calls, so a final
 * tool call is the way to get structured output from the same request.
 */
object GiveAnswerTool : SimpleTool<GiveAnswerTool.Args>(
    argsType = typeToken<Args>(),
    name = "give_answer",
    description = "Give your final answer to the user. Call this once, after looking up everything you need.",
) {
    @Serializable
    data class Args(
        @property:LLMDescription("The answer for the user, in plain text without markdown")
        val text: String,
        @property:LLMDescription("IDs of the characters named in the answer, exactly as other tools returned them")
        val characterIds: List<Int> = emptyList(),
        @property:LLMDescription("IDs of the episodes named in the answer, exactly as other tools returned them")
        val episodeIds: List<Int> = emptyList(),
    )

    // Never runs: the strategy finishes when the model calls this tool.
    override suspend fun execute(args: Args): String = ""
}

// How the agent finished: through give_answer, or with a plain text reply when a model ignores the tool.
sealed interface AgentReply {
    data class Structured(val answer: GiveAnswerTool.Args) : AgentReply
    data class Text(val text: String) : AgentReply
}

private val ARGS_JSON = Json { ignoreUnknownKeys = true }

private fun parseAnswer(args: String): GiveAnswerTool.Args? =
    runCatching { ARGS_JSON.decodeFromString(GiveAnswerTool.Args.serializer(), args) }.getOrNull()

/**
 * Koog's single-run loop (ask the model, run its tools, send the results back), except that a valid
 * give_answer call ends the run with its arguments. Invalid arguments are run like any other tool call,
 * so the model gets Koog's validation error back and can try again.
 */
internal fun answerStrategy(): AIAgentGraphStrategy<String, AgentReply> = strategy("answer_with_links") {
    val callModel by nodeLLMRequest()
    val runTools by nodeExecuteTools()
    val sendToolResults by nodeLLMSendToolResults()

    edge(nodeStart forwardTo callModel)
    for (modelStep in listOf(callModel, sendToolResults)) {
        edge(
            modelStep forwardTo nodeFinish
                onToolCalls { it.tool == GiveAnswerTool.name && parseAnswer(it.args) != null }
                // onToolCalls passes on only the calls that matched, so each one parses.
                transformed { calls -> AgentReply.Structured(calls.toolCalls.firstNotNullOf { parseAnswer(it.args) }) },
        )
        edge(modelStep forwardTo runTools onToolCalls { true })
        edge(modelStep forwardTo nodeFinish onTextMessage { true } transformed { AgentReply.Text(it) })
    }
    edge(runTools forwardTo sendToolResults)
}
