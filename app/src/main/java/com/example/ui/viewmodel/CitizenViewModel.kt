package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AreaEntity
import com.example.data.model.SubmissionEntity
import com.example.data.model.TaskEntity
import com.example.data.model.UserEntity
import com.example.data.repository.MohallaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class CitizenViewModel(application: Application) : AndroidViewModel(application) {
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

    val currentUserId = repository.currentUserIdFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )

    val currentUser: StateFlow<UserEntity?> = currentUserId.flatMapLatest { id ->
        if (id.isNotBlank()) repository.getUserByIdFlow(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAreas: StateFlow<List<AreaEntity>> = repository.allAreasFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val userTasks: StateFlow<List<TaskEntity>> = currentUserId.flatMapLatest { id ->
        if (id.isNotBlank()) repository.getTasksForUserFlow(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSubmissions: StateFlow<List<SubmissionEntity>> = currentUserId.flatMapLatest { id ->
        if (id.isNotBlank()) repository.getSubmissionsForUserFlow(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGeneratingTask = MutableStateFlow(false)
    val isGeneratingTask: StateFlow<Boolean> = _isGeneratingTask

    private val _submissionText = MutableStateFlow("")
    val submissionText: StateFlow<String> = _submissionText

    private val _timeRemaining = MutableStateFlow("00:00:00")
    val timeRemaining: StateFlow<String> = _timeRemaining

    private val _boundaryMismatchNotice = MutableStateFlow<String?>(null)
    val boundaryMismatchNotice: StateFlow<String?> = _boundaryMismatchNotice

    private var timerJob: Job? = null

    fun setSubmissionText(text: String) {
        _submissionText.value = text
    }

    fun startCountdownTimer(expiryMillis: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val diff = expiryMillis - System.currentTimeMillis()
                if (diff <= 0) {
                    _timeRemaining.value = "EXPIRED"
                    break
                }
                val hours = (diff / (1000 * 60 * 60)) % 24
                val minutes = (diff / (1000 * 60)) % 60
                val seconds = (diff / 1000) % 60
                _timeRemaining.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                delay(1000)
            }
        }
    }

    fun checkLocationBoundary(userLat: Double?, userLng: Double?, area: AreaEntity) {
        if (userLat == null || userLng == null) {
            _boundaryMismatchNotice.value = null
            return
        }
        val distKm = haversineDistance(userLat, userLng, area.centerLat, area.centerLng)
        if (distKm > area.radiusKm) {
            _boundaryMismatchNotice.value = "Warning: Your GPS coordinates (${String.format("%.4f", userLat)}, ${String.format("%.4f", userLng)}) are ${String.format("%.1f", distKm)}km away from the center of '${area.name}' boundary (${area.radiusKm}km radius)."
        } else {
            _boundaryMismatchNotice.value = null
        }
    }

    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun registerCitizenProfile(
        name: String,
        cnic: String,
        cnicPhotoUri: String,
        phone: String,
        lat: Double?,
        lng: Double?,
        selectedArea: AreaEntity,
        profession: String,
        yearsExp: Int,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerCitizen(
                name = name,
                cnic = cnic,
                cnicPhotoUri = cnicPhotoUri,
                phone = phone,
                lat = lat,
                lng = lng,
                areaId = selectedArea.id,
                areaName = selectedArea.name,
                profession = profession,
                yearsExperience = yearsExp
            )
            onComplete()
        }
    }

    fun generateDailyTask() {
        val uId = currentUserId.value
        if (uId.isBlank()) return
        viewModelScope.launch {
            _isGeneratingTask.value = true
            try {
                val task = repository.generateDailyTaskForUser(uId)
                startCountdownTimer(task.expiryTimeMillis)
            } finally {
                _isGeneratingTask.value = false
            }
        }
    }

    fun submitTask(taskId: String, onComplete: () -> Unit) {
        val uId = currentUserId.value
        val text = _submissionText.value.trim()
        if (uId.isBlank() || text.isBlank()) return

        viewModelScope.launch {
            repository.submitTaskResponse(taskId, uId, text)
            _submissionText.value = ""
            onComplete()
        }
    }
}
