package com.example.anniversaires.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.anniversaires.R
import com.example.anniversaires.data.Birthday
import com.example.anniversaires.util.dayMonthFormatter
import com.example.anniversaires.util.dayMonthYearFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Boîte de dialogue d'ajout (initial == null) ou de modification d'un anniversaire.
 * Le bouton « Supprimer » n'apparaît que si [onDelete] est fourni.
 */
//@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayDialog(
    initial: Birthday?,
    onDismiss: () -> Unit,
    onSave: (name: String, day: Int, month: Int, year: Int?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var yearUnknown by rememberSaveable { mutableStateOf(initial != null && initial.year == null) }
    // Le sélecteur de date de Material 3 travaille en millisecondes UTC.
    //var dateMillis by rememberSaveable { mutableStateOf<Long?>(initial?.toUtcMillis()) }
    //var showPicker by rememberSaveable { mutableStateOf(false) }

    //val date: LocalDate? = dateMillis?.let {
    //    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    //}

    // 1. Trois états texte pour les trois cases
    var dayText by rememberSaveable { mutableStateOf(initial?.day?.toString().orEmpty()) }
    var monthText by rememberSaveable { mutableStateOf(initial?.month?.toString().orEmpty()) }
    var yearText by rememberSaveable { mutableStateOf(initial?.year?.toString().orEmpty()) }

    // 2. Conversion et validation de la date saisie
    val day = dayText.toIntOrNull()
    val month = monthText.toIntOrNull()
    val year = if (yearUnknown) 2000 else yearText.toIntOrNull()

    val validDate: LocalDate? = if (day != null && month != null && year != null && year in 1..9999) {
        try {
            // Vérifie automatiquement que le jour existe dans ce mois (ex: rejette le 31/02)
            LocalDate.of(year, month, day)
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }

    val hasTypedDate = dayText.isNotBlank() || monthText.isNotBlank() || (!yearUnknown && yearText.isNotBlank())
    val isInvalidDate = hasTypedDate && validDate == null
    val isInFuture = validDate != null && !yearUnknown && validDate.isAfter(LocalDate.now())
    val canSave = name.isNotBlank() && validDate != null && !isInFuture

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.dialog_title_add else R.string.dialog_title_edit
                )
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_name)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                // 3. Les trois cases côte à côte
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
                        label = { Text(stringResource(R.string.day_text)) },
                        //placeholder = {R.string.day_text_info},
                        singleLine = true,
                        isError = isInvalidDate,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
                        label = { Text(stringResource(R.string.month_text))},
                        //placeholder = { R.string.month_text_info },
                        singleLine = true,
                        isError = isInvalidDate,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = if (yearUnknown) ImeAction.Done else ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = if (yearUnknown) "" else yearText,
                        onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                        label = { Text(stringResource(R.string.year_text)) },
                        //placeholder = { R.string.year_text_info },
                        enabled = !yearUnknown,
                        singleLine = true,
                        isError = isInvalidDate && !yearUnknown,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.weight(1.4f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = yearUnknown,
                        onCheckedChange = {
                            yearUnknown = it
                            if (it) yearText =""
                        }
                    )
                    Text(stringResource(R.string.year_unknown))
                }

                if (isInvalidDate) {
                    Text(
                        text = stringResource(R.string.error_invalid_date),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                else if (isInFuture) {
                    Text(
                        text = stringResource(R.string.error_future_date),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            stringResource(R.string.delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    val d = validDate ?: return@TextButton
                    onSave(
                        name.trim(),
                        d.dayOfMonth,
                        d.monthValue,
                        if (yearUnknown) null else d.year
                    )
                }
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

