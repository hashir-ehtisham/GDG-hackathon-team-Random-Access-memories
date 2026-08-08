package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AreaEntity
import com.example.data.model.ReportEntity
import com.example.data.model.UserEntity
import com.example.data.repository.MohallaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder

class GovernmentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MohallaRepository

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
    }

    val allCitizens: StateFlow<List<UserEntity>> = repository.allCitizensFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val pendingCitizens: StateFlow<List<UserEntity>> = repository.pendingCitizensFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allAreas: StateFlow<List<AreaEntity>> = repository.allAreasFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allReports: StateFlow<List<ReportEntity>> = repository.allReportsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing

    private val _currentReport = MutableStateFlow<ReportEntity?>(null)
    val currentReport: StateFlow<ReportEntity?> = _currentReport

    fun verifyCitizen(userId: String, isApproved: Boolean) {
        viewModelScope.launch {
            repository.verifyCitizen(userId, isApproved)
        }
    }

    fun updateRating(userId: String, rating: Float) {
        viewModelScope.launch {
            repository.updateCitizenRating(userId, rating)
        }
    }

    fun saveAreaBoundary(name: String, centerLat: Double, centerLng: Double, radiusKm: Double) {
        viewModelScope.launch {
            repository.saveArea(name, centerLat, centerLng, radiusKm)
        }
    }

    fun runWeeklyAiAnalysis(areaId: String) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val report = repository.runWeeklyAiAnalysis(areaId)
                _currentReport.value = report
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    val whatsappOfficerNumber: StateFlow<String> = repository.whatsappOfficerNumberFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "03355316899"
    )

    fun openWhatsAppMessage(context: Context, phoneNumber: String, messageText: String) {
        try {
            val targetNum = phoneNumber.ifBlank { whatsappOfficerNumber.value }.ifBlank { "03355316899" }
            val rawClean = targetNum.replace("+", "").replace("-", "").replace(" ", "")
            val cleanPhone = if (rawClean.startsWith("03") && rawClean.length == 11) {
                "92" + rawClean.substring(1)
            } else {
                rawClean
            }
            val encodedMsg = URLEncoder.encode(messageText, "UTF-8")
            val url = "https://wa.me/$cleanPhone?text=$encodedMsg"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
