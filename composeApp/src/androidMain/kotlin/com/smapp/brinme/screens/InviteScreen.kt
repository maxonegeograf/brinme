package com.smapp.brinme.screens

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.HikePassPackageSelection
import com.smapp.brinme.components.PlaceholderText
import com.smapp.brinme.components.QRImage
import com.smapp.brinme.components.textFieldLightColors
import com.smapp.brinme.viewmodel.InviteState
import com.smapp.brinme.viewmodel.InviteViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun InviteScreen(inviteViewModel: InviteViewModel) {
    var email by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(0) }
    var selectedIndex by remember { mutableStateOf(3) }

    val inviteState by inviteViewModel.inviteState.collectAsState()
    val isLoading = inviteState is InviteState.Loading
    val saveButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.save_button)
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(inviteState) {
        when (inviteState) {
            is InviteState.Saved -> {
                snackbarHostState.showSnackbar((inviteState as InviteState.Saved).message)
                inviteViewModel.resetInviteState()
            }

            is InviteState.Error -> {
                snackbarHostState.showSnackbar((inviteState as InviteState.Error).message)
                inviteViewModel.resetInviteState()
            }

            else -> {}
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 10.dp))
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.invite_new),
                style = typography.titleLarge,
                color = color.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(Res.string.init_new_user),
                style = typography.titleSmall,
                color = color.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = color.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        value = email,
                        singleLine = true,
                        onValueChange = { email = it },
                        placeholder = { PlaceholderText(stringResource(Res.string.new_user_email_placeholder)) },
                        colors = textFieldLightColors(),
                        textStyle = typography.titleMedium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        )
                    )

                    HorizontalDivider()

                    RatingInputRow(
                        rating = rating,
                        onRatingChanged = { rating = it }
                    )

                    HorizontalDivider()

                    HikePassPackageSelection({ selectedIndex = it })
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BlueFilledButton(
                text = saveButtonText,
                onClick = {
                    if (!isLoading) {
                        inviteViewModel.saveInvitation(email, rating, selectedIndex)
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(Res.string.share_download_link),
                style = typography.titleSmall,
                color = color.onSurfaceVariant
            )

            ShareLinkButton(stringResource(Res.string.download_link))

            Spacer(modifier = Modifier.height(8.dp))

            QRImage()
        }
    }
}

@Composable
fun ShareLinkButton(link: String) {
    val context = LocalContext.current
    val intentTitle = stringResource(Res.string.share_via)

    TextButton(
        onClick = {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, link)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, intentTitle)
            context.startActivity(shareIntent)
        }
    ) {
        Text(
            text = link,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
