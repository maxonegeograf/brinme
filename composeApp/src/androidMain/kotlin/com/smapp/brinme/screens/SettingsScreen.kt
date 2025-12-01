package com.smapp.brinme.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smapp.brinme.components.LanguageSelection
import com.smapp.brinme.components.NotificationSelection
import com.smapp.brinme.components.ThemeSelection
import com.smapp.brinme.viewmodel.SettingsViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    LaunchedEffect(Unit) {
        settingsViewModel.initialize()
        settingsViewModel.loadAppSettings()
    }

    val settingsState by settingsViewModel.settingsState.collectAsStateWithLifecycle()
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Surface(modifier = Modifier.fillMaxSize()) {
        when {
            settingsState.isLoading -> Loading()
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = stringResource(Res.string.app_settings),
                        style = typography.titleLarge,
                        color = color.onBackground,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(Res.string.theme),
                        style = typography.titleMedium,
                        color = color.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = color.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ThemeSelection(
                                selectedIndex = settingsState.themeIndex,
                                onSelectionChanged = { index ->
                                    settingsViewModel.setThemeIndex(index)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(Res.string.notifications),
                        style = typography.titleMedium,
                        color = color.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = color.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            NotificationSelection(
                                onEnableOptionSelected = settingsViewModel::enableNotifications,
                                onDisableOptionSelected = settingsViewModel::disableNotifications
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(Res.string.language),
                        style = typography.titleMedium,
                        color = color.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = color.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            LanguageSelection(
                                options = settingsState.languageOptions,
                                onOptionSelected = settingsViewModel::setLanguageIndex
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Spacer(modifier = Modifier.weight(1f))

                    AppInfo(
                        name = settingsState.appName,
                        version = settingsState.appVersion,
                        modifier = Modifier.alpha(0.5f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        CircularProgressIndicator(
            modifier = modifier
                .size(64.dp)
                .align(Alignment.Center),
            color = MaterialTheme.colorScheme.onSurface,
            strokeWidth = 8.dp
        )
    }
}

@Composable
private fun AppInfo(name: String, version: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = stringResource(Res.string.version) + " " + version,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
