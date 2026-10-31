package com.example.rickmortykmp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.koin.compose.viewmodel.koinViewModel
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.presentation.model.EpisodeListData
import com.example.rickmortykmp.presentation.model.UIState
import com.example.rickmortykmp.presentation.viewmodel.EpisodeListViewModel
import com.example.rickmortykmp.presentation.viewmodel.groupBySeason
import com.example.rickmortykmp.ui.component.EmptyStateView
import com.example.rickmortykmp.ui.component.ErrorStateView
import com.example.rickmortykmp.ui.component.LoadingStateView
import com.example.rickmortykmp.ui.theme.OnPortalGreen
import com.example.rickmortykmp.ui.theme.PortalGreen
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme
import com.example.rickmortykmp.ui.theme.spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.app_title
import com.example.rickmortykmp.generated.resources.chat_title
import com.example.rickmortykmp.generated.resources.empty_no_episodes_found
import com.example.rickmortykmp.generated.resources.episode_details_click_label
import com.example.rickmortykmp.generated.resources.episodes_count
import com.example.rickmortykmp.generated.resources.error_unable_load_episodes
import com.example.rickmortykmp.generated.resources.footer_end_of_seasons
import com.example.rickmortykmp.generated.resources.label_episodes_seasons
import com.example.rickmortykmp.generated.resources.label_remaining_count
import com.example.rickmortykmp.generated.resources.season_title
import com.example.rickmortykmp.generated.resources.seasons_count
import kotlinx.coroutines.launch

private object EpisodeListDefaults {
    val cardWidth = 188.dp
    val cardHeight = 144.dp
    val cardBorderWidth = 1.dp
    val cardElevation = 4.dp
    val avatarSize = 18.dp
    val overflowBadgeHorizontalPadding = 5.dp
    val overflowBadgeVerticalPadding = 1.dp
    val fabClearance = 88.dp
}

@Composable
fun EpisodeListScreen(
    onEpisodeClick: (Int) -> Unit,
    onAskClick: () -> Unit,
    viewModel: EpisodeListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    EpisodeListScreenContent(
        uiState = uiState,
        onEpisodeClick = onEpisodeClick,
        onAskClick = onAskClick,
        onRetry = viewModel::refresh
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EpisodeListScreenContent(
    uiState: UIState<EpisodeListData>,
    onEpisodeClick: (Int) -> Unit,
    onAskClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val titleBrush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, PortalGreen))

    val episodesBySeason = (uiState as? UIState.Success)?.data?.episodesBySeason?.takeIf { it.isNotEmpty() }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.app_title),
                        style = LocalTextStyle.current.copy(brush = titleBrush, fontWeight = FontWeight.Bold)
                    )
                },
                subtitle = if (episodesBySeason != null) {
                    { EpisodeCountsSubtitle(episodesBySeason) }
                } else {
                    null
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAskClick,
                containerColor = PortalGreen,
                contentColor = OnPortalGreen,
                icon = { Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null) },
                text = { Text(stringResource(Res.string.chat_title)) }
            )
        },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { padding ->
        val isRefreshing = (uiState as? UIState.Loading)?.isRefreshing == true

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRetry,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (uiState) {
                is UIState.Initial,
                is UIState.Loading -> LoadingStateView()

                is UIState.Success -> {
                    if (uiState.data.episodesBySeason.isEmpty()) {
                        EmptyStateView(message = stringResource(Res.string.empty_no_episodes_found))
                    } else {
                        EpisodeList(
                            episodesBySeason = uiState.data.episodesBySeason,
                            onEpisodeClick = onEpisodeClick
                        )
                    }
                }

                is UIState.Error -> ErrorStateView(
                    title = stringResource(Res.string.error_unable_load_episodes),
                    message = uiState.message,
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
private fun EpisodeCountsSubtitle(episodesBySeason: Map<Int, List<Episode>>) {
    val episodeCount = episodesBySeason.values.sumOf { it.size }
    val seasonCount = episodesBySeason.size
    Text(
        text = stringResource(
            Res.string.label_episodes_seasons,
            pluralStringResource(Res.plurals.episodes_count, episodeCount, episodeCount),
            pluralStringResource(Res.plurals.seasons_count, seasonCount, seasonCount)
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun EpisodeList(
    episodesBySeason: Map<Int, List<Episode>>,
    onEpisodeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val seasons = episodesBySeason.keys.toList()
    // Season rows are the first items, so the first visible index is the current season.
    // At the very bottom the last season may never reach the top, so it is picked explicitly.
    val currentSeason by remember(seasons) {
        derivedStateOf {
            val atBottom = !listState.canScrollForward && listState.canScrollBackward
            if (atBottom) seasons.last()
            else seasons.getOrElse(listState.firstVisibleItemIndex) { seasons.last() }
        }
    }
    val scope = rememberCoroutineScope()

    Column(modifier = modifier.fillMaxSize()) {
        SeasonChips(
            seasons = seasons,
            currentSeason = currentSeason,
            onSeasonClick = { season -> scope.launch { listState.animateScrollToItem(seasons.indexOf(season)) } }
        )
        SeasonList(episodesBySeason = episodesBySeason, listState = listState, onEpisodeClick = onEpisodeClick)
    }
}

@Composable
private fun SeasonChips(seasons: List<Int>, currentSeason: Int, onSeasonClick: (Int) -> Unit) {
    val chipsState = rememberLazyListState()
    LaunchedEffect(currentSeason) {
        chipsState.animateScrollToItem(seasons.indexOf(currentSeason))
    }

    LazyRow(
        state = chipsState,
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.extraLarge),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
    ) {
        items(seasons) { season ->
            FilterChip(
                selected = season == currentSeason,
                onClick = { onSeasonClick(season) },
                label = { Text(stringResource(Res.string.season_title, season)) }
            )
        }
    }
}

@Composable
private fun SeasonList(
    episodesBySeason: Map<Int, List<Episode>>,
    listState: LazyListState,
    onEpisodeClick: (Int) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.section),
        contentPadding = PaddingValues(
            start = MaterialTheme.spacing.extraLarge,
            top = MaterialTheme.spacing.extraLarge,
            end = MaterialTheme.spacing.extraLarge,
            bottom = EpisodeListDefaults.fabClearance
        )
    ) {
        items(episodesBySeason.entries.toList()) { (season, seasonEpisodes) ->
            SeasonRow(
                seasonNumber = season,
                episodes = seasonEpisodes,
                onEpisodeClick = onEpisodeClick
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item { Spacer(Modifier.height(MaterialTheme.spacing.extraLarge)) }
    }
}

@Composable
private fun SeasonRow(
    seasonNumber: Int,
    episodes: List<Episode>,
    onEpisodeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MaterialTheme.spacing.medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.season_title, seasonNumber),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = pluralStringResource(
                        Res.plurals.episodes_count,
                        episodes.size,
                        episodes.size
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.extraSmall
                    )
                )
            }
        }


        LazyRow(
            contentPadding = PaddingValues(end = MaterialTheme.spacing.extraExtraLarge),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            items(episodes) { episode ->
                LandscapeEpisodeCard(
                    episode = episode,
                    onClick = { onEpisodeClick(episode.id) }
                )
            }
        }
    }
}

