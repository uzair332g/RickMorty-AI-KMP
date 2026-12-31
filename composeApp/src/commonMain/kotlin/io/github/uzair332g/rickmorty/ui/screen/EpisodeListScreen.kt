package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.app_title
import io.github.uzair332g.rickmorty.generated.resources.chat_title
import io.github.uzair332g.rickmorty.generated.resources.empty_no_episodes_found
import io.github.uzair332g.rickmorty.generated.resources.episode_details_click_label
import io.github.uzair332g.rickmorty.generated.resources.episodes_count
import io.github.uzair332g.rickmorty.generated.resources.error_unable_load_episodes
import io.github.uzair332g.rickmorty.generated.resources.footer_end_of_seasons
import io.github.uzair332g.rickmorty.generated.resources.label_episodes_seasons
import io.github.uzair332g.rickmorty.generated.resources.label_remaining_count
import io.github.uzair332g.rickmorty.generated.resources.season_title
import io.github.uzair332g.rickmorty.generated.resources.seasons_count
import io.github.uzair332g.rickmorty.presentation.model.EpisodeListData
import io.github.uzair332g.rickmorty.presentation.model.UIState
import io.github.uzair332g.rickmorty.presentation.viewmodel.EpisodeListViewModel
import io.github.uzair332g.rickmorty.presentation.viewmodel.groupBySeason
import io.github.uzair332g.rickmorty.ui.component.EmptyStateView
import io.github.uzair332g.rickmorty.ui.component.ErrorStateView
import io.github.uzair332g.rickmorty.ui.component.LoadingStateView
import io.github.uzair332g.rickmorty.ui.component.message
import io.github.uzair332g.rickmorty.ui.theme.OnPortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PreviewTheme
import io.github.uzair332g.rickmorty.ui.theme.portalAccent
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object EpisodeListDefaults {
    val cardWidth = 188.dp
    val cardHeight = 160.dp
    val avatarSize = 40.dp
    val avatarOverlap = 12.dp
    val avatarRing = 2.dp
    val fabClearance = 88.dp
}

