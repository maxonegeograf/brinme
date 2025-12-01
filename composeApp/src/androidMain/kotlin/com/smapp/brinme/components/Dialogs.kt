package com.smapp.brinme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.smapp.brinme.data.User
import com.smapp.brinme.utils.getAboutFromText
import com.smapp.brinme.utils.getAgeFromBirthday
import com.smapp.brinme.utils.getCountryFromText
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.util.Collections.emptyList

@Composable
fun RedeemInvitationDialog(
    selectedIndex: Int,
    score: Int,
    onDismissClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismissClick) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = color.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.received_invite),
                        style = typography.titleMedium,
                        color = color.onBackground,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )

                    Text(
                        text = stringResource(Res.string.someone_invited_you),
                        textAlign = TextAlign.Center,
                        style = typography.titleSmall,
                        color = color.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.rating) + ":",
                        style = typography.titleMedium,
                        color = color.onSurface
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { index ->
                            StarIcon(
                                rating = score,
                                index = index
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 0.dp, end = 24.dp, bottom = 8.dp, start = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    when (selectedIndex) {
                        0 -> {
                            Text(
                                text = stringResource(Res.string.for_a_given) + ": " + stringResource(
                                    Res.string.hike),
                                style = typography.titleMedium,
                                color = color.onSurface,
                                modifier = Modifier.padding(end = 8.dp)
                            )

                            CarIcon()
                        }

                        1 -> {
                            Text(
                                text = stringResource(Res.string.for_being) + ": " + stringResource(
                                    Res.string.pass),
                                style = typography.titleMedium,
                                color = color.onSurface,
                                modifier = Modifier.padding(end = 8.dp)
                            )

                            PassengerIcon()
                        }

                        2 -> {
                            Text(
                                text = stringResource(Res.string.for_sending) + ": " + stringResource(
                                    Res.string.parcel),
                                style = typography.titleMedium,
                                color = color.onSurface,
                                modifier = Modifier.padding(end = 8.dp)
                            )

                            PackageIcon()
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 24.dp),
                horizontalArrangement = Arrangement.End
            ) {
                DialogDismissButton(
                    onClick = onDismissClick,
                    styled = true
                )
                DialogConfirmButton(
                    onClick = onConfirmClick,
                    styled = true
                )
            }
        }
    }
}

@Composable
fun ProfileDialog(
    user: User,
    onChatClick: () -> Unit = {},
    onDismissRequest: () -> Unit
) {
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = color.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        ProfileImage(user.profile.photo)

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
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${user.firstName} ${user.lastName}",
                    style = typography.titleLarge,
                    color = color.onBackground
                )

                val firstLineText =
                    getCountryFromText(user.profile.country) + getAgeFromBirthday(user.profile.birthday)
                if (firstLineText.isNotEmpty()) {
                    Text(
                        text = firstLineText,
                        style = typography.titleSmall,
                        color = color.onSurfaceVariant
                    )
                }

                val secondLineText = getAboutFromText(user.profile.about)
                if (secondLineText.isNotEmpty()) {
                    Text(
                        text = stringResource(Res.string.about_label) + ": " + secondLineText,
                        style = typography.titleSmall,
                        color = color.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (onChatClick != {}) ChatButton { onChatClick() }

                ProfileStatistics(user.statistics)

                Spacer(modifier = Modifier.height(4.dp))

                ProfileScoreReviews(user.scores, emptyList())
            }
        }
    }
}

@Composable
fun ConfirmationDialog(
    onDismissClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismissClick() },
        title = {
            Text(
                text = stringResource(Res.string.are_you_sure),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        confirmButton = {
            DialogYesButton { onConfirmClick()  }
        },
        dismissButton = {
            DialogNoButton { onDismissClick() }
        }
    )
}