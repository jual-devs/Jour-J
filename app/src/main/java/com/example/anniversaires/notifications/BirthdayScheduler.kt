package com.example.anniversaires.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object BirthdayScheduler {

    private const val WORK_NAME = "daily_birthday_check"

    /** Heure de la journée (locale) à laquelle la notification est envoyée. */
    private const val NOTIFICATION_HOUR = 8

    /**
     * Programme la vérification quotidienne, chaque jour vers 8h00.
     * L'appel est idempotent : si la tâche existe déjà, elle est conservée.
     * WorkManager la reprogramme automatiquement après un redémarrage du téléphone.
     */
    fun schedule(context: Context) {
        val now = LocalDateTime.now()
        var firstRun = now.toLocalDate().atTime(NOTIFICATION_HOUR, 0)
        if (!firstRun.isAfter(now)) firstRun = firstRun.plusDays(1)
        val initialDelay = Duration.between(now, firstRun)

        val request = PeriodicWorkRequestBuilder<BirthdayWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay.toMinutes(), TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
