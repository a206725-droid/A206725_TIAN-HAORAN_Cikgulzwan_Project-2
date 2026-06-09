package com.studytrack.myapplication.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.studytrack.myapplication.data.model.PublicStudyGoal
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val leaderboardCollection = firestore.collection("study_leaderboard")

    /**
     * Add or update the user's study goal in the leaderboard.
     */
    suspend fun updateUserGoal(goal: PublicStudyGoal) {
        try {
            leaderboardCollection.document(goal.userId)
                .set(goal)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    /**
     * Get all public study goals from the leaderboard, sorted by total study hours descending.
     */
    suspend fun getLeaderboard(): List<PublicStudyGoal> {
        return try {
            leaderboardCollection
                .orderBy("totalStudyHours", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(PublicStudyGoal::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Delete a user's goal record from the leaderboard.
     */
    suspend fun deleteUserGoal(userId: String) {
        try {
            leaderboardCollection.document(userId)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
