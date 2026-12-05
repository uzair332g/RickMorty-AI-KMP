package io.github.uzair332g.rickmorty.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.preview_avatar_morty
import io.github.uzair332g.rickmorty.generated.resources.preview_avatar_rick
import io.github.uzair332g.rickmorty.generated.resources.preview_avatar_summer
import org.jetbrains.compose.resources.painterResource

/**
 * Wraps previews so they look like the app and render the same every time: an opaque background
 * (screenshots would otherwise be transparent) and bundled avatars instead of network images.
 */
@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun PreviewTheme(content: @Composable () -> Unit) {
    RickAndMortyTheme {
        val rick = painterResource(Res.drawable.preview_avatar_rick)
        val morty = painterResource(Res.drawable.preview_avatar_morty)
        val summer = painterResource(Res.drawable.preview_avatar_summer)
        val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
        // Screenshot tests don't set inspection mode by themselves, and Coil only uses the handler in it.
        CompositionLocalProvider(
            LocalInspectionMode provides true,
            LocalAsyncImagePreviewHandler provides AsyncImagePreviewHandler { _, request ->
                val painter = when (request.data.toString().substringAfterLast('/')) {
                    "1.jpeg" -> rick
                    "2.jpeg" -> morty
                    "3.jpeg" -> summer
                    else -> placeholder
                }
                AsyncImagePainter.State.Loading(painter)
            },
        ) {
            Surface(color = MaterialTheme.colorScheme.background, content = content)
        }
    }
}
