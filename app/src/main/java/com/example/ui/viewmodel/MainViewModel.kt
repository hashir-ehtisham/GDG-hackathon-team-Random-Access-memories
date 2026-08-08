package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.UserEntity
import com.example.data.repository.MohallaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository: MohallaRepository

    val themeMode: StateFlow<String>
    val language: StateFlow<String>
    val currentUserId: StateFlow<String>
    val currentRole: StateFlow<String>
    val whatsappOfficerNumber: StateFlow<String>

    init {
        val database = AppDatabase.getDatabase(application)
        val prefs = PreferencesManager(application)
        repository = MohallaRepository(
            userDao = database.userDao(),
            areaDao = database.areaDao(),
            taskDao = database.taskDao(),
            submissionDao = database.submissionDao(),
            reportDao = database.reportDao(),
            preferencesManager = prefs
        )

        themeMode = repository.themeModeFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM"
        )
        language = repository.languageFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), "EN"
        )
        currentUserId = repository.currentUserIdFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), ""
        )
        currentRole = repository.currentRoleFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), "NONE"
        )
        whatsappOfficerNumber = repository.whatsappOfficerNumberFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), "03355316899"
        )

        viewModelScope.launch {
            repository.seedDemoData()
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repository.setLanguage(lang)
        }
    }

    fun setWhatsappOfficerNumber(number: String) {
        viewModelScope.launch {
            repository.setWhatsappOfficerNumber(number)
        }
    }

    fun selectUserSession(userId: String, role: String) {
        viewModelScope.launch {
            repository.setUserSession(userId, role)
        }
    }

    fun clearSession() {
        viewModelScope.launch {
            repository.clearSession()
        }
    }
}
