package com.example.anniversaires.share

import android.content.Context

/** Mémorise « mes informations » (nom + date de naissance) dans les préférences de l'application. */
class ProfileStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("profile", Context.MODE_PRIVATE)

    fun load(): SharedPerson? {
        val name = prefs.getString("name", null) ?: return null
        return SharedPerson(
            name = name,
            day = prefs.getInt("day", 1),
            month = prefs.getInt("month", 1),
            year = prefs.getInt("year", -1).takeIf { it > 0 }
        )
    }

    fun save(profile: SharedPerson) {
        prefs.edit()
            .putString("name", profile.name)
            .putInt("day", profile.day)
            .putInt("month", profile.month)
            .putInt("year", profile.year ?: -1)
            .apply()
    }
}
