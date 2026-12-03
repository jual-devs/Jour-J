package com.example.anniversaires.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.anniversaires.R
import com.example.anniversaires.data.Birthday
import com.example.anniversaires.util.dayMonthFormatter
import com.example.anniversaires.util.monthYearFormatter
import com.example.anniversaires.util.occurrenceIn
import java.time.LocalDate
import java.time.YearMonth

private val WEEK_DAYS = listOf("L", "M", "M", "J", "V", "S", "D")

/**
 * Vue « calendrier » : grille mensuelle (semaine commençant le lundi).
 * Un point sous un jour indique la présence d'au moins un anniversaire.
 * Un appui sur un jour filtre la liste affichée en dessous.
 */
@Composable
fun CalendarScreen(
    birthdays: List<Birthday>,
    onSelect: (Birthday) -> Unit,
    modifier: Modifier = Modifier
) {
    val resources = LocalContext.current.resources
    val today = LocalDate.now()

    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    var selectedDay by rememberSaveable { mutableStateOf<Int?>(null) }

    val month = remember(monthOffset, today) { YearMonth.from(today).plusMonths(monthOffset.toLong()) }

    // jour du mois -> anniversaires de ce jour
    val byDay: Map<Int, List<Birthday>> = remember(birthdays, month) {
        birthdays
            .mapNotNull { birthday ->
                val date = birthday.occurrenceIn(month.year)
                if (YearMonth.from(date) == month) date.dayOfMonth to birthday else null
            }
            .groupBy({ it.first }, { it.second })
    }

    val shown: List<Pair<Int, Birthday>> = remember(byDay, selectedDay) {
        val days = selectedDay?.let { listOf(it) } ?: byDay.keys.sorted()
        days.flatMap { day -> byDay[day].orEmpty().map { day to it } }
    }

    Column(modifier = modifier.fillMaxSize()) {

        // --- En-tête : mois précédent / titre / mois suivant -----------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { monthOffset--; selectedDay = null }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.previous_month)
                )
            }
            Text(
                text = month.format(monthYearFormatter).replaceFirstChar { it.uppercase() },
                modifier = Modifier
                    .weight(1f)
                    .clickable { monthOffset = 0; selectedDay = null },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = { monthOffset++; selectedDay = null }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.next_month)
                )
            }
        }

        // --- Noms des jours de la semaine ------------------------------------
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            WEEK_DAYS.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- Grille des jours -------------------------------------------------
        val daysInMonth = month.lengthOfMonth()
        val firstOffset = month.atDay(1).dayOfWeek.value - 1 // lundi = 0
        val rows = (firstOffset + daysInMonth + 6) / 7

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val day = row * 7 + col - firstOffset + 1
                        if (day in 1..daysInMonth) {
                            DayCell(
                                day = day,
                                isToday = month == YearMonth.from(today) && day == today.dayOfMonth,
                                isSelected = day == selectedDay,
                                hasBirthday = byDay.containsKey(day),
                                modifier = Modifier.weight(1f),
                                onClick = { selectedDay = if (selectedDay == day) null else day }
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))

        // --- Liste sous la grille ---------------------------------------------
        val title = selectedDay?.let {
            stringResource(R.string.calendar_day_title, month.atDay(it).format(dayMonthFormatter))
        } ?: stringResource(R.string.calendar_month_title)

        Text(
            text = title,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        if (shown.isEmpty()) {
            Text(
                text = stringResource(
                    if (selectedDay != null) R.string.calendar_no_birthday_day
                    else R.string.calendar_no_birthday_month
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Marge en bas pour ne pas cacher la dernière ligne derrière le bouton « Ajouter »
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(shown, key = { it.second.id }) { (day, birthday) ->
                    val date = month.atDay(day)
                    val age = birthday.year?.let { month.year - it }?.takeIf { it >= 0 }
                    ListItem(
                        headlineContent = { Text(birthday.name, fontWeight = FontWeight.Medium) },
                        supportingContent = {
                            Text(date.format(dayMonthFormatter))
                        },
                        trailingContent = age?.let {
                            {
                                Text(
                                    resources.getQuantityString(R.plurals.age_years, it, it),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        },
                        modifier = Modifier.clickable { onSelect(birthday) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isToday: Boolean,
    isSelected: Boolean,
    hasBirthday: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val background = when {
        isSelected -> colors.primary
        isToday -> colors.primaryContainer
        else -> Color.Transparent
    }
    val content = when {
        isSelected -> colors.onPrimary
        isToday -> colors.onPrimaryContainer
        else -> colors.onSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            color = content,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )
        if (hasBirthday) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.onPrimary else colors.tertiary)
            )
        }
    }
}