@Composable
private fun LandscapeEpisodeCard(
    episode: Episode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(EpisodeListDefaults.cardWidth)
            .height(EpisodeListDefaults.cardHeight)
            .clickable(
                onClickLabel = stringResource(Res.string.episode_details_click_label),
                onClick = onClick
            ),
        border = BorderStroke(
            width = EpisodeListDefaults.cardBorderWidth,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = EpisodeListDefaults.cardElevation),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.extraLarge)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = episode.episodeCode,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = MaterialTheme.spacing.large,
                            vertical = MaterialTheme.spacing.small
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                    Text(
                        text = episode.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = episode.airDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EpisodeCharacterAvatars(characterUrls = episode.characters)
                }
            }
        }
    }
}

@Composable
private fun EpisodeCharacterAvatars(
    characterUrls: List<String>,
    modifier: Modifier = Modifier
) {
    val maxVisibleAvatars = 3
    val avatarUrls = characterUrls.take(maxVisibleAvatars).mapNotNull(::toCharacterAvatarUrl)

    if (avatarUrls.isEmpty()) return

    Row(
        modifier = modifier.padding(top = MaterialTheme.spacing.tiny),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        avatarUrls.forEach { avatarUrl ->
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(EpisodeListDefaults.avatarSize)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        val remaining = (characterUrls.size - maxVisibleAvatars).coerceAtLeast(0)
        if (remaining > 0) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
                shape = CircleShape
            ) {
                Text(
                    text = stringResource(Res.string.label_remaining_count, remaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = EpisodeListDefaults.overflowBadgeHorizontalPadding,
                        vertical = EpisodeListDefaults.overflowBadgeVerticalPadding
                    )
                )
            }
        }
    }
}

private fun toCharacterAvatarUrl(characterUrl: String): String? =
    characterUrl
        .substringAfterLast('/')
        .toIntOrNull()
        ?.let { "https://rickandmortyapi.com/api/character/avatar/$it.jpeg" }

@Preview
@Composable
private fun EpisodeListScreenPreview() {
    val sampleEpisodes = listOf(
        Episode(
            1,
            "Pilot",
            "December 2, 2013",
            "S01E01",
            listOf(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2"
            ),
            ""
        ),
        Episode(
            3,
            "Anatomy Park",
            "December 16, 2013",
            "S01E03",
            listOf(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2"
            ),
            ""
        ),
        Episode(4, "A Rickle in Time", "July 26, 2015", "S02E01", emptyList(), "")
    )
    RickAndMortyTheme {
        EpisodeListScreenContent(
            uiState = UIState.Success(EpisodeListData(episodesBySeason = sampleEpisodes.groupBySeason())),
            onEpisodeClick = {},
            onAskClick = {},
            onRetry = {}
        )
    }
}
