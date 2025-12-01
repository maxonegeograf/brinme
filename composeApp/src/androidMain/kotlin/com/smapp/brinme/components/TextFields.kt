package com.smapp.brinme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.smapp.brinme.data.Location
import com.smapp.brinme.viewmodel.SearchLocationState
import com.smapp.brinme.viewmodel.SearchLocationViewModel
import brinme.composeapp.generated.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
fun textFieldDarkColors() = TextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
fun textFieldLightColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
fun TextFieldWithLabel(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    )
) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 4.dp)
    )

    TextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = MaterialTheme.typography.titleMedium,
        placeholder = { PlaceholderText(placeholderText) },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding(),
        colors = textFieldDarkColors(),
        shape = RoundedCornerShape(28.dp),
        singleLine = true
    )
}

@Composable
fun LocationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholderText: String,
    searchState: SearchLocationState,
    onLocationSelected: (Location) -> Unit,
    searchLocationViewModel: SearchLocationViewModel
) {
    var showSuggestions by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    LaunchedEffect(query) {
        if (query.isNotEmpty() && query.length >= 3) {
            delay(1500)
            searchLocationViewModel.searchLocation(query)
        } else {
            delay(250)
            searchLocationViewModel.searchSavedLocation(query)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LocationIcon()

        Box(modifier = Modifier.weight(1f)) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState -> if (!focusState.isFocused) showSuggestions = false },
                value = query,
                onValueChange = {
                    onQueryChange(it)
                    showSuggestions = it.isNotEmpty()
                },
                placeholder = { PlaceholderText(placeholderText) },
                colors = textFieldLightColors(),
                textStyle = typography.titleMedium
            )
        }
    }

    if (showSuggestions) {
        when (searchState) {
            is SearchLocationState.Success -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    searchState.locationList.forEach { location ->
                        LocationSuggestionItem(
                            location = location,
                            onClick = {
                                onLocationSelected(location)
                                showSuggestions = false
                                onQueryChange(location.name)
                            }
                        )
                    }
                }
            }
            is SearchLocationState.Loading -> {
                Text(
                    text = stringResource(Res.string.loading),
                    color = color.onSurfaceVariant,
                    style = typography.bodyMedium,
                    modifier = Modifier.padding(8.dp)
                )
            }
            is SearchLocationState.Error -> {
                Text(
                    text = searchState.message,
                    color = color.error,
                    style = typography.bodyMedium,
                    modifier = Modifier.padding(8.dp)
                )
            }
            else -> {}
        }
    }
}

@Composable
fun LocationSuggestionItem(
    location: Location,
    onClick: () -> Unit
) {
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurfaceVariant)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = location.name,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (location.address.isNotBlank()) {
                Text(
                    text = location.address,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.displaySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = location.country,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
    }
}

@Composable
fun SpacePriceField(
    text: String,
    amount: Int,
    onAmountChange: (Int) -> Unit,
    price: Int,
    onPriceChange: (Int) -> Unit,
    currency: String,
    onCurrencyChange: (String) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
    ) {
        NumberInputTextField(amount, onAmountChange, 44.dp)

        Text(
            text = "x",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        if (text == stringResource(Res.string.passengers)) PassengerIcon()
        else PackageIcon()

        Text(
            text = "x",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        NumberInputTextField(price, onPriceChange)

        DropdownCurrencySelectorField(
            selected = currency,
            onSelected = onCurrencyChange
        )
    }
}

@Composable
fun NumberInputTextField(
    value: Int,
    onValueChange: (Int) -> Unit,
    width: Dp = 72.dp,
) {
    var text by remember(value) { mutableStateOf(if (value == 0) "" else value.toString()) }

    BasicTextField(
        value = text,
        onValueChange = {
            val limited = if (width == 44.dp) it.take(1) else it.take(4)
            text = limited
            onValueChange(limited.toIntOrNull() ?: 0)
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
        ),
        modifier = Modifier
            .height(44.dp)
            .width(width),
        decorationBox = { innerTextField ->
            Box(
                Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun DropdownCurrencySelectorField(selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = selected,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                DropDownIcon()
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            val currencies = listOf("EUR", "PLN", "UAH", "BYN")
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currency) },
                    onClick = {
                        onSelected(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}
