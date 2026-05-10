package com.example.rickmortykmp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import coil3.compose.AsyncImage
import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.Location
import com.example.rickmortykmp.presentation.model.EpisodeDetailUIState
import com.example.rickmortykmp.presentation.viewmodel.EpisodeDetailViewModel
import com.example.rickmortykmp.ui.component.ErrorStateView
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme
import com.example.rickmortykmp.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.content_description_back
import com.example.rickmortykmp.generated.resources.episode_details_title
import com.example.rickmortykmp.generated.resources.error_unable_load_episode
import com.example.rickmortykmp.generated.resources.label_aired
import com.example.rickmortykmp.generated.resources.label_origin
import com.example.rickmortykmp.generated.resources.label_species_gender
import com.example.rickmortykmp.generated.resources.label_status_count
import com.example.rickmortykmp.generated.resources.section_characters
import com.example.rickmortykmp.generated.resources.status_alive
import com.example.rickmortykmp.generated.resources.status_dead
import com.example.rickmortykmp.generated.resources.status_unknown

private object EpisodeDetailDefaults {
    val characterLoadingHeight = 120.dp
    val characterAvatarSize = 72.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodeDetailScreen(
    episodeId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEpisode: (Int) -> Unit,
    viewModel: EpisodeDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(episodeId) {
        viewModel.loadEpisode(episodeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.episode_details_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.content_description_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is EpisodeDetailUIState.Initial,
            is EpisodeDetailUIState.Loading -> LoadingContent(Modifier.padding(padding))

            is EpisodeDetailUIState.Success -> SuccessContent(
                state = state,
                modifier = Modifier.padding(padding)
            )

            is EpisodeDetailUIState.Error -> ErrorStateView(
                title = stringResource(Res.string.error_unable_load_episode),
                message = state.message,
                onRetry = { viewModel.retry(episodeId) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun SuccessContent(
    state: EpisodeDetailUIState.Success,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLarge)
    ) {
        EpisodeHeaderCard(episode = state.episode)
        CharactersCard(
            characterCount = state.episode.characters.size,
            characters = state.characters,
            isLoading = state.isLoadingCharacters,
            error = state.charactersError
        )
    }
}

@Composable
private fun EpisodeHeaderCard(episode: Episode, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.extraExtraLarge),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = episode.episodeCode,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.extraLarge,
                        vertical = MaterialTheme.spacing.medium
                    )
                )
            }
            Text(
                text = episode.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = stringResource(Res.string.label_aired, episode.airDate),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CharactersCard(
    characterCount: Int,
    characters: List<Character>?,
    isLoading: Boolean,
    error: String?,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.extraExtraLarge),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.section_characters),
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = "$characterCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(
                            horizontal = MaterialTheme.spacing.large,
                            vertical = MaterialTheme.spacing.extraSmall
                        )
                    )
                }
            }

            if (!characters.isNullOrEmpty()) {
                CharacterStatusSummaryRow(characters = characters)
            }

            HorizontalDivider()

            when {
                isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(EpisodeDetailDefaults.characterLoadingHeight),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                error != null -> Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = MaterialTheme.spacing.extraLarge)
                )

                characters != null -> CharacterGrid(characters = characters)
            }
        }
    }
}

@Composable
private fun CharacterStatusSummaryRow(
    characters: List<Character>,
    modifier: Modifier = Modifier
) {
    val aliveCount = characters.count { it.status == CharacterStatus.Alive }
    val deadCount = characters.count { it.status == CharacterStatus.Dead }
    val unknownCount = characters.count { it.status == CharacterStatus.Unknown }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
    ) {
        StatusCountChip(
            label = stringResource(Res.string.status_alive),
            count = aliveCount,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        StatusCountChip(
            label = stringResource(Res.string.status_dead),
            count = deadCount,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
        StatusCountChip(
            label = stringResource(Res.string.status_unknown),
            count = unknownCount,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun StatusCountChip(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = stringResource(Res.string.label_status_count, label, count),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.extraSmall
            )
        )
    }
}

@Composable
private fun CharacterGrid(characters: List<Character>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
    ) {
        characters.chunked(2).forEach { rowCharacters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
            ) {
                rowCharacters.forEach { character ->
                    CharacterCard(
                        character = character,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowCharacters.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CharacterCard(character: Character, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(EpisodeDetailDefaults.characterAvatarSize)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Text(
                text = character.name,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(
                    Res.string.label_species_gender,
                    character.species,
                    character.gender
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(Res.string.label_origin, character.origin.displayName),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (statusContainerColor, statusContentColor) = character.status.colors()
                Surface(
                    color = statusContainerColor,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = character.status.label(),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusContentColor,
                        modifier = Modifier.padding(
                            horizontal = MaterialTheme.spacing.small,
                            vertical = MaterialTheme.spacing.tiny
                        )
                    )
                }
            }
        }
    }
}

//mapping charc status to chip bg + text colors.
@Composable
private fun CharacterStatus.colors(): Pair<Color, Color> = when (this) {
    CharacterStatus.Alive -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    CharacterStatus.Dead -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    CharacterStatus.Unknown -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
}

@Composable
private fun CharacterStatus.label(): String = when (this) {
    CharacterStatus.Alive -> stringResource(Res.string.status_alive)
    CharacterStatus.Dead -> stringResource(Res.string.status_dead)
    CharacterStatus.Unknown -> stringResource(Res.string.status_unknown)
}

@Preview
@Composable
private fun EpisodeDetailScreenPreview() {
    val sampleEpisode = Episode(
        id = 1,
        name = "Pilot",
        airDate = "December 2, 2013",
        episodeCode = "S01E01",
        characters = listOf("1", "2", "3", "4"),
        url = ""
    )

    val sampleCharacters = listOf(
        Character(
            id = 1,
            name = "Rick Sanchez",
            status = CharacterStatus.Alive,
            species = "Human",
            type = "",
            gender = "Male",
            origin = Location(name = "origin", url = ""),
            location = Location(name = "Location", url = ""),
            image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            episode = emptyList()
        ),
        Character(
            id = 2,
            name = "Morty Smith",
            status = CharacterStatus.Alive,
            species = "Human",
            type = "",
            gender = "Male",
            origin = Location(name = "origin", url = ""),
            location = Location(name = "Location", url = ""),
            image = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
            episode = emptyList()
        ),
        Character(
            id = 3,
            name = "Morty Smith",
            status = CharacterStatus.Alive,
            species = "Human",
            type = "",
            gender = "Male",
            origin = Location(name = "origin", url = ""),
            location = Location(name = "Location", url = ""),
            image = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
            episode = emptyList()
        )

    )

    RickAndMortyTheme {
        SuccessContent(
            state = EpisodeDetailUIState.Success(
                episode = sampleEpisode,
                characters = sampleCharacters,
                isLoadingCharacters = false,
                charactersError = null
            )
        )
    }
}
