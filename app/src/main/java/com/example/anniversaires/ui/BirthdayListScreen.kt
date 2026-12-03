package com.example.anniversaires.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.anniversaires.R
import com.example.anniversaires.data.Birthday
import com.example.anniversaires.util.UpcomingBirthday
import com.example.anniversaires.util.fullDateFormatter
import com.example.anniversaires.util.shortMonthFormatter
import com.example.anniversaires.util.upcoming
import java.time.LocalDate

/**
 * Vue « liste » : vignettes classées chronologiquement, de la date du jour
 * jusqu'à la même date l'année suivante.
 */
@Composable
fun BirthdayListScreen(
    birthdays: List<Birthday>,
    onSelect: (Birthday) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val items = remember(birthdays, today) { birthdays.upcoming(today) }

    if (items.isEmpty()) {
        Box(modifier = modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.empty_list),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        // Marge en bas pour ne pas cacher la dernière vignette derrière le bouton « Ajouter »
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.birthday.id }) { item ->
            UpcomingCard(item = item, onClick = { onSelect(item.birthday) })
        }
    }
}

@Composable
private fun UpcomingCard(item: UpcomingBirthday, onClick: () -> Unit) {
    val resources = LocalContext.current.resources
    val isToday = item.daysUntil == 0L

    val daysLabel = when (item.daysUntil) {
        0L -> stringResource(R.string.today)
        1L -> stringResource(R.string.tomorrow)
        else -> resources.getQuantityString(
            R.plurals.days_until, item.daysUntil.toInt(), item.daysUntil.toInt()
        )
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateBadge(date = item.date)
            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.birthday.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.date.format(fullDateFormatter).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium
                )
                item.age?.takeIf { it >= 0 }?.let { age ->
                    val ageText = if (isToday) {
                        resources.getQuantityString(R.plurals.age_is_today, age, age)
                    } else {
                        // « 29 → 30 ans » : âge actuel → âge à la prochaine date
                        resources.getQuantityString(R.plurals.age_change, age, age - 1, age)
                    }
                    Text(
                        text = ageText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            Text(
                text = daysLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Petite pastille « 15 / MARS ». */
@Composable
private fun DateBadge(date: LocalDate) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(
            modifier = Modifier
                .width(56.dp)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = date.format(shortMonthFormatter).uppercase(),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
