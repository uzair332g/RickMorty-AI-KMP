package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.Location
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.content_description_back
import io.github.uzair332g.rickmorty.generated.resources.content_description_portrait
import io.github.uzair332g.rickmorty.generated.resources.episodes_count
import io.github.uzair332g.rickmorty.generated.resources.error_unable_load_character
import io.github.uzair332g.rickmorty.generated.resources.label_appears_in
import io.github.uzair332g.rickmorty.generated.resources.label_last_known_location
import io.github.uzair332g.rickmorty.generated.resources.label_origin_title
import io.github.uzair332g.rickmorty.generated.resources.label_species_gender
import io.github.uzair332g.rickmorty.generated.resources.label_type
import io.github.uzair332g.rickmorty.presentation.model.UIState
import io.github.uzair332g.rickmorty.presentation.viewmodel.CharacterDetailViewModel
import io.github.uzair332g.rickmorty.ui.component.ErrorStateView
import io.github.uzair332g.rickmorty.ui.component.LoadingStateView
import io.github.uzair332g.rickmorty.ui.component.StatusLabel
import io.github.uzair332g.rickmorty.ui.component.message
import io.github.uzair332g.rickmorty.ui.theme.PreviewTheme
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object CharacterDetailDefaults {
    val avatarSize = 160.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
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
                character = state.data,
                modifier = Modifier.padding(padding),
            )

            is UIState.Error -> ErrorStateView(
                title = stringResource(Res.string.error_unable_load_character),
                message = state.error.message(),
                onRetry = { viewModel.retry(characterId) },
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun SuccessContent(character: Character, modifier: Modifier = Modifier) {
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
        CharacterHeader(character = character)
        CharacterInfoCard(character = character)
    }
}

@Composable
private fun CharacterHeader(character: Character, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        AsyncImage(
            model = character.image,
            contentDescription = stringResource(Res.string.content_description_portrait, character.name),
            modifier = Modifier
                .size(CharacterDetailDefaults.avatarSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentScale = ContentScale.Crop,
        )
        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = MaterialTheme.spacing.medium)
                .semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.label_species_gender, character.species, character.gender),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        StatusLabel(status = character.status)
    }
}

@Composable
private fun CharacterInfoCard(character: Character, modifier: Modifier = Modifier) {
    val rows = buildList {
        if (character.type.isNotBlank()) add(stringResource(Res.string.label_type) to character.type)
        add(stringResource(Res.string.label_origin_title) to character.origin.displayName)
        add(stringResource(Res.string.label_last_known_location) to character.location.displayName)
        add(
            stringResource(Res.string.label_appears_in) to
                pluralStringResource(Res.plurals.episodes_count, character.episode.size, character.episode.size),
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.extraLarge)) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MaterialTheme.spacing.large),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                InfoRow(label = label, value = value)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@PreviewLightDark
@Composable
internal fun CharacterDetailScreenPreview() {
    PreviewTheme {
        SuccessContent(
            character = Character(
                id = 1,
                name = "Rick Sanchez",
                status = CharacterStatus.Alive,
                species = "Human",
                type = "",
                gender = "Male",
                origin = Location(name = "Earth (C-137)", url = ""),
                location = Location(name = "Citadel of Ricks", url = ""),
                image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                episode = listOf("1", "2", "3"),
            ),
        )
    }
}
