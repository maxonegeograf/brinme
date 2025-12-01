package com.smapp.brinme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.smapp.brinme.components.PartialStarIcon
import com.smapp.brinme.components.ProfileDialog
import com.smapp.brinme.components.ProfileImage
import com.smapp.brinme.components.SendMessageButton
import com.smapp.brinme.components.VerificationIcon
import com.smapp.brinme.data.Message
import com.smapp.brinme.data.User
import com.smapp.brinme.screens.main.LoadingIndicator
import com.smapp.brinme.viewmodel.ChatViewModel
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ChatScreen(chatViewModel: ChatViewModel) {
    val chatState by chatViewModel.chatState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(chatState.error) {
        if (chatState.error != null) snackbarHostState.showSnackbar(chatState.error!!)
    }

    chatState.counterparty?.let { user ->
        if (showDialog) { ProfileDialog(user) { showDialog = false } }

        Scaffold(
            topBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDialog = true}
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 8.dp)
                    ) {
                        UserInfoRow(user)
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MessageInput(
                        text = chatState.currentInput,
                        onTextChange = chatViewModel::updateInput,
                        onSend = chatViewModel::sendMessage
                    )
                }

            }
        ) { paddingValues ->
            when {
                chatState.isLoading -> { LoadingIndicator() }
                chatState.error != null -> {}
                else -> ChatList(
                    messages = chatState.messages,
                    currentUserId = chatViewModel.getUserId(),
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
fun UserInfoRow(user: User) {
    Row(verticalAlignment = Alignment.CenterVertically,) {
        Box(modifier = Modifier.size(48.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) { ProfileImage(user.profile.photo) }

            user.verification?.let { level ->
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(MaterialTheme.colorScheme.onPrimaryContainer, shape = CircleShape)
                    )

                    VerificationIcon(level)
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "${user.firstName} ${user.lastName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            val rating =
                if (user.scores.isNotEmpty()) String.format("%.1f", user.scores.average()).toDouble()
                else 0.0

            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { index ->
                    PartialStarIcon(fillFraction = (rating - index).coerceIn(0.0, 1.0).toFloat())
                }

                Text(
                    text = "${rating}/5",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .height(44.dp)
                .weight(1f),
            decorationBox = { innerTextField ->
                Box(
                    Modifier
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.message_placeholder),
                            style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    innerTextField()
                }
            }
        )

        Spacer(modifier = Modifier.width(8.dp))

        SendMessageButton(onSend = onSend)
    }
}

@Composable
fun ChatList(
    messages: List<Message>,
    currentUserId: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom)
    ) {
        items(
            items = messages,
            key = { it.timestamp }
        ) { message ->
            MessageBubble(
                message = message,
                isOutgoing = message.senderId == currentUserId
            )
        }
    }
}

@Composable
fun MessageBubble(message: Message, isOutgoing: Boolean) {
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme
    val horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
    val bubbleColor = if (isOutgoing) color.onPrimary else color.secondaryContainer
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = horizontalArrangement
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(bubbleColor)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = message.text,
                style = typography.titleSmall,
                color = color.onSurface,
                modifier = Modifier.align(if (isOutgoing) Alignment.End else Alignment.Start)
            )

            Text(
                text = timeFormat.format(message.timestamp),
                style = typography.displaySmall,
                color = color.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.align(if (isOutgoing) Alignment.End else Alignment.Start)
            )
        }
    }
}