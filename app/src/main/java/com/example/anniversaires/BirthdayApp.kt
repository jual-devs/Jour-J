package com.example.anniversaires

import android.app.Application
import com.example.anniversaires.notifications.BirthdayScheduler
import com.example.anniversaires.notifications.NotificationHelper

class BirthdayApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        BirthdayScheduler.schedule(this)
    }
}
