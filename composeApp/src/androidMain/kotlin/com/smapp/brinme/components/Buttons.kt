package com.smapp.brinme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.smapp.brinme.utils.GreenAccepted
import com.smapp.brinme.utils.RedDeclined
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun BlueTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun BlueFilledButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.wrapContentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(25.dp),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun RedFilledButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.wrapContentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(25.dp),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun FullWidthWhiteButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            ArrowRightIcon()
        }
    }
}

@Composable
fun DialogConfirmButton(
    onClick: () -> Unit,
    styled: Boolean = false
) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(Res.string.ok_button),
            color = MaterialTheme.colorScheme.primary,
            style = if (styled) MaterialTheme.typography.titleSmall else TextStyle.Default
        )
    }
}

@Composable
fun DialogDismissButton(
    onClick: () -> Unit,
    styled: Boolean = false
) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(Res.string.cancel_button),
            color = MaterialTheme.colorScheme.onSurface,
            style = if (styled) MaterialTheme.typography.titleSmall else TextStyle.Default
        )
    }
}

@Composable
fun CancelIconButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        CancelIcon()
    }
}

@Composable
fun CancelRideButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = RedDeclined,
            containerColor = Color.Transparent
        )
    ) {
        Text(
            text = stringResource(Res.string.cancel_ride_button),
            style = MaterialTheme.typography.titleSmall
        )

        RedCancelIcon()
    }
}

@Composable
fun CancelRequestButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = RedDeclined,
            containerColor = Color.Transparent
        )
    ) {
        Text(
            text = stringResource(Res.string.cancel_request_button),
            style = MaterialTheme.typography.titleSmall
        )

        RedCancelIcon()
    }
}

@Composable
fun AcceptRequestButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = GreenAccepted,
            containerColor = Color.Transparent
        )
    ) {
        Text(
            text = stringResource(Res.string.accept_request_button),
            style = MaterialTheme.typography.titleSmall
        )

        GreenAcceptIcon()
    }
}

@Composable
fun RejectRequestButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = RedDeclined,
            containerColor = Color.Transparent
        )
    ) {
        Text(
            text = stringResource(Res.string.reject_request_button),
            style = MaterialTheme.typography.titleSmall,
            color = RedDeclined
        )

        RedCancelIcon()
    }
}

@Composable
fun DialogYesButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(Res.string.yes_button),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun DialogNoButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(Res.string.no_button),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LinkListButton(
    amount: Int,
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = amount > 0,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$text ($amount)",
                modifier = Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            ArrowRightIcon()
        }
    }
}

@Composable
fun NotificationsButton(
    onClick: () -> Unit,
    modifier: Modifier
) {
    Button(
        onClick = { onClick() },
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 25.dp, bottomStart = 25.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        NotificationIcon()
    }
}

@Composable
fun ChatButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.wrapContentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        Text(
            text = stringResource(Res.string.chat_button),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun StarIconButton(
    rating: Int,
    index: Int,
    onRatingChanged: (Int) -> Unit
) {
    IconButton(
        onClick = { onRatingChanged(index + 1) },
        modifier = Modifier.size(40.dp)
    ) {
        StarIcon(rating, index)
    }
}

@Composable
fun SendMessageButton(onSend: () -> Unit) {
    IconButton(
        onClick = onSend,
        modifier = Modifier.size(48.dp)
    ) {
        SendIcon()
    }
}

@Composable
fun StartButton(onClick: () -> Unit = {}) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.wrapContentSize()
    ) {
        Text(
            text = stringResource(Res.string.start_button),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        StartIcon()
    }
}

@Composable
fun EndButton(onClick: () -> Unit = {}) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.wrapContentSize()
    ) {
        Text(
            text = stringResource(Res.string.end_button),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        EndIcon()
    }
}

@Composable
fun RateButton(
    text: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall
        )
    }
}