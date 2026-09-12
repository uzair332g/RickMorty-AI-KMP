package com.example.rickmortykmp.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.status_alive
import com.example.rickmortykmp.generated.resources.status_dead
import com.example.rickmortykmp.generated.resources.status_unknown
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CharacterStatus.colors(): Pair<Color, Color> = when (this) {
    CharacterStatus.Alive -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    CharacterStatus.Dead -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    CharacterStatus.Unknown -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
}

@Composable
internal fun CharacterStatus.label(): String = when (this) {
    CharacterStatus.Alive -> stringResource(Res.string.status_alive)
    CharacterStatus.Dead -> stringResource(Res.string.status_dead)
    CharacterStatus.Unknown -> stringResource(Res.string.status_unknown)
}
