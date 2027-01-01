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

    // Runs only when the model answers before looking anything up. Otherwise the strategy finishes on this call.
    override suspend fun execute(args: Args): String = LOOK_UP_FIRST
}

// Sent back once. Greetings and questions about earlier answers need no lookup, so the model may then repeat itself.
internal const val LOOK_UP_FIRST = "Not sent yet: you answered without looking anything up. " +
    "If the answer says anything about the show, look it up with the other tools first, then call give_answer. " +
    "If it doesn't, or if it only uses earlier answers in this chat, call give_answer again with the same answer."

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
 *
 * The first reply never ends the run: an answer that comes before any lookup is sent back once with [LOOK_UP_FIRST],
 * because the model knows the show and would otherwise answer from memory.
 */
internal fun answerStrategy(): AIAgentGraphStrategy<String, AgentReply> = strategy("answer_with_links") {
    val callModel by nodeLLMRequest()
    val runTools by nodeExecuteTools()
    val sendToolResults by nodeLLMSendToolResults()
    val remindToLookUp by nodeLLMRequest()

    edge(nodeStart forwardTo callModel)
    edge(callModel forwardTo runTools onToolCalls { true })
    edge(callModel forwardTo remindToLookUp onTextMessage { true } transformed { LOOK_UP_FIRST })
    for (modelStep in listOf(sendToolResults, remindToLookUp)) {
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
