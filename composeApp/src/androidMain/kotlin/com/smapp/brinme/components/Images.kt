package com.smapp.brinme.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.smapp.brinme.DarkColorScheme
import com.smapp.brinme.R
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.hh
import brinme.composeapp.generated.resources.loading_map
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileImage(
    link: String,
    modifier: Modifier = Modifier.size(100.dp)
) {
    Card(
        shape = CircleShape,
        modifier = modifier,
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        if (link.isBlank()) { DefaultProfileImage() }
        else {
            AsyncImage(
                model = link,
                contentDescription = null,
            )
        }
    }
}

@Composable
fun DefaultProfileImage() {
    Image(
        painter = painterResource(id = R.drawable.default_profile_picture),
        contentDescription = null,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun MainBackgroundImage() {
    var image = R.drawable.background
    if (MaterialTheme.colorScheme == DarkColorScheme)  {
        image = R.drawable.background_dark
    }
    Image(
        painter = painterResource(id = image),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun LoginScreenImage() {
    Image(
        painter = painterResource(id = R.drawable.app_logo),
        contentDescription = stringResource(Res.string.hh),
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    )
}

@Composable
fun QRImage() {
    Image(
        painter = painterResource(id = R.drawable.brinme),
        contentDescription = null,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun MapImage(previewBitmap: Bitmap?) {
    if (previewBitmap != null) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.33f)
                            )
                        )
                    )
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.height(16.dp)) {}
            }
        }
    } else {
        Text(
            text = stringResource(Res.string.loading_map),
            modifier = Modifier.padding(48.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}