package io.github.uzair332g.rickmorty.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.status_alive
import io.github.uzair332g.rickmorty.generated.resources.status_dead
import io.github.uzair332g.rickmorty.generated.resources.status_unknown
import io.github.uzair332g.rickmorty.ui.theme.AliveGreen
import io.github.uzair332g.rickmorty.ui.theme.DeadRed
import io.github.uzair332g.rickmorty.ui.theme.UnknownGray
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CharacterStatus.label(): String = when (this) {
    CharacterStatus.Alive -> stringResource(Res.string.status_alive)
    CharacterStatus.Dead -> stringResource(Res.string.status_dead)
    CharacterStatus.Unknown -> stringResource(Res.string.status_unknown)
}

internal fun CharacterStatus.dotColor(): Color = when (this) {
    CharacterStatus.Alive -> AliveGreen
    CharacterStatus.Dead -> DeadRed
    CharacterStatus.Unknown -> UnknownGray
}

@Composable
internal fun StatusLabel(
    status: CharacterStatus,
    modifier: Modifier = Modifier,
    text: String = status.label()
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(status.dotColor(), CircleShape)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
