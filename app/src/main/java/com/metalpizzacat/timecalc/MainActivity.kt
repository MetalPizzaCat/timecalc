package com.metalpizzacat.timecalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.text.isDigitsOnly
import com.metalpizzacat.timecalc.ui.theme.TimecalcTheme
import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TimecalcTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimeCalculator(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeCalculator(modifier: Modifier = Modifier) {
    val entries = remember { mutableStateListOf<TimeEntry>() }
    var result by remember { mutableStateOf<TimeEntry?>(null) }
    Column(modifier) {
        Button(onClick = {
            entries.add(TimeEntry())
        }) {
            Text("+")
        }
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            entries.forEachIndexed { i, it ->
                TimeInput(
                    it.hours, it.minutes, it.seconds, it.isNegative,
                    onHoursChanged = { value ->
                        entries[i] = entries[i].copy(hours = value)
                    },
                    onMinutesChanged = { value ->
                        entries[i] = entries[i].copy(minutes = value)
                    },
                    onSecondsChanged = { value ->
                        entries[i] = entries[i].copy(seconds = value)
                    },
                    onRemove = {
                        entries.removeAt(i)
                    },
                    onOperationToggle = {
                        entries[i] =
                            entries[i].copy(
                                isNegative = !entries[i].isNegative
                            )

                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            AnimatedVisibility(entries.isNotEmpty()) {
                Column {
                    result?.let { result ->
                        Row { Text("${result.hours}:${result.minutes}:${result.seconds}") }
                    }
                    Button(onClick = {
                        result = entries.map { time ->
                            (
                                    ((time.seconds ?: 0) + (time.minutes ?: 0) * 60 + (time.hours
                                        ?: 0) * 3600) * if (time.isNegative) {
                                        -1
                                    } else {
                                        1
                                    }
                                    ).seconds
                        }.reduce { total, time -> total + time }
                            .toComponents { days, hours, minutes, seconds, nanoseconds ->
                                TimeEntry(
                                    (days * 24 + hours).absoluteValue,
                                    minutes.toLong().absoluteValue,
                                    seconds.toLong().absoluteValue,
                                    minutes < 0 || hours < 0 || seconds < 0
                                )
                            }
                    }) {
                        Text("=")
                    }
                }
            }
        }

    }
}

@Composable
fun TimeInput(
    hours: Long?,
    minutes: Long?,
    seconds: Long?,
    addition: Boolean,
    onHoursChanged: (Long?) -> Unit,
    onMinutesChanged: (Long?) -> Unit,
    onSecondsChanged: (Long?) -> Unit,
    onOperationToggle: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier) {
        Button(onClick = { onOperationToggle() }, Modifier.weight(0.08f)) {
            Text(
                if (addition) {
                    "+"
                } else {
                    "-"
                }
            )
        }
        NumberInput(
            hours,
            onValueChanged = { onHoursChanged(it) },
            label = { Text("Hours") },
            modifier = Modifier.weight(0.14f)
        )
        NumberInput(
            minutes,
            onValueChanged = { onMinutesChanged(it) },
            label = { Text("Min.") },
            modifier = Modifier.weight(0.1f)
        )
        NumberInput(
            seconds,
            onValueChanged = { onSecondsChanged(it) },
            label = { Text("Sec.") },
            modifier = Modifier.weight(0.14f)
        )
        IconButton(onClick = { onRemove() }, modifier = Modifier.weight(0.05f)) {
            Icon(Icons.Default.Delete, contentDescription = "Remove entry")
        }
    }
}

@Composable
fun NumberInput(
    currentValue: Long?,
    onValueChanged: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
) {
    TextField(
        currentValue?.toString() ?: "",
        onValueChange = {
            if (it.isDigitsOnly() || it.isBlank()) {
                onValueChanged(
                    if (it.isBlank()) {
                        null
                    } else {
                        it.toLong()
                    }
                )
            }
        },
        label = label,
        modifier = modifier,
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TimecalcTheme {
        TimeCalculator()
    }
}