package com.example.anniversaires.widget

import android.content.Context
import android.content.Intent
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.anniversaires.MainActivity
import com.example.anniversaires.R
import com.example.anniversaires.data.AppDatabase
import com.example.anniversaires.util.UpcomingBirthday
import com.example.anniversaires.util.fullDateFormatter
import com.example.anniversaires.util.shortMonthFormatter
import com.example.anniversaires.util.upcoming
import java.time.LocalDate

// Matching your app's #E91E63 theme for the widget
private val WidgetColors = ColorProviders(
    light = lightColorScheme(
        primary = Color(0xFFE91E63),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD9E2),
        onPrimaryContainer = Color(0xFF3E001D),
    ),
    dark = darkColorScheme(
        primary = Color(0xFFFFB1C8),
        onPrimary = Color(0xFF650033),
        primaryContainer = Color(0xFF8E004A),
        onPrimaryContainer = Color(0xFFFFD9E2),
    )
)

class BirthdayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val next = AppDatabase.get(context)
            .birthdayDao()
            .getAll()
            .upcoming(LocalDate.now())
            .take(MAX_ITEMS)

        provideContent {
            // Pass your custom colors so the badge is pink (#E91E63) instead of wallpaper-colored
            GlanceTheme(colors = WidgetColors) {
                WidgetContent(context, next)
            }
        }
    }

    private companion object {
        const val MAX_ITEMS = 10 // Increased since LazyColumn supports scrolling
    }
}

@Composable
private fun WidgetContent(context: Context, items: List<UpcomingBirthday>) {
    val openAppAction = actionStartActivity(Intent(context, MainActivity::class.java))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(16.dp)
            .padding(12.dp)
    ) {
        Text(
            text = context.getString(R.string.widget_title),
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(openAppAction)
        )

        Spacer(GlanceModifier.height(8.dp))

        if (items.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxSize().clickable(openAppAction),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.widget_empty),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            // Scrollable list matching BirthdayListScreen
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(items, itemId = { it.birthday.id }) { item ->
                    Column {
                        WidgetUpcomingCard(
                            context = context,
                            item = item,
                            onClick = openAppAction
                        )
                        Spacer(GlanceModifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetUpcomingCard(
    context: Context,
    item: UpcomingBirthday,
    onClick: androidx.glance.action.Action
) {
    val resources = context.resources
    val isToday = item.daysUntil == 0L

    val daysLabel = when (item.daysUntil) {
        0L -> context.getString(R.string.today)
        1L -> context.getString(R.string.tomorrow)
        else -> resources.getQuantityString(
            R.plurals.days_until, item.daysUntil.toInt(), item.daysUntil.toInt()
        )
    }

    val cardBackground = if (isToday) {
        GlanceTheme.colors.primaryContainer
    } else {
        GlanceTheme.colors.surfaceVariant
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(cardBackground)
            .cornerRadius(12.dp)
            .padding(10.dp)
            .clickable(onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WidgetDateBadge(date = item.date)

        Spacer(GlanceModifier.width(12.dp))

        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = item.birthday.name,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )

            Text(
                text = item.date.format(fullDateFormatter).replaceFirstChar { it.uppercase() },
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp
                ),
                maxLines = 1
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
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(GlanceModifier.width(8.dp))

        Text(
            text = daysLabel,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/** Glance version of the « 15 / MARS » badge */
@Composable
private fun WidgetDateBadge(date: LocalDate) {
    Column(
        modifier = GlanceModifier
            .width(46.dp)
            .background(GlanceTheme.colors.primary)
            .cornerRadius(10.dp)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = TextStyle(
                color = GlanceTheme.colors.onPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = date.format(shortMonthFormatter).uppercase(),
            style = TextStyle(
                color = GlanceTheme.colors.onPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}