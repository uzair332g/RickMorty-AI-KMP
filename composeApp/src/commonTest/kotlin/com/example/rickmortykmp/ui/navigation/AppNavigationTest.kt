package com.example.rickmortykmp.ui.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.rickmortykmp.ai.AiAssistant
import com.example.rickmortykmp.ai.AssistantEvent
import com.example.rickmortykmp.ai.EntityReference
import com.example.rickmortykmp.di.appModules
import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.repository.CharacterRepository
import com.example.rickmortykmp.domain.repository.EpisodeRepository
import com.example.rickmortykmp.domain.repository.LocationRepository
import com.example.rickmortykmp.fakes.FakeAiAssistant
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.FakeLocationRepository
import com.example.rickmortykmp.fakes.testCharacter
import com.example.rickmortykmp.fakes.testEpisode
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.chat_suggestion_dead_ricks
import com.example.rickmortykmp.generated.resources.chat_title
import com.example.rickmortykmp.generated.resources.content_description_back
import com.example.rickmortykmp.generated.resources.label_aired
import com.example.rickmortykmp.generated.resources.label_species_gender
import com.example.rickmortykmp.ui.UiTest
import com.example.rickmortykmp.ui.setAppContent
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
            AssistantEvent.Answer("Character 2 is dead.", listOf(EntityReference.Character(id = 2, name = "Character 2")))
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
                    }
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
