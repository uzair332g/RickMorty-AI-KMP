package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLModel
import ai.koog.serialization.JSONPrimitive
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val logger = KotlinLogging.logger {}

class KoogAiAssistant(
    private val executor: PromptExecutor,
    private val model: LLModel,
    private val toolRegistry: ToolRegistry,
) : AiAssistant {

    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> = channelFlow<AssistantEvent> {
        // Everything the tools returned during this run; only these can become links in the answer.
        val seen = mutableListOf<EntityReference>()
        val seenLock = Mutex()
        val agent = AIAgent(
            promptExecutor = executor,
            llmModel = model,
            toolRegistry = toolRegistry,
            systemPrompt = SYSTEM_PROMPT,
            maxIterations = MAX_ITERATIONS,
            installFeatures = {
                install(EventHandler) {
                    onToolCallStarting { send(AssistantEvent.ToolCalled(it.toolName)) }
                    onToolCallCompleted { event ->
                        val result = (event.toolResult as? JSONPrimitive)?.contentOrNull ?: return@onToolCallCompleted
                        val entities = entitiesInToolResult(result)
                        seenLock.withLock { seen += entities }
                    }
                }
            },
        )
        val answer = agent.run(agentInput(question, history)).withoutBoldMarks()
        send(AssistantEvent.Answer(answer, seenLock.withLock { referencesIn(answer, seen) }))
    }.catch { error ->
        logger.warn { "Assistant request failed: ${error.toLogSummary()}" }
        emit(AssistantEvent.Failed(error.toAssistantError()))
    }

    // Some models use bold text even when told not to, and the chat shows plain text.
    private fun String.withoutBoldMarks(): String = replace("**", "")

    private fun agentInput(question: String, history: List<ChatTurn>): String {
        if (history.isEmpty()) return question
        val earlier = history.takeLast(MAX_HISTORY_TURNS).joinToString("\n") {
            "User: ${it.question}\nAssistant: ${it.answer}"
        }
        return "Earlier conversation:\n$earlier\n\nNew question: $question"
    }

    private companion object {
        const val MAX_ITERATIONS = 20
        const val MAX_HISTORY_TURNS = 6
        val SYSTEM_PROMPT = """
            You answer questions about the Rick and Morty TV show.
            Use the tools to look up facts; never guess IDs, names or statuses.
            Tools return at most 20 items. "totalCount" or "matchingCount" is the number of all matches.
            If there are more than 5 matches, say how many there are and name 5 of them, unless the user wants more.
            Mention characters and episodes by their full name exactly as the tools return it.
            If a tool returns an "error", fix the arguments and try again, or explain the problem.
            Never mention tools, field names or search limits in the answer.
            Keep answers short and friendly. Reply in plain text without markdown.
        """.trimIndent()
    }
}
