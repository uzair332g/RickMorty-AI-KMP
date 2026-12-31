package io.github.uzair332g.rickmorty.fakes

import io.github.uzair332g.rickmorty.ai.AiAssistant
import io.github.uzair332g.rickmorty.ai.AssistantEvent
import io.github.uzair332g.rickmorty.ai.ChatTurn
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeAiAssistant : AiAssistant {

    var events: List<AssistantEvent> = emptyList()

    // When set, the final Answer/Failed waits for it so tests can observe the thinking state.
    var gate: CompletableDeferred<Unit>? = null

    val requests = mutableListOf<Pair<String, List<ChatTurn>>>()

    var warmUps = 0

    override suspend fun warmUp() {
        warmUps++
    }

    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> = flow {
        requests += question to history
        events.forEach { event ->
            if (event is AssistantEvent.Answer || event is AssistantEvent.Failed) gate?.await()
            emit(event)
        }
    }
}
