package com.povilaspas.recipemanagementapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.recipemanagementapp.R
import com.povilaspas.recipemanagementapp.ui.components.actionbar.ActionBar
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.viewmodels.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val state by viewModel.signInState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val spacing = ExtendedTheme.spacing

    Column(modifier = Modifier.fillMaxSize()) {
        ActionBar(
            content = {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        )
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.sm, vertical = spacing.md)
        ) {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Nutrition from photos", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "The app needs an OpenAI connection to estimate the nutritional value of ingredients from your photos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.accountLabel?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                    when {
                        state.loading -> ConnectionProgress("Checking OpenAI connection…")
                        state.readFailed -> Button(onClick = viewModel::retryLoading) { Text("Retry") }
                        state.pending -> {
                            ConnectionProgress("Connecting to OpenAI… Complete sign-in in your browser.")
                            TextButton(onClick = viewModel::cancelSignIn) { Text("Cancel sign-in") }
                        }
                        state.disconnecting -> ConnectionProgress("Disconnecting from OpenAI…")
                        state.connectedClientId != null -> OutlinedButton(
                            onClick = viewModel::disconnect,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Disconnect from OpenAI")
                        }
                        else -> Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.signIn(appName) { uri ->
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                            }
                        ) {
                            Text("Connect to OpenAI")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionProgress(message: String) {
    Text(message, style = MaterialTheme.typography.bodySmall)
    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
}
