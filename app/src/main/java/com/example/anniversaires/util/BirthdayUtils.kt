package com.example.anniversaires.util

import com.example.anniversaires.data.Birthday
import java.time.LocalDate
import java.time.Year
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// ---------------------------------------------------------------------------
// Formats d'affichage des dates (en français)
// ---------------------------------------------------------------------------

private val FR: Locale = Locale.FRENCH

/** « 15 mars » */
val dayMonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", FR)

/** « 15 mars » abrégé pour le widget : « 15 mars », « 3 nov. » */
val shortDayMonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", FR)

/** « samedi 15 mars » */
val fullDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM", FR)

/** « novembre 2026 » */
val monthYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", FR)

/** « 15 mars 1990 » */
val dayMonthYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", FR)

/** « nov. » */
val shortMonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM", FR)

// ---------------------------------------------------------------------------
// Calculs autour des anniversaires
// ---------------------------------------------------------------------------

/** Un anniversaire avec sa prochaine occurrence calculée. */
data class UpcomingBirthday(
    val birthday: Birthday,
    /** Date de la prochaine occurrence (aujourd'hui inclus). */
    val date: LocalDate,
    /** Âge que la personne aura à cette date, ou null si l'année est inconnue. */
    val age: Int?,
    /** Nombre de jours restants (0 = aujourd'hui). */
    val daysUntil: Long
)

/**
 * Date de l'anniversaire dans l'année donnée.
 * Une personne née un 29 février fête son anniversaire le 28 février
 * lors des années non bissextiles.
 */
fun Birthday.occurrenceIn(year: Int): LocalDate =
    if (month == 2 && day == 29 && !Year.isLeap(year.toLong())) {
        LocalDate.of(year, 2, 28)
    } else {
        LocalDate.of(year, month, day)
    }

/** Prochaine occurrence à partir de [from] (le jour même est inclus). */
fun Birthday.nextOccurrence(from: LocalDate): LocalDate {
    val thisYear = occurrenceIn(from.year)
    return if (thisYear.isBefore(from)) occurrenceIn(from.year + 1) else thisYear
}

/** Âge à la date donnée, ou null si l'année de naissance est inconnue. */
fun Birthday.ageOn(date: LocalDate): Int? = year?.let { date.year - it }

/**
 * Trie les anniversaires dans l'ordre chronologique, de la date [from]
 * jusqu'à la même date l'année suivante.
 */
fun List<Birthday>.upcoming(from: LocalDate = LocalDate.now()): List<UpcomingBirthday> =
    map { birthday ->
        val date = birthday.nextOccurrence(from)
        UpcomingBirthday(
            birthday = birthday,
            date = date,
            age = birthday.ageOn(date),
            daysUntil = ChronoUnit.DAYS.between(from, date)
        )
    }.sortedWith(compareBy({ it.date }, { it.birthday.name.lowercase() }))
