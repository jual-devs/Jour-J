package com.example.anniversaires.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.anniversaires.R
import com.example.anniversaires.data.Birthday
import com.example.anniversaires.share.ProfileStore
import com.example.anniversaires.share.QrGenerator
import com.example.anniversaires.share.ShareCodec
import com.example.anniversaires.share.SharedPerson
import com.example.anniversaires.util.dayMonthFormatter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.time.LocalDate

/** Nombre maximal de personnes par QR code (au-delà, le QR devient trop dense à scanner). */
private const val PEOPLE_PER_QR = 25

/**
 * Onglet « Partage » :
 *  1. « Mon profil » : mes informations + un QR code que mes proches peuvent scanner ;
 *  2. QR code(s) de tous les anniversaires enregistrés ;
 *  3. Scan d'un QR code pour importer des anniversaires.
 *
 * [onImport] ajoute les personnes à la base (sans doublon) et rappelle avec le nombre ajouté.
 */
@Composable
fun ShareScreen(
    birthdays: List<Birthday>,
    onImport: (List<SharedPerson>, (added: Int) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember { ProfileStore(context) }
    val saved = remember { store.load() }

    // --- Formulaire « mon profil » ------------------------------------------
    var name by rememberSaveable { mutableStateOf(saved?.name.orEmpty()) }
    var dayText by rememberSaveable { mutableStateOf(saved?.day?.toString().orEmpty()) }
    var monthText by rememberSaveable { mutableStateOf(saved?.month?.toString().orEmpty()) }
    var yearText by rememberSaveable { mutableStateOf(saved?.year?.toString().orEmpty()) }
    var yearUnknown by rememberSaveable { mutableStateOf(saved != null && saved.year == null) }

    val day = dayText.toIntOrNull()
    val month = monthText.toIntOrNull()
    val year = if (yearUnknown) 2000 else yearText.toIntOrNull()?.takeIf { yearText.length == 4 }

    val validDate: LocalDate? =
        if (day != null && month != null && year != null) {
            runCatching { LocalDate.of(year, month, day) }.getOrNull()
        } else null

    val allFilled = dayText.isNotBlank() && monthText.isNotBlank() &&
        (yearUnknown || yearText.length == 4)
    val isInvalidDate = allFilled && validDate == null
    val isInFuture = validDate != null && !yearUnknown && validDate.isAfter(LocalDate.now())

    val profile: SharedPerson? =
        if (name.isNotBlank() && validDate != null && !isInFuture) {
            SharedPerson(
                name = name.trim(),
                day = validDate.dayOfMonth,
                month = validDate.monthValue,
                year = if (yearUnknown) null else validDate.year
            )
        } else null

    // Enregistrement automatique dès que le profil est complet et valide
    LaunchedEffect(profile) { profile?.let { store.save(it) } }

    val profileQr: ImageBitmap? = remember(profile) {
        profile?.let { QrGenerator.create(ShareCodec.encode(listOf(it))).asImageBitmap() }
    }

    // --- QR code de tous les anniversaires -------------------------------------
    // On mémorise les anniversaires DÉCOCHÉS : un anniversaire ajouté plus tard est donc coché par défaut.
    var excludedIds by rememberSaveable { mutableStateOf(emptySet<Long>()) }
    val selected = remember(birthdays, excludedIds) {
        birthdays.filter { it.id !in excludedIds }
    }
    val pages = remember(selected) {
        selected
            .map { SharedPerson(it.name, it.day, it.month, it.year) }
            .chunked(PEOPLE_PER_QR)
    }
    var showAll by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    val currentPage = page.coerceIn(0, (pages.size - 1).coerceAtLeast(0))

    val allQr: ImageBitmap? = remember(pages, currentPage, showAll) {
        if (showAll && pages.isNotEmpty()) {
            QrGenerator.create(
                ShareCodec.encode(pages[currentPage]),
                level = ErrorCorrectionLevel.L
            ).asImageBitmap()
        } else null
    }

    // --- Scan ----------------------------------------------------------------
    val msgInvalid = stringResource(R.string.share_scan_invalid)
    val msgImportedTemplate = stringResource(R.string.share_imported)

    fun toast(message: String) =
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()

    var showScanner by rememberSaveable { mutableStateOf(false) }

    fun handleScanned(text: String) {
        val people = ShareCodec.decode(text)
        if (people == null) {
            toast(msgInvalid)
        } else {
            onImport(people) { added ->
                toast(String.format(msgImportedTemplate, added, people.size - added))
            }
        }
    }

    // --- Interface -----------------------------------------------------------
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Mon profil
        SectionTitle(stringResource(R.string.share_my_profile))
        Text(
            text = stringResource(R.string.share_my_profile_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.field_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            DigitField(
                value = dayText,
                onValueChange = { dayText = it },
                label = stringResource(R.string.day_text),
                maxLength = 2,
                isError = isInvalidDate,
                imeAction = ImeAction.Next,
                modifier = Modifier.weight(1f)
            )
            DigitField(
                value = monthText,
                onValueChange = { monthText = it },
                label = stringResource(R.string.month_text),
                maxLength = 2,
                isError = isInvalidDate,
                imeAction = if (yearUnknown) ImeAction.Done else ImeAction.Next,
                modifier = Modifier.weight(1f)
            )
            DigitField(
                value = if (yearUnknown) "" else yearText,
                onValueChange = { yearText = it },
                label = stringResource(R.string.year_text),
                maxLength = 4,
                isError = isInvalidDate && !yearUnknown,
                enabled = !yearUnknown,
                imeAction = ImeAction.Done,
                modifier = Modifier.weight(1.4f)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = yearUnknown,
                onCheckedChange = {
                    yearUnknown = it
                    if (it) yearText = ""
                }
            )
            Text(stringResource(R.string.year_unknown))
        }

        if (isInvalidDate) {
            ErrorText(stringResource(R.string.error_invalid_date))
        } else if (isInFuture) {
            ErrorText(stringResource(R.string.error_future_date))
        }

        profileQr?.let {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                QrImage(it, stringResource(R.string.share_my_qr_desc))
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // 2. Tous mes anniversaires
        SectionTitle(stringResource(R.string.share_all_title))

        if (birthdays.isEmpty()) {
            Text(
                text = stringResource(R.string.share_all_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = stringResource(R.string.share_select_hint, selected.size, birthdays.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    enabled = excludedIds.isNotEmpty(),
                    onClick = { excludedIds = emptySet() }
                ) { Text(stringResource(R.string.share_select_all)) }

                TextButton(
                    enabled = selected.isNotEmpty(),
                    onClick = { excludedIds = birthdays.map { it.id }.toSet() }
                ) { Text(stringResource(R.string.share_select_none)) }
            }
            Column {
                birthdays.forEach { birthday ->
                    SelectableRow(
                        birthday = birthday,
                        checked = birthday.id !in excludedIds,
                        onCheckedChange = { checked ->
                            excludedIds = if (checked) excludedIds - birthday.id
                            else excludedIds + birthday.id
                        }
                    )
                }
            }
            if (!showAll) {
                Button(
                    onClick = { showAll = true },
                    enabled = selected.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.share_all_button)) }
            }
        }

        // Le QR code se met à jour automatiquement quand on modifie la sélection
        if (birthdays.isNotEmpty() && showAll) {
            allQr?.let {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    QrImage(it, stringResource(R.string.share_all_title))
                }
            }
            if (pages.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        enabled = currentPage > 0,
                        onClick = { page = currentPage - 1 }
                    ) { Text(stringResource(R.string.share_previous)) }

                    Text(
                        text = stringResource(R.string.share_all_page, currentPage + 1, pages.size),
                        style = MaterialTheme.typography.labelLarge
                    )

                    TextButton(
                        enabled = currentPage < pages.size - 1,
                        onClick = { page = currentPage + 1 }
                    ) { Text(stringResource(R.string.share_next)) }
                }
            }
            OutlinedButton(
                onClick = { showAll = false; page = 0 },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.share_all_hide)) }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // 3. Importer
        SectionTitle(stringResource(R.string.share_scan_title))
        Button(onClick = { showScanner = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.share_scan_button))
        }
    }

    if (showScanner) {
        QrScannerDialog(
            onResult = { text ->
                showScanner = false
                handleScanned(text)
            },
            onDismiss = { showScanner = false }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}

/** Ligne « case à cocher + nom + date » ; toute la ligne est cliquable. */
@Composable
private fun SelectableRow(
    birthday: Birthday,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // L'année 2000 (bissextile) permet d'afficher aussi le 29 février
    val dateText = LocalDate.of(2000, birthday.month, birthday.day).format(dayMonthFormatter)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(end = 12.dp))
        Column {
            Text(birthday.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                dateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Champ numérique limité à [maxLength] chiffres. */
@Composable
private fun DigitField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    maxLength: Int,
    isError: Boolean,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= maxLength) onValueChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        modifier = modifier
    )
}

/** Affiche un QR code sur fond blanc (nécessaire pour le scan, même en mode sombre). */
@Composable
private fun QrImage(bitmap: ImageBitmap, description: String) {
    Image(
        bitmap = bitmap,
        contentDescription = description,
        filterQuality = FilterQuality.None,
        modifier = Modifier
            .size(280.dp)
            .background(Color.White)
            .padding(8.dp)
    )
}
