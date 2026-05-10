package com.example.rickmortykmp.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.*
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme
import com.example.rickmortykmp.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoadingStateView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val errorTitle = title ?: stringResource(Res.string.error_default_title)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.screen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.large,
            Alignment.CenterVertically
        )
    ) {
        Text(
            text = errorTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Button(onClick = onRetry) { Text(stringResource(Res.string.button_try_again)) }
    }
}

@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingStateViewPreview() {
    RickAndMortyTheme {
        LoadingStateView()
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStateViewPreview() {
    RickAndMortyTheme {
        ErrorStateView(
            message = "Failed to load data.",
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStateViewPreview() {
    RickAndMortyTheme {
        EmptyStateView(
            message = "No items found."
        )
    }
}
