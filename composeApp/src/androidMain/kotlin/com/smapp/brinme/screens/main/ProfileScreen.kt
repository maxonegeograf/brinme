package com.smapp.brinme.screens.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.smapp.brinme.BuildConfig
import com.smapp.brinme.Routes
import com.smapp.brinme.components.FullWidthWhiteButton
import com.smapp.brinme.components.NotificationsButton
import com.smapp.brinme.components.ProfileImage
import com.smapp.brinme.components.ProfileScoreReviews
import com.smapp.brinme.components.ProfileStatistics
import com.smapp.brinme.components.RedFilledButton
import com.smapp.brinme.components.VerificationIcon
import com.smapp.brinme.data.Profile
import com.smapp.brinme.data.User
import com.smapp.brinme.utils.getAboutFromText
import com.smapp.brinme.utils.getAgeFromBirthday
import com.smapp.brinme.utils.getCountryFromText
import com.smapp.brinme.viewmodel.AuthViewModel
import com.smapp.brinme.viewmodel.UserViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel
) {
    var user by remember { mutableStateOf(User()) }
    var profile by remember { mutableStateOf(Profile()) }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(Unit) {
        val currentUser = userViewModel.getUser()
        if (currentUser == null) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(Routes.MAIN) { inclusive = true }
            }
        } else {
            user = currentUser
            profile = currentUser.profile
        }
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 32.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                ProfileImage(profile.photo)

                user.verification?.let { level ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                            .align(Alignment.BottomEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(color.onPrimaryContainer, shape = CircleShape)
                                .align(Alignment.Center)
                        )
                        VerificationIcon(level)
                    }
                }
            }

            NotificationsButton(
                onClick = { navController.navigate(Routes.NOTIFICATIONS) },
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${user.firstName} ${user.lastName}",
                style = typography.titleLarge,
                color = color.onBackground
            )

            val firstLineText =
                getCountryFromText(profile.country) + getAgeFromBirthday(profile.birthday)
            if (firstLineText.isNotEmpty()) {
                Text(
                    text = firstLineText,
                    style = typography.titleSmall,
                    color = color.onSurfaceVariant
                )
            }

            val secondLineText = getAboutFromText(profile.about)
            if (secondLineText.isNotEmpty()) {
                Text(
                    text = secondLineText,
                    style = typography.titleSmall,
                    color = color.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(0.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    FullWidthWhiteButton(
                        text = stringResource(Res.string.verification_center_button),
                        onClick = { navController.navigate(Routes.VERIFY_PROFILE) }
                    )

                    HorizontalDivider()

                    FullWidthWhiteButton(
                        text = stringResource(Res.string.change_details_button),
                        onClick = { navController.navigate(Routes.UPDATE_PROFILE) }
                    )

                    HorizontalDivider()

                    FullWidthWhiteButton(
                        text = stringResource(Res.string.settings_button),
                        onClick = { navController.navigate(Routes.SETTINGS) }
                    )

                    HorizontalDivider()

                    FullWidthWhiteButton(
                        text = stringResource(Res.string.invite_button),
                        onClick = { navController.navigate(Routes.INVITE) }
                    )

                    HorizontalDivider()

                    val context = LocalContext.current
                    FullWidthWhiteButton(
                        text = stringResource(Res.string.contact_support_button),
                        onClick = { sendSupportEmail(context) }
                    )
                }
            }

            ProfileStatistics(user.statistics)

            ProfileScoreReviews(user.scores, user.reviews) {
                navController.navigate(Routes.REVIEWS.replace("{userId}", user.userId))
            }

            Spacer(modifier = Modifier.height(32.dp))

            RedFilledButton(
                text = stringResource(Res.string.logout_button),
                onClick = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
    }
}

fun sendSupportEmail(context: Context) {
    val manufacture = Build.MANUFACTURER
    val model = Build.MODEL
    val sdk = Build.VERSION.SDK_INT
    val version = BuildConfig.VERSION_NAME
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf("biuro@brinme.pl"))
        putExtra(Intent.EXTRA_SUBJECT, "CS Appeal | $manufacture $model | sdk: $sdk $version")
    }

    try {
        context.startActivity(Intent.createChooser(intent, "Choose email client"))
    } catch (e: Exception) {
        Toast.makeText(context, "No email client found", Toast.LENGTH_SHORT).show()
    }
}
