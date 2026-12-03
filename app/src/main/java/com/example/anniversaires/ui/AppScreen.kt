package com.example.anniversaires.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.anniversaires.R
import com.example.anniversaires.data.Birthday

/**
 * Écran principal : deux onglets (liste / calendrier) et un bouton « Ajouter ».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen(viewModel: BirthdayViewModel) {
    val birthdays by viewModel.birthdays.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var editedBirthday by remember { mutableStateOf<Birthday?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.app_name)) })
        },
        floatingActionButton = {
            // Pas de bouton « Ajouter » sur l'onglet Partage
            if (selectedTab != 2) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add)) }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.tab_list)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.tab_calendar)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(stringResource(R.string.tab_share)) }
                )
            }

            when (selectedTab) {
                0 -> BirthdayListScreen(
                    birthdays = birthdays,
                    onSelect = { editedBirthday = it }
                )
                1 -> CalendarScreen(
                    birthdays = birthdays,
                    onSelect = { editedBirthday = it }
                )
                else -> ShareScreen(
                    birthdays = birthdays,
                    onImport = viewModel::importPeople
                )
            }
        }
    }

    if (showAddDialog) {
        BirthdayDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, day, month, year ->
                viewModel.add(name, day, month, year)
                showAddDialog = false
            }
        )
    }

    editedBirthday?.let { birthday ->
        BirthdayDialog(
            initial = birthday,
            onDismiss = { editedBirthday = null },
            onSave = { name, day, month, year ->
                viewModel.update(birthday.copy(name = name, day = day, month = month, year = year))
                editedBirthday = null
            },
            onDelete = {
                viewModel.delete(birthday)
                editedBirthday = null
            }
        )
    }
}
