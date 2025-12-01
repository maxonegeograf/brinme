package com.smapp.brinme.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.Routes
import com.smapp.brinme.components.BlueFilledButton
import com.smapp.brinme.components.BlueTextButton
import com.smapp.brinme.components.LoginScreenImage
import com.smapp.brinme.components.TextFieldWithLabel
import com.smapp.brinme.components.WelcomeText
import com.smapp.brinme.viewmodel.AuthState
import com.smapp.brinme.viewmodel.AuthViewModel
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val isLoading = authState is AuthState.Loading
    val loginButtonText = if (isLoading) stringResource(Res.string.loading) else stringResource(Res.string.login_button)
    val snackbarHostState = remember { SnackbarHostState() }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.LoggedIn -> {
                navController.navigate(Routes.MAIN) {
                    popUpTo(Routes.AUTHENTICATION) { inclusive = true }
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
                    .padding(start = 40.dp, top = 40.dp, end = 40.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                WelcomeText()

                LoginScreenImage()

                Spacer(modifier = Modifier.height(8.dp))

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
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                BlueTextButton(
                    text = stringResource(Res.string.forgot_password),
                    onClick = { navController.navigate(Routes.RESET_PASSWORD) },
                    modifier = Modifier.align(Alignment.End)
                )

                BlueFilledButton(
                    text = loginButtonText,
                    onClick = {
                        if (!isLoading) viewModel.login(email, password)
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.no_account),
                        style = typography.titleSmall,
                        color = color.onBackground
                    )
                    BlueTextButton(
                        text = stringResource(Res.string.register_button),
                        onClick = { navController.navigate(Routes.REGISTER) },
                        modifier = Modifier
                    )
                }
            }
        }
    }
}
