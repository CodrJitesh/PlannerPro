package com.example.plannerpro.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class SkillStatus {
    Completed,
    InProgress,
    NotStarted,
}

private data class SkillItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val status: SkillStatus,
    val videoUrl: String,
)

@Composable
fun SkillTrackerScreen(
    viewModel: PlannerViewModel,
    showBack: Boolean = true,
    onBack: () -> Unit,
    onContinueLearning: () -> Unit,
) {
    val calendar = remember { Calendar.getInstance() }
    val context = LocalContext.current
    var selectedDateLabel by remember { mutableStateOf("Today") }
    val datePicker = remember(context) {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                val formatter = SimpleDateFormat("dd MMM", Locale.getDefault())
                selectedDateLabel = formatter.format(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        )
    }

    var skills by remember {
        mutableStateOf(
            listOf(
                SkillItem(
                    1,
                    "Java Basics",
                    "Variables, Data Types, Operators",
                    Color(0xFF16A34A),
                    SkillStatus.Completed,
                    "https://www.youtube.com/watch?v=Qgl81fPcLc8",
                ),
                SkillItem(
                    2,
                    "Data Structures",
                    "Arrays, Linked Lists, Stacks, Queues",
                    Color(0xFF2563EB),
                    SkillStatus.InProgress,
                    "https://www.youtube.com/watch?v=RBSGKlAvoiM",
                ),
                SkillItem(
                    3,
                    "SQL Basics",
                    "Queries, Joins, Filters, Aggregations",
                    Color(0xFF7C3AED),
                    SkillStatus.NotStarted,
                    "https://www.youtube.com/watch?v=HXV3zeQKqGY",
                ),
                SkillItem(
                    4,
                    "Git & GitHub",
                    "Repositories, Commits, Branches",
                    Color(0xFFF59E0B),
                    SkillStatus.NotStarted,
                    "https://www.youtube.com/watch?v=RGOj5yH7evk",
                ),
                SkillItem(
                    5,
                    "APIs & Web Basics",
                    "REST APIs, HTTP Methods, JSON",
                    Color(0xFFEF4444),
                    SkillStatus.NotStarted,
                    "https://www.youtube.com/watch?v=GZvSYJDk-us",
                ),
            )
        )
    }

    val total = skills.size
    val completed = skills.count { it.status == SkillStatus.Completed }
    val inProgress = skills.count { it.status == SkillStatus.InProgress }
    val remaining = total - completed - inProgress
    val completion = if (total == 0) 0f else completed / total.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            TrackerTopBar(
                subtitle = "Track your progress and become better every day!",
                dateLabel = selectedDateLabel,
                showBack = showBack,
                onBack = onBack,
                onCalendar = { datePicker.show() },
            )
        }

        item {
            OverallProgressCard(
                completion = completion,
                completed = completed,
                total = total,
                inProgress = inProgress,
                remaining = remaining,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Your Skills", style = MaterialTheme.typography.titleLarge)
                Text("${skills.size} Skills", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        items(skills, key = { it.id }) { skill ->
            SkillRow(
                skill = skill,
                isSaved = viewModel.isCourseSaved(skill.id),
                onToggleStatus = {
                    skills = skills.map { item ->
                        if (item.id != skill.id) item else item.copy(status = nextStatus(item.status))
                    }
                },
                onSave = {
                    viewModel.toggleSavedCourse(
                        SavedCourse(
                            id = skill.id,
                            title = skill.title,
                            subtitle = skill.subtitle,
                            videoUrl = skill.videoUrl,
                        ),
                    )
                },
                onOpenVideo = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(skill.videoUrl))
                    context.startActivity(intent)
                },
            )
        }

        item {
            TipBanner()
        }

        item {
            Button(
                onClick = onContinueLearning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Default.Star, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Continue Learning")
            }
        }
    }
}

@Composable
private fun TrackerTopBar(
    subtitle: String,
    dateLabel: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onCalendar: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Skill Tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text("$dateLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onCalendar) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar")
        }
    }
}

@Composable
private fun OverallProgressCard(
    completion: Float,
    completed: Int,
    total: Int,
    inProgress: Int,
    remaining: Int,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Overall Progress", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        progress = { completion },
                        strokeWidth = 10.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(completion * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("$completed of $total skills completed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Keep going! You're doing great 🚀", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { completion },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProgressStat(label = "Completed", value = completed.toString(), accent = Color(0xFF16A34A), icon = Icons.Default.CheckCircle)
                ProgressDivider()
                ProgressStat(label = "In Progress", value = inProgress.toString(), accent = Color(0xFF2563EB), icon = Icons.Default.Remove)
                ProgressDivider()
                ProgressStat(label = "Remaining", value = remaining.toString(), accent = Color(0xFFF59E0B), icon = Icons.Default.RadioButtonUnchecked)
            }
        }
    }
}

@Composable
private fun ProgressStat(label: String, value: String, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProgressDivider() {
    Box(
        modifier = Modifier
            .height(42.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun SkillRow(
    skill: SkillItem,
    isSaved: Boolean,
    onToggleStatus: () -> Unit,
    onSave: () -> Unit,
    onOpenVideo: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(skill.accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = skill.accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(skill.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(skill.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                StatusChip(status = skill.status)
            }
            IconButton(onClick = onToggleStatus) {
                val icon = when (skill.status) {
                    SkillStatus.Completed -> Icons.Default.CheckCircle
                    SkillStatus.InProgress -> Icons.Default.Remove
                    SkillStatus.NotStarted -> Icons.Default.RadioButtonUnchecked
                }
                val tint = when (skill.status) {
                    SkillStatus.Completed -> Color(0xFF16A34A)
                    SkillStatus.InProgress -> Color(0xFF2563EB)
                    SkillStatus.NotStarted -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Icon(icon, contentDescription = "Toggle status", tint = tint)
            }
            IconButton(onClick = onSave) {
                val icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder
                val tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                Icon(icon, contentDescription = "Save course", tint = tint)
            }
            IconButton(onClick = onOpenVideo) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Open course", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatusChip(status: SkillStatus) {
    val (label, color) = when (status) {
        SkillStatus.Completed -> "Completed" to Color(0xFF16A34A)
        SkillStatus.InProgress -> "In Progress" to Color(0xFF2563EB)
        SkillStatus.NotStarted -> "Not Started" to MaterialTheme.colorScheme.outline
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun TipBanner() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7F5)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD6F1EE)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Complete skills to increase your progress", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Small steps every day lead to big results!", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2F4F4A))
            }
        }
    }
}

private fun nextStatus(current: SkillStatus): SkillStatus = when (current) {
    SkillStatus.Completed -> SkillStatus.InProgress
    SkillStatus.InProgress -> SkillStatus.NotStarted
    SkillStatus.NotStarted -> SkillStatus.Completed
}
