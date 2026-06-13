package com.studytrack.myapplication.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.myapplication.data.dao.StudySessionDao
import com.studytrack.myapplication.data.entity.StudySession
import com.studytrack.myapplication.data.model.PublicStudyGoal
import com.studytrack.myapplication.data.model.Quote
import com.studytrack.myapplication.data.repository.FirestoreRepository
import com.studytrack.myapplication.RetrofitClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/**
 * UI State for the Study feature.
 */
data class StudyUiState(
    val sessions: List<StudySession> = emptyList(),
    val leaderboard: List<PublicStudyGoal> = emptyList(),
    val dailyQuote: Quote = Quote("Loading inspiration...", "System"),
    val isLoading: Boolean = false,
    val isQuoteLoading: Boolean = false,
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
        // Load leaderboard on start
        refreshLeaderboard()
        // Fetch motivational quote from REST API
        fetchDailyQuote()
    }

    private fun observeSessions() {
        studySessionDao.getAllSessions()
            .onEach { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchDailyQuote() {
        viewModelScope.launch {
            _uiState.update { it.copy(isQuoteLoading = true) }
            try {
                val quote = RetrofitClient.instance.getRandomQuote()
                _uiState.update { it.copy(dailyQuote = quote, isQuoteLoading = false) }
            } catch (e: Exception) {
                Log.e("StudyViewModel", "API Fetch Failed", e)
                _uiState.update { 
                    it.copy(
                        dailyQuote = Quote("Believe you can and you're halfway there.", "T. Roosevelt"),
                        isQuoteLoading = false 
                    ) 
                }
            }
        }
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

    fun refreshLeaderboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val board = firestoreRepository.getLeaderboard()
                _uiState.update { it.copy(leaderboard = board, isLoading = false) }
                Log.d("StudyViewModel", "Leaderboard refreshed: ${board.size} items")
            } catch (e: Exception) {
                Log.e("StudyViewModel", "Failed to refresh leaderboard", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load leaderboard: ${e.message}") }
            }
        }
    }

    fun uploadUserGoal(userId: String, userName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncStatus = null) }
            try {
                withTimeout(10000L) {
                    Log.d("StudyViewModel", "Sync started: Reading local data...")
                    val currentSessions = studySessionDao.getAllSessions().first()
                    val totalMinutes = currentSessions.sumOf { it.durationMinutes }
                    val totalHours = totalMinutes.toDouble() / 60.0
                    
                    Log.d("StudyViewModel", "Syncing: $totalHours hours for $userName")
                    val goal = PublicStudyGoal(
                        userId = userId,
                        userName = userName,
                        totalStudyHours = totalHours,
                        lastUpdated = null
                    )
                    
                    firestoreRepository.updateUserGoal(goal)
                    Log.d("StudyViewModel", "Firestore write successful!")
                }
                
                _uiState.update { it.copy(isSyncing = false, syncStatus = SyncResult.Success) }
                refreshLeaderboard()
                
            } catch (e: Exception) {
                val errorMsg = if (e is kotlinx.coroutines.TimeoutCancellationException) "Network Timeout" else e.message ?: "Unknown Error"
                Log.e("StudyViewModel", "Sync failed: $errorMsg", e)
                _uiState.update { 
                    it.copy(
                        isSyncing = false, 
                        syncStatus = SyncResult.Error(errorMsg)
                    ) 
                }
            }
        }
    }

    fun clearSyncStatus() {
        _uiState.update { it.copy(syncStatus = null) }
    }
}
