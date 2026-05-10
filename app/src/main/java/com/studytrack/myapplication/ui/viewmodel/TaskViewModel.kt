package com.studytrack.myapplication.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel

data class TaskItemData(
    val subject: String,
    val deadline: String,
    val priority: String,
    val icon: ImageVector
)

class TaskViewModel : ViewModel() {
    private val _tasks = mutableStateListOf(
        TaskItemData("Mathematics", "2 hours left", "High", Icons.Default.Calculate),
        TaskItemData("Physics", "Tomorrow", "Medium", Icons.Default.Science),
        TaskItemData("History", "Friday", "Low", Icons.Default.HistoryEdu)
    )
    val tasks: List<TaskItemData> = _tasks

    fun addTask(subject: String, deadline: String, priority: String) {
        _tasks.add(
            TaskItemData(
                subject = subject,
                deadline = deadline,
                priority = priority,
                icon = Icons.Default.MenuBook
            )
        )
    }
}
