package io.github.uzair332g.rickmorty.ai

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private val logger = KotlinLogging.logger {}

// Asks each assistant in order until one answers. The question starts again from the beginning on the next one,
// because a half-finished tool conversation can't be moved between providers.
// If all of them fail, the last specific error is reported. ServiceUnavailable says the least: the proxy also answers
// 503 for a provider it has no key for, and that must not hide a used-up quota or a timeout.
class FallbackAiAssistant(private val assistants: List<AiAssistant>) : AiAssistant {

    init {
        require(assistants.isNotEmpty()) { "At least one assistant is required" }
    }

    // The models share one server, so waking it once is enough.
    override suspend fun warmUp() = assistants.first().warmUp()

    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> = flow {
        var specificFailure: AssistantEvent.Failed? = null
        for ((index, assistant) in assistants.withIndex()) {
            var failure: AssistantEvent.Failed? = null
            assistant.ask(question, history).collect { event ->
                if (event is AssistantEvent.Failed) failure = event else emit(event)
            }
            val failed = failure ?: return@flow
            if (failed.error != AssistantError.ServiceUnavailable) specificFailure = failed
            if (index == assistants.lastIndex || failed.error !in SWITCH_ON) {
                emit(specificFailure ?: failed)
                return@flow
            }
            logger.info { "Assistant ${index + 1} failed with ${failed.error}, trying the next one" }
            emit(AssistantEvent.SwitchedModel)
        }
    }

    private companion object {
        // Problems on the provider's side. A bad key should be seen and fixed, not hidden by the fallback,
        // and being offline or needing too many steps wouldn't get better with another model.
        val SWITCH_ON = setOf(
            AssistantError.QuotaExceeded,
            AssistantError.ServiceUnavailable,
            AssistantError.Timeout,
        )
    }
}
