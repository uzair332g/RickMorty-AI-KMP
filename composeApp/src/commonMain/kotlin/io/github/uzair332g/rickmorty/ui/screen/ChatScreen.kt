package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.uzair332g.rickmorty.ai.AssistantError
import io.github.uzair332g.rickmorty.ai.EntityReference
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.button_try_again
import io.github.uzair332g.rickmorty.generated.resources.chat_empty_subtitle
import io.github.uzair332g.rickmorty.generated.resources.chat_empty_title
import io.github.uzair332g.rickmorty.generated.resources.chat_error_invalid_key
import io.github.uzair332g.rickmorty.generated.resources.chat_error_missing_key
import io.github.uzair332g.rickmorty.generated.resources.chat_error_network
import io.github.uzair332g.rickmorty.generated.resources.chat_error_quota
import io.github.uzair332g.rickmorty.generated.resources.chat_error_service
import io.github.uzair332g.rickmorty.generated.resources.chat_error_timeout
import io.github.uzair332g.rickmorty.generated.resources.chat_error_too_many_steps
import io.github.uzair332g.rickmorty.generated.resources.chat_input_hint
import io.github.uzair332g.rickmorty.generated.resources.chat_send
import io.github.uzair332g.rickmorty.generated.resources.chat_stop
import io.github.uzair332g.rickmorty.generated.resources.chat_suggestion_dead_ricks
import io.github.uzair332g.rickmorty.generated.resources.chat_suggestion_earth
import io.github.uzair332g.rickmorty.generated.resources.chat_suggestion_pilot
import io.github.uzair332g.rickmorty.generated.resources.chat_thinking
import io.github.uzair332g.rickmorty.generated.resources.chat_title
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_character_lookup
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_characters
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_episodes
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_locations
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_season
import io.github.uzair332g.rickmorty.generated.resources.content_description_back
import io.github.uzair332g.rickmorty.generated.resources.privacy_full_policy
import io.github.uzair332g.rickmorty.generated.resources.privacy_note
import io.github.uzair332g.rickmorty.generated.resources.privacy_ok
import io.github.uzair332g.rickmorty.generated.resources.privacy_provider
import io.github.uzair332g.rickmorty.generated.resources.privacy_stored
import io.github.uzair332g.rickmorty.generated.resources.privacy_title
import io.github.uzair332g.rickmorty.generated.resources.privacy_where
import io.github.uzair332g.rickmorty.presentation.model.ChatMessage
import io.github.uzair332g.rickmorty.presentation.model.ChatUiState
import io.github.uzair332g.rickmorty.presentation.viewmodel.ChatViewModel
import io.github.uzair332g.rickmorty.ui.theme.OnPortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PreviewTheme
import io.github.uzair332g.rickmorty.ui.theme.portalAccent
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val BubbleMaxWidth = 320.dp
private val AssistantIconSize = 20.dp
private val InputShape = RoundedCornerShape(28.dp)
private val DotSize = 8.dp
private val EmptyChatMaxWidth = 480.dp

// Keeps the conversation a readable column on desktop and tablets instead of spanning the window.
private val ChatMaxWidth = 840.dp
private val EmptyChatIconSize = 48.dp
private val ToolIconSize = 16.dp
private const val DOT_ANIMATION_MILLIS = 600
private val UserBubbleShape =
    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp)

@Composable
fun ChatScreen(
    onNavigateBack: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onEpisodeClick: (Int) -> Unit,
    viewModel: ChatViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    ChatScreenContent(
        uiState = uiState,
        onSend = viewModel::send,
        onStop = viewModel::stop,
        onRetry = viewModel::retry,
        onReferenceClick = { reference ->
            when (reference) {
                is EntityReference.Character -> onCharacterClick(reference.id)
                is EntityReference.Episode -> onEpisodeClick(reference.id)
            }
        },
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatScreenContent(
    uiState: ChatUiState,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onReferenceClick: (EntityReference) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.chat_title)) },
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
        bottomBar = {
            ChatInput(isThinking = uiState.isThinking, onSend = onSend, onStop = onStop)
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (uiState.messages.isEmpty()) {
                EmptyChat(onSend = onSend, modifier = Modifier.align(Alignment.Center))
            } else {
                MessageList(
                    uiState = uiState,
                    onRetry = onRetry,
                    onReferenceClick = onReferenceClick,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = ChatMaxWidth),
                )
            }
        }
    }
}

@Composable
private fun MessageList(
    uiState: ChatUiState,
    onRetry: () -> Unit,
    onReferenceClick: (EntityReference) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val itemCount = uiState.messages.size + if (uiState.isThinking) 1 else 0

    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MaterialTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLarge),
    ) {
        itemsIndexed(uiState.messages, contentType = { _, message -> message::class }) { index, message ->
            val canRetry = message is ChatMessage.Error && message.error.isRetryable &&
                index == uiState.messages.lastIndex && !uiState.isThinking
            MessageItem(message, onRetry = onRetry.takeIf { canRetry }, onReferenceClick = onReferenceClick)
        }
        if (uiState.isThinking) {
            item(key = THINKING_KEY, contentType = THINKING_KEY) { ThinkingRow(tool = uiState.currentTool) }
        }
    }
}