@Composable
fun EpisodeListScreen(
    onEpisodeClick: (Int) -> Unit,
    onAskClick: () -> Unit,
    viewModel: EpisodeListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    EpisodeListScreenContent(
        uiState = uiState,
        onEpisodeClick = onEpisodeClick,
        onAskClick = onAskClick,
        onRetry = viewModel::refresh,
        onRefreshErrorDisplay = viewModel::onRefreshErrorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeListScreenContent(
    uiState: UIState<EpisodeListData>,
    onEpisodeClick: (Int) -> Unit,
    onAskClick: () -> Unit,
    onRetry: () -> Unit,
    onRefreshErrorDisplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    val listData = (uiState as? UIState.Success)?.data

    Scaffold(
        snackbarHost = { RefreshErrorSnackbar(error = listData?.refreshError, onDisplay = onRefreshErrorDisplay) },
        floatingActionButton = {
            val askLabel = stringResource(Res.string.chat_title)
            ExtendedFloatingActionButton(
                onClick = onAskClick,
                expanded = fabExpanded,
                containerColor = PortalGreen,
                contentColor = OnPortalGreen,
                modifier = Modifier.semantics { contentDescription = askLabel },
                icon = { Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null) },
                text = { Text(askLabel) },
            )
        },
        modifier = modifier,
    ) { padding ->
        val isRefreshing = (uiState as? UIState.Loading)?.isRefreshing == true || listData?.isRefreshing == true

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRetry,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val episodesBySeason = listData?.episodesBySeason
            if (!episodesBySeason.isNullOrEmpty()) {
                EpisodeList(episodesBySeason = episodesBySeason, listState = listState, onEpisodeClick = onEpisodeClick)
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    ListHeader(episodesBySeason = null)
                    Box(modifier = Modifier.weight(1f)) {
                        when (uiState) {
                            is UIState.Initial,
                            is UIState.Loading,
                            -> LoadingStateView()

                            is UIState.Success -> EmptyStateView(
                                message = stringResource(Res.string.empty_no_episodes_found),
                            )

                            is UIState.Error -> ErrorStateView(
                                title = stringResource(Res.string.error_unable_load_episodes),
                                message = uiState.error.message(),
                                onRetry = onRetry,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RefreshErrorSnackbar(error: DataError?, onDisplay: () -> Unit) {
    val hostState = remember { SnackbarHostState() }
    val message = error?.message()
    val currentOnDisplay by rememberUpdatedState(onDisplay)

    LaunchedEffect(message) {
        if (message != null) {
            hostState.showSnackbar(message)
            currentOnDisplay()
        }
    }
    SnackbarHost(hostState)
}

@Composable
private fun ListHeader(episodesBySeason: Map<Int, List<Episode>>?) {
    val titleBrush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, portalAccent))
    Column(
        modifier = Modifier.padding(
            start = MaterialTheme.spacing.extraLarge,
            end = MaterialTheme.spacing.extraLarge,
            top = MaterialTheme.spacing.section,
        ),
    ) {
        Text(
            text = stringResource(Res.string.app_title),
            style = MaterialTheme.typography.headlineLarge.copy(brush = titleBrush, fontWeight = FontWeight.Bold),
            modifier = Modifier.semantics { heading() },
        )
        if (episodesBySeason != null) {
            val episodeCount = episodesBySeason.values.sumOf { it.size }
            val seasonCount = episodesBySeason.size
            Text(
                text = stringResource(
                    Res.string.label_episodes_seasons,
                    pluralStringResource(Res.plurals.episodes_count, episodeCount, episodeCount),
                    pluralStringResource(Res.plurals.seasons_count, seasonCount, seasonCount),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EpisodeList(
    episodesBySeason: Map<Int, List<Episode>>,
    listState: LazyListState,
    onEpisodeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLarge),
        contentPadding = PaddingValues(bottom = EpisodeListDefaults.fabClearance),
    ) {
        item(key = HEADER_KEY) { ListHeader(episodesBySeason) }

        items(episodesBySeason.entries.toList(), key = { it.key }) { (season, seasonEpisodes) ->
            SeasonRow(
                seasonNumber = season,
                episodes = seasonEpisodes,
                onEpisodeClick = onEpisodeClick,
            )
        }

        item {
            Text(
                text = stringResource(Res.string.footer_end_of_seasons),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.extraLarge),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val HEADER_KEY = "header"

@Composable
private fun SeasonRow(
    seasonNumber: Int,
    episodes: List<Episode>,
    onEpisodeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        // Season name with its episode count beside it.
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.extraLarge,
                vertical = MaterialTheme.spacing.medium,
            ),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.season_title, seasonNumber),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .alignByBaseline()
                    .semantics { heading() },
            )
            Text(
                text = pluralStringResource(
                    Res.plurals.episodes_count,
                    episodes.size,
                    episodes.size,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alignByBaseline(),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.extraLarge),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        ) {
            items(episodes, key = { it.id }) { episode ->
                LandscapeEpisodeCard(
                    episode = episode,
                    onClick = { onEpisodeClick(episode.id) },
                )
            }
        }
    }
}

@Composable
private fun LandscapeEpisodeCard(episode: Episode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .width(EpisodeListDefaults.cardWidth)
            .height(EpisodeListDefaults.cardHeight)
            .clickable(
                onClickLabel = stringResource(Res.string.episode_details_click_label),
                onClick = onClick,
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.extraLarge),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            EpisodeCharacterAvatars(characterUrls = episode.characters)

            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny)) {
                Text(
                    text = episode.episodeCode,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = episode.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = episode.airDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EpisodeCharacterAvatars(characterUrls: List<String>, modifier: Modifier = Modifier) {
    val maxVisibleAvatars = 3
    val avatarUrls = characterUrls.take(maxVisibleAvatars).mapNotNull(::toCharacterAvatarUrl)

    if (avatarUrls.isEmpty()) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(-EpisodeListDefaults.avatarOverlap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        avatarUrls.forEach { avatarUrl ->
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(EpisodeListDefaults.avatarSize)
                    .border(EpisodeListDefaults.avatarRing, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    .clip(CircleShape)
                    // Shows while the image loads, or if it fails.
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentScale = ContentScale.Crop,
            )
        }

        val remaining = (characterUrls.size - maxVisibleAvatars).coerceAtLeast(0)
        if (remaining > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(EpisodeListDefaults.avatarSize)
                    .border(EpisodeListDefaults.avatarRing, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
            ) {
                Text(
                    text = stringResource(Res.string.label_remaining_count, remaining),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun toCharacterAvatarUrl(characterUrl: String): String? = characterUrl
    .substringAfterLast('/')
    .toIntOrNull()
    ?.let { "https://rickandmortyapi.com/api/character/avatar/$it.jpeg" }

@PreviewLightDark
@Composable
internal fun EpisodeListScreenPreview() {
    val sampleEpisodes = listOf(
        Episode(
            1,
            "Pilot",
            "December 2, 2013",
            "S01E01",
            listOf(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2",
            ),
            "",
        ),
        Episode(
            3,
            "Anatomy Park",
            "December 16, 2013",
            "S01E03",
            listOf(
                "https://rickandmortyapi.com/api/character/2",
                "https://rickandmortyapi.com/api/character/1",
            ),
            "",
        ),
        Episode(
            4,
            "A Rickle in Time",
            "July 26, 2015",
            "S02E01",
            listOf(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2",
                "https://rickandmortyapi.com/api/character/3",
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/1",
            ),
            "",
        ),
    )
    PreviewTheme {
        EpisodeListScreenContent(
            uiState = UIState.Success(EpisodeListData(episodesBySeason = sampleEpisodes.groupBySeason())),
            onEpisodeClick = {},
            onAskClick = {},
            onRetry = {},
            onRefreshErrorDisplay = {},
        )
    }
}
