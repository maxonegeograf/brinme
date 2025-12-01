package com.smapp.brinme.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.smapp.brinme.Routes
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.RedeemInvitationDialog
import com.smapp.brinme.components.TermsText
import com.smapp.brinme.components.TextFieldWithLabel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.viewmodel.AuthState
import com.smapp.brinme.viewmodel.AuthViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var score by remember { mutableStateOf(0) }
    var statistics by remember { mutableStateOf(listOf(0, 0, 0)) }
    var showDialog by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }

    val authState by viewModel.authState.collectAsState()
    val isLoading = authState is AuthState.Loading
    val registerButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.register_button)
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Invited -> {
                score = (authState as AuthState.Invited).invitation.score
                statistics = (authState as AuthState.Invited).invitation.statistics
                showDialog = true
                viewModel.resetAuthState()
            }

            is AuthState.NotInvited -> {
                showDialog = false
                viewModel.register(firstName, lastName, email, password, confirmPassword, acceptedTerms)
            }

            is AuthState.Registered -> {
                snackbarHostState.showSnackbar(ToastMessage.VERIFICATION_EMAIL)
                viewModel.resetAuthState()
                viewModel.deleteInvite(email)
                navController.navigate(Routes.LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
            }

            is AuthState.Error -> {
                snackbarHostState.showSnackbar((authState as AuthState.Error).message)
                viewModel.resetAuthState()
            }

            else -> Unit
        }
    }

    if (showDialog) {
        RedeemInvitationDialog(
            selectedIndex = statistics.indexOf(1),
            score = score,
            onDismissClick = { viewModel.setAuthStateNotInvited() },
            onConfirmClick = {
                showDialog = false
                viewModel.register(firstName, lastName, email, password, confirmPassword, acceptedTerms)
            }
        )
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(50.dp))

                Text(
                    text = stringResource(Res.string.register_account),
                    style = typography.titleLarge,
                    color = color.onBackground,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                TextFieldWithLabel(
                    label = stringResource(Res.string.first_name_label),
                    value = firstName,
                    onValueChange = { firstName = it },
                    placeholderText = stringResource(Res.string.first_name_placeholder)
                )

                TextFieldWithLabel(
                    label = stringResource(Res.string.last_name_label),
                    value = lastName,
                    onValueChange = { lastName = it },
                    placeholderText = stringResource(Res.string.last_name_placeholder)
                )

                TextFieldWithLabel(
                    label = stringResource(Res.string.email_label),
                    value = email,
                    onValueChange = { email = it },
                    placeholderText = stringResource(Res.string.email_placeholder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                TextFieldWithLabel(
                    label = stringResource(Res.string.password_label),
                    value = password,
                    onValueChange = { password = it },
                    placeholderText = stringResource(Res.string.password_placeholder),
                    visualTransformation = PasswordVisualTransformation()
                )

                TextFieldWithLabel(
                    label = stringResource(Res.string.confirm_password_label),
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    placeholderText = stringResource(Res.string.confirm_password_placeholder),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(checkmarkColor = color.onPrimaryContainer)
                    )

                    TermsText()
                }

                Spacer(modifier = Modifier.height(20.dp))

                BlueFilledButton(
                    text = registerButtonText,
                    onClick = {
                        if (!isLoading) viewModel.checkInvite(email)
                    }
                )

                Spacer(modifier = Modifier.height(30.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.have_account),
                        style = typography.titleSmall,
                        color = color.onBackground
                    )
                    BlueTextButton(
                        text = stringResource(Res.string.login_button),
                        onClick = { navController.navigate(Routes.LOGIN) },
                        modifier = Modifier.padding(0.dp)
                    )
                }

                Spacer(modifier = Modifier.height(0.dp))
            }
        }
    }
}
