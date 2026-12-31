package io.github.uzair332g.rickmorty.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.button_try_again
import io.github.uzair332g.rickmorty.generated.resources.content_description_loading
import io.github.uzair332g.rickmorty.generated.resources.error_default_title
import io.github.uzair332g.rickmorty.ui.theme.OnPortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PortalGreen
import io.github.uzair332g.rickmorty.ui.theme.PreviewTheme
import io.github.uzair332g.rickmorty.ui.theme.portalAccent
import io.github.uzair332g.rickmorty.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoadingStateView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        PortalLoader()
    }
}

@Composable
fun PortalLoader(modifier: Modifier = Modifier, size: Dp = PortalBadgeSize) {
    val label = stringResource(Res.string.content_description_loading)
    val primary = MaterialTheme.colorScheme.primary
    val accent = portalAccent
    val transition = rememberInfiniteTransition()
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(PORTAL_SPIN_MILLIS, easing = LinearEasing)),
    )
    val glow by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PORTAL_SPIN_MILLIS / 2), RepeatMode.Reverse),
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
    ) {
        val radius = this.size.minDimension / 2
        drawCircle(
            brush = Brush.radialGradient(listOf(PortalGreen.copy(alpha = 0.35f * glow), Color.Transparent)),
            radius = radius,
        )

        val stroke = radius * 0.08f
        val outerRadius = radius * 0.72f
        rotate(rotation) {
            drawComet(listOf(primary, accent), outerRadius, stroke, sweepAngle = 300f)
        }
        rotate(-rotation * 1.5f) {
            drawComet(listOf(accent), outerRadius * 0.6f, stroke * 0.6f, sweepAngle = 240f)
        }
    }
}

@Composable
fun ErrorStateView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier, title: String? = null) {
    StateMessage(
        icon = Icons.Filled.CloudOff,
        title = title ?: stringResource(Res.string.error_default_title),
        message = message,
        modifier = modifier,
    ) {
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = PortalGreen, contentColor = OnPortalGreen),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(Res.string.button_try_again))
        }
    }
}

@Composable
fun EmptyStateView(message: String, modifier: Modifier = Modifier) {
    StateMessage(icon = Icons.Filled.SearchOff, title = message, modifier = modifier)
}

@Composable
private fun StateMessage(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val brandBrush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, portalAccent))

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.screen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large, Alignment.CenterVertically),
    ) {
        PortalBadge(icon = icon, brush = brandBrush)
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(brush = brandBrush, fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (action != null) {
            Spacer(Modifier.height(MaterialTheme.spacing.small))
            action()
        }
    }
}

@Composable
private fun PortalBadge(icon: ImageVector, brush: Brush) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(PortalBadgeSize)
            .background(
                Brush.radialGradient(listOf(PortalGreen.copy(alpha = 0.35f), Color.Transparent)),
                CircleShape,
            )
            .padding(PortalBadgeGlow)
            .border(PortalBadgeRing, brush, CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = portalAccent,
            modifier = Modifier.size(PortalBadgeIconSize),
        )
    }
}

// The spread copies an array of a few colour stops, which is negligible.
@Suppress("SpreadOperator")
private fun DrawScope.drawComet(colors: List<Color>, radius: Float, stroke: Float, sweepAngle: Float) {
    val stops = buildList {
        add(0f to Color.Transparent)
        add(COMET_TAIL_START_DEGREES / FULL_CIRCLE_DEGREES to Color.Transparent)
        colors.forEachIndexed { index, color ->
            add((COMET_TAIL_START_DEGREES + sweepAngle * (index + 1) / colors.size) / FULL_CIRCLE_DEGREES to color)
        }
    }
    drawArc(
        brush = Brush.sweepGradient(*stops.toTypedArray()),
        startAngle = COMET_TAIL_START_DEGREES,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
}

private val PortalBadgeSize = 136.dp
private val PortalBadgeGlow = 16.dp
private val PortalBadgeRing = 3.dp
private val PortalBadgeIconSize = 48.dp
private const val PORTAL_SPIN_MILLIS = 1400
private const val COMET_TAIL_START_DEGREES = 10f
private const val FULL_CIRCLE_DEGREES = 360f

@PreviewLightDark
@Composable
internal fun LoadingStateViewPreview() {
    PreviewTheme {
        LoadingStateView()
    }
}

@PreviewLightDark
@Composable
internal fun ErrorStateViewPreview() {
    PreviewTheme {
        ErrorStateView(
            message = "Failed to load data.",
            onRetry = {},
        )
    }
}

@PreviewLightDark
@Composable
internal fun EmptyStateViewPreview() {
    PreviewTheme {
        EmptyStateView(
            message = "No items found.",
        )
    }
}
