package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.Location
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.character_details_click_label
import io.github.uzair332g.rickmorty.generated.resources.content_description_back
import io.github.uzair332g.rickmorty.generated.resources.error_unable_load_episode
import io.github.uzair332g.rickmorty.generated.resources.label_aired
import io.github.uzair332g.rickmorty.generated.resources.label_species_gender
import io.github.uzair332g.rickmorty.generated.resources.label_status_count
import io.github.uzair332g.rickmorty.generated.resources.section_characters
import io.github.uzair332g.rickmorty.presentation.model.EpisodeDetailData
import io.github.uzair332g.rickmorty.presentation.model.UIState
import io.github.uzair332g.rickmorty.presentation.viewmodel.EpisodeDetailViewModel
import io.github.uzair332g.rickmorty.ui.component.ErrorStateView
import io.github.uzair332g.rickmorty.ui.component.LoadingStateView
import io.github.uzair332g.rickmorty.ui.component.PortalLoader
import io.github.uzair332g.rickmorty.ui.component.StatusLabel
import io.github.uzair332g.rickmorty.ui.component.label
import io.github.uzair332g.rickmorty.ui.component.message
import io.github.uzair332g.rickmorty.ui.theme.PreviewTheme
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object EpisodeDetailDefaults {
    val characterLoadingHeight = 120.dp
    val characterAvatarSize = 72.dp
    val characterLoaderSize = 96.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodeDetailScreen(
    episodeId: Int,
    onNavigateBack: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EpisodeDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(episodeId) {
        viewModel.loadEpisode(episodeId)
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.content_description_back),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        when (val state = uiState) {
            is UIState.Initial,
            is UIState.Loading,
            -> LoadingStateView(Modifier.padding(padding))

            is UIState.Success -> SuccessContent(
                data = state.data,
                onCharacterClick = onCharacterClick,
                modifier = Modifier.padding(padding),
            )

            is UIState.Error -> ErrorStateView(
                title = stringResource(Res.string.error_unable_load_episode),
                message = state.error.message(),
                onRetry = { viewModel.retry(episodeId) },
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun SuccessContent(data: EpisodeDetailData, onCharacterClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = MaterialTheme.spacing.extraLarge,
                end = MaterialTheme.spacing.extraLarge,
                bottom = MaterialTheme.spacing.section,
            ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section),
    ) {
        EpisodeHeader(episode = data.episode)
        CharactersSection(
            characterCount = data.episode.characters.size,
            characters = data.characters,
            isLoading = data.isLoadingCharacters,
            error = data.charactersError,
            onCharacterClick = onCharacterClick,
        )
    }
}

@Composable
private fun EpisodeHeader(episode: Episode, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        Text(
            text = episode.episodeCode,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = episode.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.label_aired, episode.airDate),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CharactersSection(
    characterCount: Int,
    characters: List<Character>?,
    isLoading: Boolean,
    error: DataError?,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
            Text(
                text = stringResource(Res.string.section_characters),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .alignByBaseline()
                    .semantics { heading() },
            )
            Text(
                text = "$characterCount",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alignByBaseline(),
            )
        }

        if (!characters.isNullOrEmpty()) {
            CharacterStatusSummary(characters = characters)
        }

        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(EpisodeDetailDefaults.characterLoadingHeight),
                contentAlignment = Alignment.Center,
            ) { PortalLoader(size = EpisodeDetailDefaults.characterLoaderSize) }

            error != null -> Text(
                text = error.message(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.spacing.extraLarge),
            )

            characters != null -> CharacterGrid(
                characters = characters,
                onCharacterClick = onCharacterClick,
            )
        }
    }
}

@Composable
private fun CharacterStatusSummary(characters: List<Character>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLarge),
    ) {
        CharacterStatus.entries.forEach { status ->
            val count = characters.count { it.status == status }
            if (count > 0) {
                StatusLabel(
                    status = status,
                    text = stringResource(Res.string.label_status_count, status.label(), count),
                )
            }
        }
    }
}

@Composable
private fun CharacterGrid(characters: List<Character>, onCharacterClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        characters.chunked(2).forEach { rowCharacters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            ) {
                rowCharacters.forEach { character ->
                    CharacterCard(
                        character = character,
                        onClick = { onCharacterClick(character.id) },
                        modifier = Modifier.weight(1f),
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
private fun CharacterCard(character: Character, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(Res.string.character_details_click_label),
                onClick = onClick,
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = null,
                modifier = Modifier
                    .size(EpisodeDetailDefaults.characterAvatarSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentScale = ContentScale.Crop,
            )
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    Res.string.label_species_gender,
                    character.species,
                    character.gender,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StatusLabel(status = character.status)
        }
    }
}

@PreviewLightDark
@Composable
internal fun EpisodeDetailScreenPreview() {
    val sampleEpisode = Episode(
        id = 1,
        name = "Pilot",
        airDate = "December 2, 2013",
        episodeCode = "S01E01",
        characters = listOf("1", "2", "3", "4"),
        url = "",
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
            episode = emptyList(),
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
            episode = emptyList(),
        ),
        Character(
            id = 3,
            name = "Summer Smith",
            status = CharacterStatus.Alive,
            species = "Human",
            type = "",
            gender = "Female",
            origin = Location(name = "origin", url = ""),
            location = Location(name = "Location", url = ""),
            image = "https://rickandmortyapi.com/api/character/avatar/3.jpeg",
            episode = emptyList(),
        ),

    )

    PreviewTheme {
        SuccessContent(
            data = EpisodeDetailData(
                episode = sampleEpisode,
                characters = sampleCharacters,
                isLoadingCharacters = false,
                charactersError = null,
            ),
            onCharacterClick = {},
        )
    }
}
