package io.github.uzair332g.rickmorty.presentation.model

import io.github.uzair332g.rickmorty.domain.model.DataError

sealed class UIState<out T> {

    data object Initial : UIState<Nothing>()

    data class Loading(val isRefreshing: Boolean = false) : UIState<Nothing>()

    data class Success<T>(val data: T) : UIState<T>()

    data class Error(val error: DataError) : UIState<Nothing>()
}
