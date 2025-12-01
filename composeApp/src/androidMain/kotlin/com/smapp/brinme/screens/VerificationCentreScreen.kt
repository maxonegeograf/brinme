package com.smapp.brinme.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.PlaceholderText
import com.smapp.brinme.components.VerificationIcon
import com.smapp.brinme.components.textFieldDarkColors
import com.smapp.brinme.utils.GreenAccepted
import com.smapp.brinme.viewmodel.UserState
import com.smapp.brinme.viewmodel.UserViewModel
import brinme.composeapp.generated.resources.*
import okio.use
import org.jetbrains.compose.resources.stringResource

@Composable
fun VerificationCentreScreen(userViewModel: UserViewModel) {
    var verification by remember { mutableIntStateOf(0) }
    var link by remember { mutableStateOf("") }
    var frontIdUri by remember { mutableStateOf<Uri?>(null) }
    var backIdUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val userState by userViewModel.userState.collectAsState()
    val isLoading = userState is UserState.Loading
    val verifyButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.verify_button)
    val frontIdPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> frontIdUri = uri }
    val backIdPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> backIdUri = uri }
    val steps = listOf(
        1 to stringResource(Res.string.id_verification),
        2 to stringResource(Res.string.media_verification),
        3 to stringResource(Res.string.payment_verification)
    )
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        verification = userViewModel.getUser()!!.verification ?: 0
    }

    LaunchedEffect(userState) {
        when (userState) {
            is UserState.Error -> {
                snackbarHostState.showSnackbar((userState as UserState.Error).message)
                userViewModel.resetState()
            }

            is UserState.Sent -> {
                snackbarHostState.showSnackbar((userState as UserState.Sent).message)
                frontIdUri = null
                backIdUri = null
                link = ""
                userViewModel.resetState()
            }

            else -> Unit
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
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.verification_center),
                modifier = Modifier.padding(vertical = 24.dp),
                style = typography.titleLarge,
                color = color.onBackground
            )

            steps.forEach { (step, label) ->
                Text(
                    text = stringResource(Res.string.level) + " $step",
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp).fillMaxWidth(),
                    style = typography.titleSmall,
                    color = color.onBackground
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = color.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(
                                            color = color.onPrimaryContainer,
                                            shape = CircleShape
                                        )
                                )
                                VerificationIcon(step)
                            }

                            Text(
                                text = label,
                                modifier = Modifier.padding(8.dp),
                                style = typography.titleSmall,
                                color = color.onSurface
                            )
                        }

                        when (step) {
                            1 -> {
                                StepDescriptionText(stringResource(Res.string.id_verification_info))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val frontButtonPrefix = if (frontIdUri != null) "✓ " else "+ "
                                    val backButtonPrefix = if (backIdUri != null) "✓ " else "+ "

                                    BlueTextButton(
                                        text = frontButtonPrefix + stringResource(Res.string.front_page_button),
                                        onClick = {
                                            frontIdPicker.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        modifier = Modifier.padding(end = 8.dp)
                                    )

                                    BlueTextButton(
                                        text = backButtonPrefix + stringResource(Res.string.back_page_button),
                                        onClick = {
                                            backIdPicker.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (verification >= 1) StepVerified()
                                    else if (verification != 0) StepNotAvailable()
                                    else {
                                        BlueTextButton(
                                            text = verifyButtonText,
                                            onClick = {
                                                if (!isLoading) {
                                                    val frontPhotoBytes: ByteArray = frontIdUri?.let { uri ->
                                                        try {
                                                            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                                                inputStream.readBytes()
                                                            }
                                                        } catch (e: Exception) { ByteArray(0) }
                                                    } ?: ByteArray(0)

                                                    val backPhotoBytes: ByteArray = backIdUri?.let { uri ->
                                                        try {
                                                            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                                                inputStream.readBytes()
                                                            }
                                                        } catch (e: Exception) { ByteArray(0) }
                                                    } ?: ByteArray(0)

                                                    userViewModel.verifyDocuments(frontPhotoBytes, backPhotoBytes)
                                                }
                                            },
                                            modifier = Modifier
                                        )
                                    }
                                }
                            }

                            2 -> {
                                StepDescriptionText(stringResource(Res.string.media_verification_info))

                                TextField(
                                    value = link,
                                    onValueChange = { link = it },
                                    textStyle = MaterialTheme.typography.titleMedium,
                                    placeholder = {
                                        PlaceholderText(stringResource(Res.string.media_link_placeholder))
                                    },
                                    visualTransformation = VisualTransformation.None,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Done
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(horizontal = 16.dp)
                                        .fillMaxWidth()
                                        .imePadding(),
                                    colors = textFieldDarkColors(),
                                    shape = RoundedCornerShape(28.dp),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (verification >= 2) StepVerified()
                                    else if (verification != 1) StepNotAvailable()
                                    else {
                                        BlueTextButton(
                                            text = verifyButtonText,
                                            onClick = { userViewModel.verifyLink(link) },
                                            modifier = Modifier
                                        )
                                    }
                                }
                            }

                            3 -> {
                                StepDescriptionText(stringResource(Res.string.payment_verification_info))

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    StepNotAvailable()
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun StepDescriptionText(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp, end = 16.dp),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun StepVerified() {
    Text(
        text = stringResource(Res.string.verified),
        modifier = Modifier.padding(16.dp),
        style = MaterialTheme.typography.titleSmall,
        color = GreenAccepted
    )
}

@Composable
fun StepNotAvailable() {
    Text(
        text = stringResource(Res.string.not_available_step),
        modifier = Modifier.padding(16.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