private const val THINKING_KEY = "thinking"

@Composable
private fun MessageItem(message: ChatMessage, onRetry: (() -> Unit)?, onReferenceClick: (EntityReference) -> Unit) {
    when (message) {
        is ChatMessage.User -> UserBubble(message.text)
        is ChatMessage.Assistant -> AssistantMessage(message.text, message.references, onReferenceClick)
        is ChatMessage.Error -> ErrorBubble(message.error, onRetry)
    }
}

@Composable
private fun UserBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = UserBubbleShape,
            modifier = Modifier.widthIn(max = BubbleMaxWidth),
        ) {
            Box(
                modifier = Modifier.padding(
                    horizontal = MaterialTheme.spacing.extraLarge,
                    vertical = MaterialTheme.spacing.large,
                ),
            ) {
                SelectableText(text)
            }
        }
    }
}

@Composable
private fun AssistantMessage(
    text: String,
    references: List<EntityReference>,
    onReferenceClick: (EntityReference) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = portalAccent,
            modifier = Modifier
                .padding(top = MaterialTheme.spacing.tiny)
                .size(AssistantIconSize),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            SelectableText(text)
            if (references.isNotEmpty()) ReferenceChips(references, onReferenceClick)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReferenceChips(references: List<EntityReference>, onClick: (EntityReference) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        references.forEach { reference ->
            AssistChip(
                onClick = { onClick(reference) },
                label = { Text(reference.label()) },
                leadingIcon = {
                    Icon(
                        imageVector = reference.icon(),
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                    )
                },
                colors = AssistChipDefaults.assistChipColors(leadingIconContentColor = portalAccent),
            )
        }
    }
}

private fun EntityReference.label(): String = when (this) {
    is EntityReference.Character -> name
    is EntityReference.Episode -> "$code · $name"
}

private fun EntityReference.icon(): ImageVector = when (this) {
    is EntityReference.Character -> Icons.Filled.Person
    is EntityReference.Episode -> Icons.Filled.Movie
}

@Composable
private fun ErrorBubble(error: AssistantError, onRetry: (() -> Unit)?) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .widthIn(max = BubbleMaxWidth)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.large)) {
            Text(text = stringResource(error.label()), style = MaterialTheme.typography.bodyLarge)
            if (onRetry != null) {
                TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(Res.string.button_try_again))
                }
            }
        }
    }
}

@Composable
private fun SelectableText(text: String) {
    SelectionContainer {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ThinkingRow(tool: String?) {
    val transition = rememberInfiniteTransition()
    val iconAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(DOT_ANIMATION_MILLIS * 2), RepeatMode.Reverse),
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = portalAccent,
            modifier = Modifier
                .padding(top = MaterialTheme.spacing.tiny)
                .size(AssistantIconSize)
                .alpha(iconAlpha),
        )
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
            TypingDots(transition)
            if (tool != null) ToolChip(tool)
        }
    }
}

@Composable
private fun TypingDots(transition: InfiniteTransition) {
    val thinking = stringResource(Res.string.chat_thinking)
    Row(
        modifier = Modifier
            .height(AssistantIconSize)
            .semantics { contentDescription = thinking },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(DOT_ANIMATION_MILLIS),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * DOT_ANIMATION_MILLIS / 3),
                ),
            )
            Box(
                modifier = Modifier
                    .size(DotSize)
                    .alpha(alpha)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
            )
        }
    }
}

@Composable
private fun ToolChip(tool: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.large,
                vertical = MaterialTheme.spacing.small,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Icon(imageVector = toolIcon(tool), contentDescription = null, modifier = Modifier.size(ToolIconSize))
            Text(text = stringResource(toolLabel(tool)), style = MaterialTheme.typography.labelLarge)
        }
    }
}

private val AssistantError.isRetryable: Boolean
    get() = this == AssistantError.Network || this == AssistantError.ServiceUnavailable ||
        this == AssistantError.Timeout

private fun AssistantError.label(): StringResource = when (this) {
    AssistantError.MissingKey -> Res.string.chat_error_missing_key
    AssistantError.InvalidKey -> Res.string.chat_error_invalid_key
    AssistantError.QuotaExceeded -> Res.string.chat_error_quota
    AssistantError.TooManySteps -> Res.string.chat_error_too_many_steps
    AssistantError.ServiceUnavailable -> Res.string.chat_error_service
    AssistantError.Timeout -> Res.string.chat_error_timeout
    AssistantError.Network -> Res.string.chat_error_network
}

private fun toolLabel(tool: String?): StringResource = when (tool) {
    "search_characters" -> Res.string.chat_tool_characters
    "get_character", "get_characters_by_ids" -> Res.string.chat_tool_character_lookup
    "get_characters_in_season" -> Res.string.chat_tool_season
    "search_locations" -> Res.string.chat_tool_locations
    "search_episodes" -> Res.string.chat_tool_episodes
    else -> Res.string.chat_thinking
}

