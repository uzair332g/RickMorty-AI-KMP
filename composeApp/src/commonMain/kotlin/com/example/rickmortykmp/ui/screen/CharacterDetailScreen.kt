package com.example.rickmortykmp.ui.screen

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.model.Location
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.character_details_title
import com.example.rickmortykmp.generated.resources.content_description_back
import com.example.rickmortykmp.generated.resources.episodes_count
import com.example.rickmortykmp.generated.resources.error_unable_load_character
import com.example.rickmortykmp.generated.resources.label_appears_in
import com.example.rickmortykmp.generated.resources.label_gender
import com.example.rickmortykmp.generated.resources.label_last_known_location
import com.example.rickmortykmp.generated.resources.label_origin_title
import com.example.rickmortykmp.generated.resources.label_species
import com.example.rickmortykmp.generated.resources.label_type
import com.example.rickmortykmp.presentation.model.UIState
import com.example.rickmortykmp.presentation.viewmodel.CharacterDetailViewModel
import com.example.rickmortykmp.ui.component.ErrorStateView
import com.example.rickmortykmp.ui.component.LoadingStateView
import com.example.rickmortykmp.ui.component.colors
import com.example.rickmortykmp.ui.component.label
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme
import com.example.rickmortykmp.ui.theme.spacing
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
    viewModel: CharacterDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.character_details_title)) },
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
            is UIState.Initial,
            is UIState.Loading -> LoadingStateView(Modifier.padding(padding))

            is UIState.Success -> SuccessContent(
                character = state.data,
                modifier = Modifier.padding(padding)
            )

            is UIState.Error -> ErrorStateView(
                title = stringResource(Res.string.error_unable_load_character),
                message = state.message,
                onRetry = { viewModel.retry(characterId) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun SuccessContent(
    character: Character,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLarge)
    ) {
        CharacterHeaderCard(character = character)
        CharacterInfoCard(character = character)
    }
}

@Composable
private fun CharacterHeaderCard(character: Character, modifier: Modifier = Modifier) {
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(CharacterDetailDefaults.avatarSize)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Text(
                text = character.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
            val (statusContainerColor, statusContentColor) = character.status.colors()
            Surface(
                color = statusContainerColor,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = character.status.label(),
                    style = MaterialTheme.typography.labelLarge,
                    color = statusContentColor,
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.extraSmall
                    )
                )
            }
        }
    }
}

@Composable
private fun CharacterInfoCard(character: Character, modifier: Modifier = Modifier) {
    val rows = buildList {
        add(stringResource(Res.string.label_species) to character.species)
        if (character.type.isNotBlank()) add(stringResource(Res.string.label_type) to character.type)
        add(stringResource(Res.string.label_gender) to character.gender)
        add(stringResource(Res.string.label_origin_title) to character.origin.displayName)
        add(stringResource(Res.string.label_last_known_location) to character.location.displayName)
        add(
            stringResource(Res.string.label_appears_in) to
                pluralStringResource(Res.plurals.episodes_count, character.episode.size, character.episode.size)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.extraLarge)) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = MaterialTheme.spacing.medium))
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
private fun CharacterDetailScreenPreview() {
    RickAndMortyTheme {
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
                episode = listOf("1", "2", "3")
            )
        )
    }
}
