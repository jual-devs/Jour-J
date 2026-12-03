package com.example.anniversaires.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.anniversaires.data.AppDatabase
import com.example.anniversaires.data.Birthday
import com.example.anniversaires.widget.BirthdayWidget
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.anniversaires.share.SharedPerson

class BirthdayViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).birthdayDao()

    val birthdays: StateFlow<List<Birthday>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(name: String, day: Int, month: Int, year: Int?) {
        viewModelScope.launch {
            dao.insert(Birthday(name = name, day = day, month = month, year = year))
            refreshWidget()
        }
    }

    fun update(birthday: Birthday) {
        viewModelScope.launch {
            dao.update(birthday)
            refreshWidget()
        }
    }

    fun delete(birthday: Birthday) {
        viewModelScope.launch {
            dao.delete(birthday)
            refreshWidget()
        }
    }

    /**
     * Importe des personnes reçues par QR code. Celles qui existent déjà
     * (même nom, même date) sont ignorées. [onDone] reçoit le nombre ajouté.
     */
    fun importPeople(people: List<SharedPerson>, onDone: (added: Int) -> Unit) {
        viewModelScope.launch {
            val seen = dao.getAll()
                .mapTo(mutableSetOf<String>()) { key(it.name, it.day, it.month, it.year) }
            var added = 0
            for (p in people) {
                if (seen.add(key(p.name, p.day, p.month, p.year))) {
                    dao.insert(Birthday(name = p.name, day = p.day, month = p.month, year = p.year))
                    added++
                }
            }
            if (added > 0) refreshWidget()
            onDone(added)
        }
    }

    private fun key(name: String, day: Int, month: Int, year: Int?) =
        "${name.trim().lowercase()}|$day|$month|${year ?: 0}"

    private suspend fun refreshWidget() {
        BirthdayWidget().updateAll(getApplication())
    }
}
