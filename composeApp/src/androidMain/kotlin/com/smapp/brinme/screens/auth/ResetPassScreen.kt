package com.smapp.brinme.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.TextFieldWithLabel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.viewmodel.AuthState
import com.smapp.brinme.viewmodel.AuthViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun ResetPasswordScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val isLoading = authState is AuthState.Loading
    val resetPassButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.reset_password_button)
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.PasswordResetSent -> {
                snackbarHostState.showSnackbar(ToastMessage.RESET_EMAIL)
                viewModel.resetAuthState()
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.RESET_PASSWORD) { inclusive = true }
                }
            }

            is AuthState.Error -> {
                snackbarHostState.showSnackbar((authState as AuthState.Error).message)
                viewModel.resetAuthState()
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
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(50.dp))

                Text(
                    text = stringResource(Res.string.reset_password),
                    style = typography.titleLarge,
                    color = color.onBackground,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Text(
                    text = stringResource(Res.string.reset_password_info),
                    style = typography.titleMedium,
                    color = color.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(80.dp))

                TextFieldWithLabel(
                    label = stringResource(Res.string.email_label),
                    value = email,
                    onValueChange = { email = it },
                    placeholderText = stringResource(Res.string.email_placeholder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    )
                )

                Spacer(modifier = Modifier.height(250.dp))

                BlueFilledButton(
                    text = resetPassButtonText,
                    onClick = {
                        if (!isLoading) viewModel.sendPasswordReset(email)
                    }
                )

                Spacer(modifier = Modifier.height(0.dp))
            }
        }
    }
}
