package io.github.uzair332g.rickmorty.presentation.model

sealed class UIState<out T> {

    data object Initial : UIState<Nothing>()

    data class Loading(val isRefreshing: Boolean = false) : UIState<Nothing>()

    data class Success<T>(val data: T) : UIState<T>()

    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : UIState<Nothing>()
}

