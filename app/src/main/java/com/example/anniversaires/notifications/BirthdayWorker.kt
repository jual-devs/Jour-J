package com.example.anniversaires.notifications

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.anniversaires.data.AppDatabase
import com.example.anniversaires.util.ageOn
import com.example.anniversaires.util.nextOccurrence
import com.example.anniversaires.widget.BirthdayWidget
import java.time.LocalDate

/**
 * Tâche exécutée une fois par jour : envoie une notification pour chaque
 * anniversaire du jour, puis rafraîchit le widget.
 */
class BirthdayWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        val birthdays = AppDatabase.get(applicationContext).birthdayDao().getAll()

        birthdays
            .filter { it.nextOccurrence(today) == today }
            .forEach { NotificationHelper.notifyBirthday(applicationContext, it, it.ageOn(today)) }

        BirthdayWidget().updateAll(applicationContext)
        return Result.success()
    }
}
