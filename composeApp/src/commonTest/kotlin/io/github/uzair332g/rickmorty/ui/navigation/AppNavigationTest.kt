package io.github.uzair332g.rickmorty.ui.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.uzair332g.rickmorty.ai.AiAssistant
import io.github.uzair332g.rickmorty.ai.AssistantEvent
import io.github.uzair332g.rickmorty.ai.EntityReference
import io.github.uzair332g.rickmorty.di.appModules
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository
import io.github.uzair332g.rickmorty.domain.repository.LocationRepository
import io.github.uzair332g.rickmorty.fakes.FakeAiAssistant
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.FakeLocationRepository
import io.github.uzair332g.rickmorty.fakes.testCharacter
import io.github.uzair332g.rickmorty.fakes.testEpisode
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.chat_suggestion_dead_ricks
import io.github.uzair332g.rickmorty.generated.resources.chat_title
import io.github.uzair332g.rickmorty.generated.resources.content_description_back
import io.github.uzair332g.rickmorty.generated.resources.label_aired
import io.github.uzair332g.rickmorty.generated.resources.label_species_gender
import io.github.uzair332g.rickmorty.ui.UiTest
import io.github.uzair332g.rickmorty.ui.setAppContent
import org.jetbrains.compose.resources.getString
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

/** Runs the real navigation, ViewModels and Koin wiring, with fakes in place of the network and the AI. */
@OptIn(ExperimentalTestApi::class)
class AppNavigationTest : UiTest() {

    private val episodes = FakeEpisodeRepository().apply {
        episodesResult = Result.success(EpisodeResponse(listOf(testEpisode(id = 1, characterIds = listOf(1, 2)))))
        episodeResult = Result.success(testEpisode(id = 1, characterIds = listOf(1, 2)))
    }
    private val characters = FakeCharacterRepository().apply {
        charactersResult = Result.success(listOf(testCharacter(1), testCharacter(2)))
        characterResult = Result.success(testCharacter(2))
    }
    private val assistant = FakeAiAssistant().apply {
        events = listOf(
            AssistantEvent.Answer(
                "Character 2 is dead.",
                listOf(EntityReference.Character(id = 2, name = "Character 2")),
            ),
        )
    }

    private fun ComposeUiTest.showApp() = setAppContent {
        val koin = remember {
            koinApplication {
                allowOverride(true)
                modules(
                    appModules() + module {
                        single<EpisodeRepository> { episodes }
                        single<CharacterRepository> { characters }
                        single<LocationRepository> { FakeLocationRepository() }
                        single<AiAssistant> { assistant }
                    },
                )
            }
        }
        KoinIsolatedContext(koin) { AppNavigation() }
    }

    @Test
    fun episodeToCharacterAndBack() = runComposeUiTest {
        showApp()
        val aired = getString(Res.string.label_aired, "December 2, 2013")
        val speciesAndGender = getString(Res.string.label_species_gender, "Human", "Male")
        val back = getString(Res.string.content_description_back)

        onNodeWithText("Episode 1").performClick()
        onNodeWithText(aired).assertIsDisplayed()

        onNodeWithText("Character 2").performClick()
        onNodeWithText(speciesAndGender).assertIsDisplayed()

        onNodeWithContentDescription(back).performClick()
        onNodeWithText(aired).assertIsDisplayed()

        onNodeWithContentDescription(back).performClick()
        onNodeWithContentDescription(getString(Res.string.chat_title)).assertIsDisplayed()
    }

    @Test
    fun chatAnswerLinkOpensTheCharacter() = runComposeUiTest {
        showApp()
        val speciesAndGender = getString(Res.string.label_species_gender, "Human", "Male")

        onNodeWithContentDescription(getString(Res.string.chat_title)).performClick()
        onNodeWithText(getString(Res.string.chat_suggestion_dead_ricks)).performClick()
        onNodeWithText("Character 2 is dead.").assertIsDisplayed()

        onNodeWithText("Character 2").performClick()

        onNodeWithText(speciesAndGender).assertIsDisplayed()
    }
}
