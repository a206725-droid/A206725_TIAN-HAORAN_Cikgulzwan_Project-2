package com.studytrack.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.myapplication.data.dao.StudySessionDao
import com.studytrack.myapplication.data.entity.StudySession
import com.studytrack.myapplication.data.model.PublicStudyGoal
import com.studytrack.myapplication.data.repository.FirestoreRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for the Study feature.
 */
data class StudyUiState(
    val sessions: List<StudySession> = emptyList(),
    val leaderboard: List<PublicStudyGoal> = emptyList(),
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val syncStatus: SyncResult? = null,
    val errorMessage: String? = null
)

sealed class SyncResult {
    object Success : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class StudyViewModel(
    private val studySessionDao: StudySessionDao,
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    init {
        // Automatically observe local sessions from Room
        observeSessions()
    }

    private fun observeSessions() {
        studySessionDao.getAllSessions()
            .onEach { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
            }
            .launchIn(viewModelScope)
    }

    // --- Local Room Operations ---

    fun addSession(subject: String, duration: Int, notes: String) {
        viewModelScope.launch {
            val session = StudySession(
                subjectName = subject,
                durationMinutes = duration,
                date = System.currentTimeMillis(),
                notes = notes
            )
            studySessionDao.insert(session)
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            studySessionDao.delete(session)
        }
    }

    fun updateSession(session: StudySession) {
        viewModelScope.launch {
            studySessionDao.update(session)
        }
    }

    // --- Firestore Operations ---

    /**
     * Fetch the latest leaderboard data from Firestore.
     */
    fun refreshLeaderboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val board = firestoreRepository.getLeaderboard()
                _uiState.update { it.copy(leaderboard = board, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load leaderboard: ${e.message}") }
            }
        }
    }

    /**
     * Push current user's study goal to Firestore.
     */
    fun uploadUserGoal(userId: String, userName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncStatus = null) }
            try {
                // Calculate total hours from current sessions
                val totalMinutes = _uiState.value.sessions.sumOf { it.durationMinutes }
                val totalHours = totalMinutes.toDouble() / 60.0

                val goal = PublicStudyGoal(
                    userId = userId,
                    userName = userName,
                    totalStudyHours = totalHours
                )
                firestoreRepository.updateUserGoal(goal)
                
                _uiState.update { it.copy(isSyncing = false, syncStatus = SyncResult.Success) }
                refreshLeaderboard()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSyncing = false, 
                        syncStatus = SyncResult.Error(e.message ?: "Unknown error")
                    ) 
                }
            }
        }
    }

    fun clearSyncStatus() {
        _uiState.update { it.copy(syncStatus = null) }
    }
}
