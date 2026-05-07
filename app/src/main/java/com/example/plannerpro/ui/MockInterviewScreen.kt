package com.example.plannerpro.ui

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class RoleCard(
    val title: String,
    val tag: String,
    val icon: ImageVector,
    val accent: Color,
)

private data class StatItem(
    val value: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
)

private data class RecommendedInterview(
    val title: String,
    val subtitle: String,
    val duration: String,
    val level: String,
    val popularity: String,
    val icon: ImageVector,
    val accent: Color,
)


@Composable
fun MockInterviewScreen(
    onBack: () -> Unit,
    onStartInterview: () -> Unit,
) {
    val roles = listOf(
        RoleCard("Software\nDeveloper", "Most Popular", Icons.Default.Code, Color(0xFF1BAA9B)),
        RoleCard("Data\nAnalyst", "Popular", Icons.Default.BarChart, Color(0xFF4F7BFF)),
        RoleCard("UI/UX\nDesigner", "Popular", Icons.Default.Workspaces, Color(0xFF9C7BFF)),
        RoleCard("Product\nManager", "New", Icons.Default.Work, Color(0xFFF1A340)),
        RoleCard("Government\nJobs", "Trending", Icons.Default.AccountBalance, Color(0xFF51B37F)),
    )

    val stats = listOf(
        StatItem("12", "Interviews\nTaken", Icons.Default.Analytics, Color(0xFF4F7BFF)),
        StatItem("8.5/10", "Average\nScore", Icons.Default.Star, Color(0xFF2E9FE3)),
        StatItem("78%", "Success\nRate", Icons.Default.Psychology, Color(0xFF9C7BFF)),
        StatItem("5", "Best\nScore", Icons.Default.School, Color(0xFFF1A340)),
    )

    val recommended = listOf(
        RecommendedInterview(
            "Java Developer Interview",
            "Test your Core Java and OOPs concepts",
            "30-40 min",
            "Intermediate",
            "12.4K taken",
            Icons.Default.Code,
            Color(0xFF1BAA9B),
        ),
        RecommendedInterview(
            "Data Structures Interview",
            "Arrays, Linked Lists, Trees, Graphs & more",
            "45-60 min",
            "Advanced",
            "8.7K taken",
            Icons.Default.Analytics,
            Color(0xFF4F7BFF),
        ),
        RecommendedInterview(
            "System Design Interview",
            "High level design & architecture questions",
            "60-90 min",
            "Expert",
            "3.2K taken",
            Icons.Default.Psychology,
            Color(0xFF9C7BFF),
        ),
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                TopBar(onBack = onBack)
            }

            item {
                HeroCard(onStartInterview = onStartInterview)
            }

            item {
                SectionHeader(
                    title = "Choose a Role",
                    action = "View All",
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                ) {
                    items(roles) { role ->
                        RoleCardItem(role, selected = role.title.startsWith("Software"))
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Your Interview Stats",
                    action = "View History",
                )
            }

            item {
                StatsCard(stats)
            }

            item {
                Text(
                    text = "Recommended for You",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            items(recommended) { interview ->
                RecommendedCard(interview)
            }

            item {
                TipCard()
            }
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Mock Interview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Practice interviews and boost your confidence",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar")
        }
    }
}

@Composable
private fun HeroCard(onStartInterview: () -> Unit) {
    val gradient = Brush.linearGradient(
        listOf(
            Color(0xFFE8F7F5),
            Color(0xFFF6FAFB),
        ),
    )
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .background(gradient, RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFFE2F0EE), RoundedCornerShape(20.dp)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDEF3F0)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Mic,
                    contentDescription = null,
                    tint = Color(0xFF1BAA9B),
                    modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Ready to practice?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Choose a role and start your\nAI-powered mock interview.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onStartInterview,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Start Interview")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                action,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun RoleCardItem(role: RoleCard, selected: Boolean) {
    val borderColor = if (selected) role.accent else Color.Transparent
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .width(120.dp)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(role.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(role.icon, contentDescription = null, tint = role.accent)
            }
            Text(role.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(role.tag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatsCard(stats: List<StatItem>) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stats.forEachIndexed { index, stat ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(stat.accent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(stat.icon, contentDescription = null, tint = stat.accent, modifier = Modifier.size(18.dp))
                    }
                    Text(stat.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(stat.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                if (index != stats.lastIndex) {
                    Divider(
                        modifier = Modifier
                            .height(52.dp)
                            .width(1.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendedCard(item: RecommendedInterview) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(item.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(item.icon, contentDescription = null, tint = item.accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetaPill(item.duration)
                    MetaPill(item.level)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Save")
                }
                Button(
                    onClick = {},
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Text("Start")
                }
                Text(
                    item.popularity,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TipCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F7F5)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD5F0ED)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF1BAA9B), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "Tip: Take regular mock interviews to track your progress and improve.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1F3B36),
            )
        }
    }
}

