package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.dsl.prompt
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
    private val onWarmUp: suspend () -> Unit = {},
) : AiAssistant {

    override suspend fun warmUp() = onWarmUp()

    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> = channelFlow<AssistantEvent> {
        // Everything the tools returned during this run; only these can become links in the answer.
        val seen = mutableListOf<EntityReference>()
        val seenLock = Mutex()
        val agent = AIAgent(
            promptExecutor = executor,
            agentConfig = AIAgentConfig(
                prompt = conversation(history),
                model = model,
                maxAgentIterations = MAX_ITERATIONS,
            ),
            strategy = answerStrategy(),
            toolRegistry = toolRegistry + ToolRegistry { tool(GiveAnswerTool) },
            installFeatures = {
                install(EventHandler) {
                    onToolCallStarting {
                        if (it.toolName != GiveAnswerTool.name) send(AssistantEvent.ToolCalled(it.toolName))
                    }
                    onToolCallCompleted { event ->
                        val result = (event.toolResult as? JSONPrimitive)?.contentOrNull ?: return@onToolCallCompleted
                        val entities = entitiesInToolResult(result)
                        seenLock.withLock { seen += entities }
                    }
                }
            },
        )
        val reply = agent.run(question)
        val seenEntities = seenLock.withLock { seen.toList() }
        val answer = when (reply) {
            is AgentReply.Structured -> {
                val text = reply.answer.text.withoutBoldMarks()
                // Models sometimes leave out an ID they named, so names fill the gaps. Both only use tool results.
                val byId = referencesById(reply.answer.characterIds, reply.answer.episodeIds, seenEntities)
                AssistantEvent.Answer(text, (byId + referencesIn(text, seenEntities)).distinct())
            }

            // A model that ignored give_answer: links are found by matching names instead.
            is AgentReply.Text -> {
                val text = reply.text.withoutBoldMarks()
                AssistantEvent.Answer(text, referencesIn(text, seenEntities))
            }
        }
        send(answer)
    }.catch { error ->
        logger.warn { "Assistant request failed: ${error.toLogSummary()}" }
        emit(AssistantEvent.Failed(error.toAssistantError()))
    }

    // Some models use bold text even when told not to, and the chat shows plain text.
    private fun String.withoutBoldMarks(): String = replace("**", "")

    // Earlier turns go in as real user and assistant messages, so the model can tell them apart from the
    // new question, and text from an earlier answer can't pose as instructions from the user.
    private fun conversation(history: List<ChatTurn>) = prompt("chat") {
        system(SYSTEM_PROMPT)
        history.takeLast(MAX_HISTORY_TURNS).forEach { turn ->
            user(turn.question)
            assistant(turn.answer)
        }
    }

    private companion object {
        const val MAX_ITERATIONS = 20
        const val MAX_HISTORY_TURNS = 6
        val SYSTEM_PROMPT = """
            You answer questions about the Rick and Morty TV show.
            Look up facts with the tools before you answer, even if you think you know them.
            Never guess IDs, names or statuses. If the tools don't have the answer, say so.
            Tools return at most 20 items. "totalCount" or "matchingCount" is the number of all matches.
            If there are more than 5 matches, say how many there are and name 5 of them, unless the user wants more.
            Mention characters and episodes by their full name exactly as the tools return it.
            If a tool returns an "error", fix the arguments and try again, or explain the problem.
            Never mention tools, IDs, field names or search limits in the answer.
            Keep answers short and friendly, in plain text without markdown.
            When you are done, call give_answer once with the answer and the IDs of the characters and episodes it names.
        """.trimIndent()
    }
}
