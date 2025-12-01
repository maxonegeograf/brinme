package com.smapp.brinme.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.ProfileImage
import com.smapp.brinme.components.TextFieldWithLabel
import com.smapp.brinme.data.Profile
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.viewmodel.UserState
import com.smapp.brinme.viewmodel.UserViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import okio.use

@Composable
fun UpdateProfileScreen(
    navController: NavController,
    userViewModel: UserViewModel
) {
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var phoneNumber by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }

    val context = LocalContext.current
    val userState by userViewModel.userState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isLoading = userState is UserState.Loading
    val saveButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.save_profile_button)
    val picker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri -> photoUri = uri }
    var profile by remember { mutableStateOf<Profile?>(null) }

    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        profile = userViewModel.getUser()!!.profile
        phoneNumber = profile!!.phoneNumber
        country = profile!!.country
        birthday = profile!!.birthday
        about = profile!!.about
    }

    LaunchedEffect(userState) {
        when (userState) {
            is UserState.Success -> {
                snackbarHostState.showSnackbar(ToastMessage.PROFILE_SAVED)
                userViewModel.resetState()
                navController.popBackStack()
            }
            is UserState.Error -> {
                snackbarHostState.showSnackbar((userState as UserState.Error).message)
                userViewModel.resetState()
            }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 40.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = stringResource(Res.string.update_profile),
                    style = typography.titleLarge,
                    color = color.onBackground,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ProfileImage(userViewModel.getUser()!!.profile.photo)

                    BlueTextButton(
                        text = stringResource(Res.string.change_photo_button),
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                TextFieldWithLabel(
                    label = stringResource(Res.string.phone_number_label),
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    placeholderText = stringResource(Res.string.example_phone_placeholder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextFieldWithLabel(
                    label = stringResource(Res.string.country_label),
                    value = country,
                    onValueChange = { country = it },
                    placeholderText = stringResource(Res.string.example_country_placeholder),
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextFieldWithLabel(
                    label = stringResource(Res.string.birthday_label),
                    value = birthday,
                    onValueChange = { birthday = it },
                    placeholderText = stringResource(Res.string.example_date_placeholder),
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextFieldWithLabel(
                    label = stringResource(Res.string.about_label),
                    value = about,
                    onValueChange = { about = it },
                    placeholderText = stringResource(Res.string.example_about_placeholder)
                )

                Spacer(modifier = Modifier.height(32.dp))

                BlueFilledButton(
                    text = saveButtonText,
                    onClick = {
                        if (!isLoading) {
                            val photoBytes: ByteArray = photoUri?.let { uri ->
                                try {
                                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                        inputStream.readBytes()
                                    }
                                } catch (e: Exception) {
                                    ByteArray(0)
                                }
                            } ?: ByteArray(0)

                            userViewModel.updateProfile(
                                photo = photoBytes,
                                about = about.trim(),
                                phoneNumber = phoneNumber.trim(),
                                country = country.trim(),
                                birthday = birthday.trim()
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
