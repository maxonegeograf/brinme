package com.smapp.brinme.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Hail
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.smapp.brinme.R
import com.smapp.brinme.utils.GreenAccepted
import com.smapp.brinme.utils.PrimaryBlue
import com.smapp.brinme.utils.RedDeclined

@Composable
fun PassengerIcon() {
    Icon(
        imageVector = Icons.Outlined.Hail,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun UnselectedPassengerIcon() {
    Icon(
        imageVector = Icons.Outlined.Hail,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun PackageIcon() {
    Icon(
        painter = painterResource(id = R.drawable.parcel),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun UnselectedPackageIcon() {
    Icon(
        painter = painterResource(id = R.drawable.parcel),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun CarIcon() {
    Icon(
        imageVector = Icons.Outlined.DirectionsCar,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun UnselectedCarIcon() {
    Icon(
        imageVector = Icons.Outlined.DirectionsCar,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun PeopleIcon() {
    Icon(
        imageVector = Icons.Outlined.People,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun DropDownIcon() {
    Icon(
        imageVector = Icons.Default.ArrowDropDown,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun LocationIcon() {
    Icon(
        imageVector = Icons.Outlined.LocationOn,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.scale(0.9f)
    )
}

@Composable
fun InfoIcon() {
    Icon(
        Icons.Default.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp)
    )
}

@Composable
fun CalendarIcon() {
    Icon(
        imageVector = Icons.Outlined.CalendarToday,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .scale(0.9f)
            .padding(horizontal = 16.dp)
    )
}

@Composable
fun ArrowForwardIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(24.dp)
    )
}

@Composable
fun ArrowRightIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun CancelIcon() {
    Icon(
        imageVector = Icons.Default.Close,
        contentDescription = null,
        modifier = Modifier.scale(0.9f),
        tint = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
fun GreenAcceptIcon() {
    Icon(
        modifier = Modifier.scale(0.8f),
        imageVector = Icons.Filled.Check,
        contentDescription = null,
        tint = GreenAccepted
    )
}

@Composable
fun RedCancelIcon() {
    Icon(
        modifier = Modifier.scale(0.8f),
        imageVector = Icons.Outlined.Close,
        contentDescription = null,
        tint = RedDeclined
    )
}

@Composable
fun VerificationIcon(level: Int) {
    val tint = when (level) {
        2 -> PrimaryBlue
        3 -> GreenAccepted
        else -> MaterialTheme.colorScheme.onSurface
    }

    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(28.dp)
    )
}

@Composable
fun NotificationIcon() {
    Icon(
        imageVector = Icons.Default.Notifications,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .size(18.dp)
            .padding(0.dp),
    )
}

@Composable
fun StarIcon(
    rating: Int,
    index: Int,
    size: Dp = 24.dp
) {
    Icon(
        modifier = Modifier.size(size),
        imageVector = Icons.Default.Star,
        contentDescription = null,
        tint = if (index < rating) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    )
}

@Composable
fun PartialStarIcon(
    fillFraction: Float,
    scale: Dp = 16.dp
) {
    Box(modifier = Modifier.size(scale)) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
            modifier = Modifier.matchParentSize()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RectangleShape)
                .drawWithContent {
                    val clipWidth = size.width * fillFraction
                    clipRect(right = clipWidth) { this@drawWithContent.drawContent() }
                }
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
fun SendIcon() {
    Icon(
        Icons.Default.Send,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun StartIcon() {
    Icon(
        Icons.Outlined.PlayArrow,
        modifier = Modifier.scale(0.9f),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun EndIcon() {
    Icon(
        Icons.Outlined.Flag,
        modifier = Modifier.scale(0.9f),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary
    )
}