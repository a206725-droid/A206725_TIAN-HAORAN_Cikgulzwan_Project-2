package com.studytrack.myapplication.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class PublicStudyGoal(
    val userId: String = "",
    val userName: String = "",
    val totalStudyHours: Double = 0.0,
    @ServerTimestamp
    val lastUpdated: Date? = null
)
