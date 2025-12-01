package com.smapp.brinme.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smapp.brinme.data.Ride
import com.smapp.brinme.data.StopState
import com.smapp.brinme.data.User
import com.smapp.brinme.screens.UserInfoRow
import com.smapp.brinme.utils.getReadableDate
import com.smapp.brinme.utils.getReadableTime
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DriverInfoCard(
    user: User,
    onClick: () -> Unit,
    onChatClick: () -> Unit,
) {
    RoundedShapeCard(Modifier.offset(y = (-40).dp).clickable{ onClick() }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            UserInfoRow(user)

            ChatButton { onChatClick() }
        }
    }
}

@Composable
fun ItineraryCard(
    ride: Ride,
    onClick: () -> Unit
) {
    val stops = ride.points.mapIndexed { index, location ->
        StopState(
            location = location,
            dateTime = ride.times.getOrNull(index)?.let { LocalDateTime.parse(it) } ?: StopState().dateTime
        )
    }
    val typography = MaterialTheme.typography
    val color = MaterialTheme.colorScheme

    CardLabelText(stringResource(Res.string.itinerary_label), Modifier.offset(y = (-20).dp))

    RoundedShapeCard(Modifier.offset(y = (-20).dp)) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
            stops.forEachIndexed { index, stop ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    TimelineNode(
                        isFirst = index == 0,
                        isLast = index == stops.lastIndex,
                        modifier = Modifier
                            .width(10.dp)
                            .fillMaxHeight()
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (index != stops.lastIndex) 16.dp else 0.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                stop.location?.let {
                                    Text(
                                        text = it.name,
                                        style = typography.titleMedium,
                                        color = color.onSurface
                                    )
                                    Text(
                                        text = it.address ?: "",
                                        style = typography.titleSmall,
                                        color = color.onSurfaceVariant
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = getReadableDate(stop.dateTime.toString(), stringArrayResource(
                                        Res.array.months_short_names)
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = getReadableTime(stop.dateTime.toString()),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (index < stops.lastIndex) {
                            BlueTextButton(
                                text = stringResource(Res.string.who_coming_button),
                                onClick = { onClick() },
                                modifier = Modifier
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineNode(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme

    Canvas(modifier = modifier) {
        val lineX = size.width / 2
        val circleCenterY = 10.dp.toPx()

        drawLine(
            color = Color(0x3064B5F6),
            start = Offset(lineX, if (isFirst) circleCenterY else 0f),
            end = Offset(lineX, if (isLast) circleCenterY else size.height),
            strokeWidth = 3.dp.toPx()
        )

        drawCircle(
            color = color.primary,
            radius = if (isFirst || isLast) 6.dp.toPx() else 4.dp.toPx(),
            center = Offset(lineX, circleCenterY)
        )
    }
}

@Composable
fun SpacePriceCard(composable: @Composable () -> Unit) {
    CardLabelText(stringResource(Res.string.space_and_price_label))

    RoundedShapeCard(Modifier) { composable() }

    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun CarPlateCard(text: String) {
    CardLabelText(stringResource(Res.string.car_plate_label))

    RoundedShapeCard(Modifier) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun CommentCard(text: String) {
    CardLabelText(stringResource(Res.string.comment_label))

    RoundedShapeCard(Modifier) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CardLabelText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(start = 40.dp, bottom = 4.dp)
    )
}

@Composable
private fun RoundedShapeCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) { content() }
}