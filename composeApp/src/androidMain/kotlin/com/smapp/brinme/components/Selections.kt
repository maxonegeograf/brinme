package com.smapp.brinme.components

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.smapp.brinme.R
import brinme.composeapp.generated.resources.Res
import brinme.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun PassPackageSelection() {
    var selectedOption by remember { mutableStateOf(DoubleOption.PASS) }

    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    HorizontalDivider(thickness = 2.dp, color = color.onSurfaceVariant)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .clickable { selectedOption = DoubleOption.PASS }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedOption == DoubleOption.PASS) PassengerIcon()
            else UnselectedPassengerIcon()

            Text(
                modifier = Modifier.padding(start = 8.dp),
                text = stringResource(Res.string.pass),
                color = if (selectedOption == DoubleOption.PASS) color.onSurface else color.onSurfaceVariant,
                style = typography.titleMedium
            )
        }

        Spacer(
            modifier = Modifier
                .height(64.dp)
                .width(2.dp)
                .background(color.onSurfaceVariant)
        )

        Row(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .clickable { selectedOption = DoubleOption.PARCEL }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedOption == DoubleOption.PARCEL) PackageIcon()
            else UnselectedPackageIcon()

            Text(
                modifier = Modifier.padding(start = 8.dp),
                text = stringResource(Res.string.parcel),
                color = if (selectedOption == DoubleOption.PARCEL) color.onSurface else color.onSurfaceVariant,
                style = typography.titleMedium
            )
        }
    }
}

@Composable
fun HikePassPackageSelection(onSelectionChanged: (Int) -> Unit) {
    var selectedOption by remember { mutableStateOf(TripleOption.NONE) }

    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clickable {
                    selectedOption = TripleOption.HIKE
                    onSelectionChanged(0)
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selectedOption == TripleOption.HIKE) CarIcon()
            else UnselectedCarIcon()

            Text(
                modifier = Modifier.padding(start = 4.dp),
                text = stringResource(Res.string.hike),
                color = if (selectedOption == TripleOption.HIKE) color.onSurface else color.onSurfaceVariant,
                style = typography.titleSmall
            )
        }

        VerticalDivider(modifier = Modifier.height(56.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clickable {
                    selectedOption = TripleOption.PASS
                    onSelectionChanged(1)
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selectedOption == TripleOption.PASS) PassengerIcon()
            else UnselectedPassengerIcon()

            Text(
                modifier = Modifier.padding(start = 4.dp),
                text = stringResource(Res.string.pass),
                color = if (selectedOption == TripleOption.PASS) color.onSurface else color.onSurfaceVariant,
                style = typography.titleSmall
            )
        }

        VerticalDivider(modifier = Modifier.height(56.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clickable {
                    selectedOption = TripleOption.PARCEL
                    onSelectionChanged(2)
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selectedOption == TripleOption.PARCEL) PackageIcon()
            else UnselectedPackageIcon()

            Text(
                modifier = Modifier.padding(start = 4.dp),
                text = stringResource(Res.string.parcel),
                color = if (selectedOption == TripleOption.PARCEL) color.onSurface else color.onSurfaceVariant,
                style = typography.titleSmall
            )
        }
    }
}

@Composable
fun ThemeSelection(
    selectedIndex: Int,
    onSelectionChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val options = listOf(
        stringResource(Res.string.auto),
        stringResource(Res.string.light),
        stringResource(Res.string.dark)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { onSelectionChanged(index) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val icon: @Composable () -> Unit = when (index) {
                    0 -> {
                        { Text("⚙\uFE0F") }
                    }

                    1 -> {
                        { Text("\uD83C\uDF1E") }
                    }

                    2 -> {
                        { Text("\uD83C\uDF11") }
                    }

                    else -> {
                        { }
                    }
                }

                icon()

                Text(
                    modifier = Modifier.padding(start = 4.dp),
                    text = label,
                    color = if (index == selectedIndex) color.onSurface else color.onSurfaceVariant,
                    style = typography.titleSmall
                )
            }

            if (index < options.lastIndex) {
                VerticalDivider(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun LanguageSelection(
    options: List<String>,
    onOptionSelected: (Int) -> Unit,
) {
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { onOptionSelected(index) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    color = color.onSurface,
                    style = typography.titleSmall
                )
            }

            if (index < options.lastIndex) {
                VerticalDivider(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun NotificationSelection(
    onEnableOptionSelected: () -> Unit,
    onDisableOptionSelected: () -> Unit
) {
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (!isGranted) {
                Toast
                    .makeText(context, R.string.toast_notifications_disabled, Toast.LENGTH_SHORT)
                    .show()
            }
        }
    )

    val options = listOf(
        stringResource(Res.string.on) to {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            onEnableOptionSelected()
        },
        stringResource(Res.string.off) to {
            onDisableOptionSelected()
        }
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, (label, action) ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { action() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    color = color.onSurface,
                    style = typography.titleSmall
                )
            }

            if (index < options.lastIndex) {
                VerticalDivider(modifier = Modifier.height(48.dp))
            }
        }
    }
}

enum class DoubleOption {
    PASS, PARCEL
}

enum class TripleOption {
    NONE, HIKE, PASS, PARCEL
}
