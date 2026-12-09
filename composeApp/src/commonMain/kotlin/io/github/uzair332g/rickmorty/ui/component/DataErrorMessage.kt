package io.github.uzair332g.rickmorty.ui.component

import androidx.compose.runtime.Composable
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.error_no_connection
import io.github.uzair332g.rickmorty.generated.resources.error_not_found
import io.github.uzair332g.rickmorty.generated.resources.error_server
import io.github.uzair332g.rickmorty.generated.resources.error_unknown
import org.jetbrains.compose.resources.stringResource

/** The localized message the user sees for this error. */
@Composable
fun DataError.message(): String = stringResource(
    when (this) {
        DataError.NoConnection -> Res.string.error_no_connection
        DataError.NotFound -> Res.string.error_not_found
        DataError.Server -> Res.string.error_server
        DataError.Unknown -> Res.string.error_unknown
    },
)
