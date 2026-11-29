package io.github.uzair332g.rickmorty.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import io.github.uzair332g.rickmorty.ui.screen.CharacterDetailScreen
import io.github.uzair332g.rickmorty.ui.screen.ChatScreen
import io.github.uzair332g.rickmorty.ui.screen.EpisodeDetailScreen
import io.github.uzair332g.rickmorty.ui.screen.EpisodeListScreen

@Serializable
object EpisodeList

@Serializable
data class EpisodeDetail(val episodeId: Int)

@Serializable
data class CharacterDetail(val characterId: Int)

@Serializable
object Chat


@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = EpisodeList
    ) {
        composable<EpisodeList> {
            EpisodeListScreen(
                onEpisodeClick = { episodeId ->
                    navController.navigate(EpisodeDetail(episodeId))
                },
                onAskClick = { navController.navigate(Chat) }
            )
        }

        composable<EpisodeDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<EpisodeDetail>()
            EpisodeDetailScreen(
                episodeId = args.episodeId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEpisode = { targetId ->
                    navController.navigate(EpisodeDetail(targetId))
                },
                onCharacterClick = { characterId ->
                    navController.navigate(CharacterDetail(characterId))
                }
            )
        }

        composable<CharacterDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<CharacterDetail>()
            CharacterDetailScreen(
                characterId = args.characterId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Chat> {
            ChatScreen(
                onNavigateBack = { navController.popBackStack() },
                onCharacterClick = { characterId -> navController.navigate(CharacterDetail(characterId)) },
                onEpisodeClick = { episodeId -> navController.navigate(EpisodeDetail(episodeId)) }
            )
        }
    }
}


