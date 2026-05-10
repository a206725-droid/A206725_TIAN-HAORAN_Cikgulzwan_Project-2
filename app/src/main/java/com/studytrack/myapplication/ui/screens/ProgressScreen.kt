package com.studytrack.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.studytrack.myapplication.ui.theme.MyApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Analytics", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                ProgressSummaryCard()
            }

            item {
                Text(
                    text = "Weekly Activity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                WeeklyChartPlaceholder()
            }

            item {
                Text(
                    text = "Achievements",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            val achievements = listOf(
                AchievementData("Early Bird", "Completed a task before 8 AM", Icons.Default.WbSunny, Color(0xFFFFD54F)),
                AchievementData("Deep Work", "Studied for 4 hours straight", Icons.Default.OfflineBolt, Color(0xFF81C784)),
                AchievementData("Subject Master", "Finished all Math modules", Icons.Default.Grade, Color(0xFF64B5F6))
            )

            items(achievements) { achievement ->
                AchievementCard(achievement)
            }

            item {
                MotivationalCard()
            }
        }
    }
}

@Composable
fun ProgressSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Overall Progress", color = Color.White.copy(alpha = 0.8f))
            Text("78%", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { 0.78f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.2f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("12 Tasks Completed", color = Color.White.copy(alpha = 0.8f))
                Text("4 Left", color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
fun WeeklyChartPlaceholder() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val heights = listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 0.3f, 0.8f)
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight(h)
                    .padding(horizontal = 4.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), MaterialTheme.shapes.small)
            )
        }
    }
}

data class AchievementData(val title: String, val desc: String, val icon: ImageVector, val color: Color)

@Composable
fun AchievementCard(data: AchievementData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = data.color.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(data.icon, contentDescription = null, tint = data.color)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(data.title, fontWeight = FontWeight.Bold)
                Text(data.desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun MotivationalCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "Keep going, Alex! You're only 2 tasks away from your weekly goal.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgressPreview() {
    MyApplicationTheme {
        ProgressScreen()
    }
}