private fun toolIcon(tool: String): ImageVector = when (tool) {
    "search_locations" -> Icons.Filled.Public
    "search_episodes", "get_characters_in_season" -> Icons.Filled.Movie
    else -> Icons.Filled.Person
}

@Composable
private fun EmptyChat(onSend: (String) -> Unit, modifier: Modifier = Modifier) {
    val suggestions = listOf(
        Icons.Filled.Person to stringResource(Res.string.chat_suggestion_dead_ricks),
        Icons.Filled.Movie to stringResource(Res.string.chat_suggestion_pilot),
        Icons.Filled.Public to stringResource(Res.string.chat_suggestion_earth),
    )
    val greetingBrush = Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.primary, portalAccent),
    )

    Column(
        modifier = modifier
            .widthIn(max = EmptyChatMaxWidth)
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = portalAccent,
            modifier = Modifier.size(EmptyChatIconSize),
        )
        Text(
            text = stringResource(Res.string.chat_empty_title),
            style = MaterialTheme.typography.headlineSmall.copy(brush = greetingBrush),
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(Res.string.chat_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        suggestions.forEach { (icon, suggestion) ->
            SuggestionCard(icon = icon, text = suggestion, onClick = { onSend(suggestion) })
        }
    }
}

@Composable
private fun SuggestionCard(icon: ImageVector, text: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.extraLarge),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = portalAccent)
            Text(text = text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ChatInput(isThinking: Boolean, onSend: (String) -> Unit, onStop: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val submit = {
        if (!isThinking && text.isNotBlank()) {
            onSend(text)
            text = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(stringResource(Res.string.chat_input_hint)) },
            maxLines = 4,
            shape = InputShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { submit() }),
            trailingIcon = {
                SendOrStopButton(
                    isThinking = isThinking,
                    canSend = text.isNotBlank(),
                    onSend = submit,
                    onStop = onStop,
                    modifier = Modifier.padding(end = MaterialTheme.spacing.small),
                )
            },
            modifier = Modifier
                .widthIn(max = ChatMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.extraLarge)
                .padding(top = MaterialTheme.spacing.medium)
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Enter && !event.isShiftPressed && event.type == KeyEventType.KeyDown) {
                        submit()
                        true
                    } else {
                        false
                    }
                },
        )
        PrivacyNote()
    }
}

// Questions leave the device, so the chat says where they go before the first one is sent.
@Composable
private fun PrivacyNote() {
    var showDetails by rememberSaveable { mutableStateOf(false) }
    TextButton(
        onClick = { showDetails = true },
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
    ) {
        Text(text = stringResource(Res.string.privacy_note), style = MaterialTheme.typography.labelMedium)
    }
    if (showDetails) PrivacyDialog(onDismiss = { showDetails = false })
}

@Composable
private fun PrivacyDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.privacy_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            ) {
                listOf(Res.string.privacy_where, Res.string.privacy_stored, Res.string.privacy_provider).forEach {
                    Text(text = stringResource(it), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.privacy_ok)) }
        },
        dismissButton = {
            TextButton(onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) }) {
                Text(stringResource(Res.string.privacy_full_policy))
            }
        },
    )
}

private const val PRIVACY_POLICY_URL = "https://github.com/uzair332g/RickMorty-AI-KMP/blob/main/PRIVACY.md"

// While the AI is thinking, Send turns into Stop.
@Composable
private fun SendOrStopButton(
    isThinking: Boolean,
    canSend: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = IconButtonDefaults.filledIconButtonColors(
        containerColor = PortalGreen,
        contentColor = OnPortalGreen,
    )
    if (isThinking) {
        FilledIconButton(onClick = onStop, colors = colors, modifier = modifier) {
            Icon(imageVector = Icons.Filled.Stop, contentDescription = stringResource(Res.string.chat_stop))
        }
    } else {
        FilledIconButton(onClick = onSend, enabled = canSend, colors = colors, modifier = modifier) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(Res.string.chat_send),
            )
        }
    }
}

@PreviewLightDark
@Composable
internal fun ChatScreenPreview() {
    PreviewTheme {
        ChatScreenContent(
            uiState = ChatUiState(
                messages = listOf(
                    ChatMessage.User("Which Ricks are dead?"),
                    ChatMessage.Assistant(
                        text = "Here are 3 dead Ricks: Alien Rick, Cop Rick and Simple Rick.",
                        references = listOf(
                            EntityReference.Character(15, "Alien Rick"),
                            EntityReference.Character(56, "Cop Rick"),
                            EntityReference.Character(318, "Simple Rick"),
                        ),
                    ),
                    ChatMessage.User("And Mortys?"),
                ),
                isThinking = true,
                currentTool = "search_characters",
            ),
            onSend = {},
            onStop = {},
            onRetry = {},
            onReferenceClick = {},
            onNavigateBack = {},
        )
    }
}

@PreviewLightDark
@Composable
internal fun ChatScreenEmptyPreview() {
    PreviewTheme {
        ChatScreenContent(
            uiState = ChatUiState(),
            onSend = {},
            onStop = {},
            onRetry = {},
            onReferenceClick = {},
            onNavigateBack = {},
        )
    }
}
