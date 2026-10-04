package com.example.rickmortykmp.ai

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLModel
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow

private val logger = KotlinLogging.logger {}

class KoogAiAssistant(
    private val executor: PromptExecutor,
    private val model: LLModel,
    private val toolRegistry: ToolRegistry
) : AiAssistant {

    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> = channelFlow<AssistantEvent> {
        val agent = AIAgent(
            promptExecutor = executor,
            llmModel = model,
            toolRegistry = toolRegistry,
            systemPrompt = SYSTEM_PROMPT,
            maxIterations = MAX_ITERATIONS,
            installFeatures = {
                install(EventHandler) {
                    onToolCallStarting { send(AssistantEvent.ToolCalled(it.toolName)) }
                }
            }
        )
        send(AssistantEvent.Answer(agent.run(agentInput(question, history))))
    }.catch { error ->
        logger.warn(error) { "Assistant request failed" }
        emit(AssistantEvent.Failed(error.toAssistantError()))
    }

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
            Tools return at most 20 items; say so when "hasMore" is true.
            If a tool returns an "error", fix the arguments and try again, or explain the problem.
            Keep answers short and friendly. Reply in plain text without markdown.
        """.trimIndent()
    }
}
