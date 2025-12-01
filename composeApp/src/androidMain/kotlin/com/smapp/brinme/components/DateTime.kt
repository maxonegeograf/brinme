package com.smapp.brinme.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.smapp.brinme.utils.Times.startOfDayMillis
import com.smapp.brinme.utils.Times.toLocalDate
import com.smapp.brinme.utils.Times.todayStartMillis
import com.smapp.brinme.utils.getReadableDate
import com.smapp.brinme.utils.getReadableTime
import brinme.composeapp.generated.resources.*
import kotlinx.datetime.*
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DateSelection(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val displayText = getReadableDate(date.toString(), stringArrayResource(Res.array.months_short_names))
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDatePicker = true },
        verticalAlignment = Alignment.CenterVertically
    ) {
        CalendarIcon()

        Row(
            modifier = Modifier.height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (displayText.isNotBlank()) displayText else stringResource(Res.string.trip_date_placeholder),
                style = typography.titleMedium,
                color = if (displayText.isNotBlank()) color.onSurface else color.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.startOfDayMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayStartMillis()
                }
            }
        )

        CustomDatePicker(
            onDismiss = { showDatePicker = false },
            datePickerState = datePickerState,
            onConfirm = {
                datePickerState.selectedDateMillis?.let { millis ->
                    onDateChange(millis.toLocalDate())
                }
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimeSelection(
    dateTime: LocalDateTime,
    onDateTimeChange: (LocalDateTime) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var tempSelectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val displayText = "${getReadableDate(dateTime.toString(), stringArrayResource(Res.array.months_short_names))} ${getReadableTime(dateTime.toString())}"
    val color = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDatePicker = true },
        verticalAlignment = Alignment.CenterVertically
    ) {
        CalendarIcon()

        Row(
            modifier = Modifier.height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (displayText.isNotBlank()) displayText else stringResource(Res.string.trip_date_placeholder),
                style = typography.titleMedium,
                color = if (displayText.isNotBlank()) color.onSurface else color.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateTime.date.startOfDayMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayStartMillis()
                }
            }
        )

        CustomDatePicker(
            onDismiss = { showDatePicker = false },
            datePickerState = datePickerState,
            onConfirm = {
                datePickerState.selectedDateMillis?.let { millis ->
                    tempSelectedDate = millis.toLocalDate()
                    showTimePicker = true
                }
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(initialHour = dateTime.hour, initialMinute = dateTime.minute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = color.surface,
            confirmButton = {
                DialogConfirmButton(onClick = {
                    tempSelectedDate?.let { date ->
                        val newTime = LocalTime(timePickerState.hour, timePickerState.minute)
                        onDateTimeChange(LocalDateTime(date, newTime))
                    }
                    showTimePicker = false
                })
            },
            dismissButton = {
                DialogDismissButton(onClick = {
                    showTimePicker = false
                })
            },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        containerColor = color.surface,
                        clockDialColor = color.tertiaryContainer,
                        selectorColor = color.primary,
                        timeSelectorUnselectedContainerColor = color.tertiaryContainer,
                        clockDialSelectedContentColor = color.tertiaryContainer
                    )
                )
            }
        )
    }
}

@Composable
fun CustomDatePicker(
    onDismiss: () -> Unit,
    datePickerState: DatePickerState,
    onConfirm: () -> Unit
) {
    val color = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = color.surface),
            shape = RoundedCornerShape(25.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DatePicker(
                    state = datePickerState,
                    title = null,
                    headline = null,
                    showModeToggle = false,
                    colors = DatePickerDefaults.colors(
                        containerColor = color.surface,
                        selectedDayContainerColor = color.primary,
                        selectedDayContentColor = color.tertiaryContainer,
                        todayDateBorderColor = color.primary,
                        todayContentColor = color.onSurface,
                        navigationContentColor = color.onSurface,
                        yearContentColor = color.onSurface
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    DialogDismissButton(onClick = { onDismiss() })

                    Spacer(modifier = Modifier.width(8.dp))

                    DialogConfirmButton(onClick = { onConfirm() })

                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}