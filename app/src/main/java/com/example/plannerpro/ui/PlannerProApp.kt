package com.example.plannerpro.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.plannerpro.data.mock.CareerRecommendation
import com.example.plannerpro.data.mock.RoadmapStep
import com.example.plannerpro.data.mock.UserProfile
import com.example.plannerpro.domain.GeminiChatService
import com.example.plannerpro.domain.MockRecommendationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Route(val value: String) {
    Splash("splash"),
    Tracker("tracker"),
    Saved("saved"),
    Chat("chat"),
    Recommendations("recommendations"),
    Profile("profile"),
}

private data class BottomDestination(
    val route: Route,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun PlannerProApp(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    viewModel: PlannerViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val bottomDestinations = listOf(
        BottomDestination(Route.Tracker, "Tracker", Icons.Default.CheckCircle),
        BottomDestination(Route.Saved, "Saved", Icons.Default.BookmarkBorder),
        BottomDestination(Route.Chat, "AI Coach", Icons.Default.Psychology),
        BottomDestination(Route.Profile, "Profile", Icons.Default.Person),
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = destination?.route in listOf(
        Route.Tracker.value,
        Route.Saved.value,
        Route.Chat.value,
        Route.Profile.value,
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AnimatedVisibility(visible = showBottomBar) {
                NavigationBar(
                    tonalElevation = 3.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                ) {
                    bottomDestinations.forEach { item ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { it.route == item.route.value } == true,
                            onClick = {
                                navController.navigate(item.route.value) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash.value,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            composable(Route.Splash.value) {
                SplashScreen {
                    navController.navigate(Route.Tracker.value) {
                        popUpTo(Route.Splash.value) { inclusive = true }
                    }
                }
            }
            composable(Route.Tracker.value) {
                SkillTrackerScreen(
                    viewModel = viewModel,
                    showBack = false,
                    onBack = {},
                    onContinueLearning = { navController.navigate(Route.Recommendations.value) },
                )
            }
            composable(Route.Saved.value) {
                SavedScreen(
                    viewModel = viewModel,
                    onOpenRecommendation = { navController.navigate(Route.Recommendations.value) },
                    onOpenChat = { navController.navigate(Route.Chat.value) },
                    onOpenProfile = { navController.navigate(Route.Profile.value) },
                )
            }
            composable(Route.Chat.value) {
                CareerChatScreen(
                    viewModel = viewModel,
                    onOpenProfile = { navController.navigate(Route.Profile.value) },
                )
            }
            composable(Route.Recommendations.value) {
                RecommendationScreen(
                    recommendation = viewModel.recommendation,
                    profile = viewModel.profile,
                    onEditProfile = { navController.navigate(Route.Profile.value) },
                )
            }
            composable(Route.Profile.value) {
                ProfileScreen(
                    viewModel = viewModel,
                    darkTheme = darkTheme,
                    onDarkThemeChange = onDarkThemeChange,
                    onGenerate = { navController.navigate(Route.Recommendations.value) },
                    onNavigateToAbout = { navController.navigate(Route.Recommendations.value) },
                    onOpenSaved = { navController.navigate(Route.Saved.value) },
                    onOpenTracker = { navController.navigate(Route.Tracker.value) },
                )
            }
        }
    }
}

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1600)
        onDone()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "PlannerPro logo",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(46.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("PlannerPro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Career guidance that feels personal",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(
    viewModel: PlannerViewModel,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenTracker: () -> Unit,
) {
    val profile = viewModel.profile
    val defaultName = "Balaji"
    val defaultDegree = "B.Tech Computer Science"
    val defaultYear = "2nd Year"
    val defaultEmail = "balaji@example.com"

    var editOpen by remember { mutableStateOf(false) }
    var degreeInput by rememberSaveable { mutableStateOf(defaultDegree) }
    var yearInput by rememberSaveable { mutableStateOf(defaultYear) }
    var emailInput by rememberSaveable { mutableStateOf(defaultEmail) }
    var nameInput by rememberSaveable { mutableStateOf(profile.name) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Settings", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Manage your profile and preferences",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ProfileHeaderCard(
                    name = if (profile.name.isBlank()) defaultName else profile.name,
                    tag = "Student",
                    degree = if (degreeInput.isBlank()) defaultDegree else degreeInput,
                    year = if (yearInput.isBlank()) defaultYear else yearInput,
                    email = if (emailInput.isBlank()) defaultEmail else emailInput,
                    onEdit = { editOpen = true },
                )
            }

            item {
                SectionTitle("App Settings")
            }

            item {
                SettingsCard {
                    SettingsToggleItem(
                        icon = Icons.Default.DarkMode,
                        iconBackground = Color(0xFFE7F5F3),
                        iconTint = Color(0xFF1BAA9B),
                        title = "Dark Mode",
                        subtitle = "Use dark theme across the app",
                        checked = darkTheme,
                        onCheckedChange = onDarkThemeChange,
                    )
                }
            }

            item {
                SectionTitle("Your Data")
            }

            item {
                SettingsCard {
                    SettingsItem(
                        icon = Icons.Default.Folder,
                        iconBackground = Color(0xFFE9F7F4),
                        iconTint = Color(0xFF1BAA9B),
                        title = "Saved Plans",
                        subtitle = "View your saved career roadmaps",
                        onClick = onOpenSaved,
                        trailingContent = {
                            TrailingPill(text = "4 Plans")
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Default.BarChart,
                        iconBackground = Color(0xFFEFF4FF),
                        iconTint = Color(0xFF4B7BE5),
                        title = "Progress Summary",
                        subtitle = "View your learning progress",
                        onClick = onOpenTracker,
                        trailingContent = {
                            TrailingPill(text = "60%")
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }

            item {
                SectionTitle("About")
            }

            item {
                SettingsCard {
                    SettingsItem(
                        icon = Icons.Default.Info,
                        iconBackground = Color(0xFFEAF7F5),
                        iconTint = Color(0xFF1BAA9B),
                        title = "About CareerGuide AI",
                        subtitle = "AI Career Guidance System for Students",
                        onClick = onNavigateToAbout,
                    )
                    SettingsDivider()
                    SettingsItem(
                        icon = Icons.Default.CheckCircle,
                        iconBackground = Color(0xFFF1F3FF),
                        iconTint = Color(0xFF6A79FF),
                        title = "Version",
                        subtitle = "Current version of the app",
                        trailingContent = {
                            Text("v1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                    )
                }
            }

        }
    }

    if (editOpen) {
        AlertDialog(
            onDismissRequest = { editOpen = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Name") },
                        placeholder = { Text(defaultName) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = degreeInput,
                        onValueChange = { degreeInput = it },
                        label = { Text("Degree") },
                        placeholder = { Text(defaultDegree) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { yearInput = it },
                        label = { Text("Year") },
                        placeholder = { Text(defaultYear) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email") },
                        placeholder = { Text(defaultEmail) },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateName(nameInput)
                        editOpen = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editOpen = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ProfileHeaderCard(
    name: String,
    tag: String,
    degree: String,
    year: String,
    email: String,
    onEdit: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEdit() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFDFF5F2), Color(0xFFBFECE6)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF1BAA9B),
                        modifier = Modifier.size(34.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    AssistChip(
                        onClick = {},
                        label = { Text(tag) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFE7F5F3)),
                    )
                }
                ProfileMetaRow(icon = Icons.Default.School, text = degree)
                ProfileMetaRow(icon = Icons.Default.CalendarToday, text = year)
                ProfileMetaRow(icon = Icons.Default.Email, text = email)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProfileMetaRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingContent: @Composable RowScope.() -> Unit = {
        Icon(
            Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    },
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsIcon(icon = icon, background = iconBackground, tint = iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = trailingContent)
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsIcon(icon = icon, background = iconBackground, tint = iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF1BAA9B)),
        )
    }
}

@Composable
private fun SettingsIcon(icon: ImageVector, background: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun TrailingPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestChips(
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { item ->
            FilterChip(
                selected = selected.contains(item),
                onClick = { onToggle(item) },
                label = { Text(item) },
            )
        }
    }
}

@Composable
private fun RatingBar(
    rating: Int,
    onRate: (Int) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..5).forEach { index ->
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rate $index stars",
                tint = if (index <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onRate(index) },
            )
        }
    }
}

@Composable
private fun RecommendationScreen(
    recommendation: CareerRecommendation?,
    profile: UserProfile,
    onEditProfile: () -> Unit,
) {
    val context = LocalContext.current
    val previewProfile = if (
        profile.educationLevel.isBlank() ||
        profile.interests.isEmpty() ||
        profile.careerGoal.isBlank()
    ) {
        UserProfile(
            name = "Aarav",
            educationLevel = "Undergraduate",
            interests = setOf("AI & Data", "Android"),
            careerGoal = "Job-ready in 6 months",
            skillLevel = 3,
            studyDateLabel = "15/05/2026",
            studyTimeLabel = "07:30 PM",
        )
    } else {
        profile
    }
    val displayRecommendation = recommendation ?: MockRecommendationEngine.recommend(previewProfile)
    val introName = previewProfile.name
    val intro = if (introName.isBlank()) "Here is your tailored plan" else "Hey $introName, here is your tailored plan"
    val showSampleNote = recommendation == null
    val shareText = buildString {
        appendLine("PlannerPro Career Path")
        appendLine(intro)
        appendLine()
        appendLine("Suggested careers: ${displayRecommendation.careers.joinToString()}")
        appendLine("Required skills: ${displayRecommendation.requiredSkills.joinToString()}")
        appendLine("Roadmap:")
        displayRecommendation.roadmap.forEach { appendLine("- ${it.title}: ${it.detail}") }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionCard(title = "Profile Snapshot", icon = Icons.Default.Person) {
                if (showSampleNote) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.size(8.dp))
                            Text(
                                "Showing sample recommendations. Update your profile for personalized results.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            if (previewProfile.name.isBlank()) "Student" else previewProfile.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            previewProfile.educationLevel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            previewProfile.careerGoal,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(onClick = onEditProfile) {
                        Text("Edit profile")
                    }
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    previewProfile.interests.forEach { interest ->
                        AssistChip(onClick = {}, label = { Text(interest) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Skill confidence: ${previewProfile.skillLevel}/5",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionCard(title = "Your Guidance Summary", icon = Icons.Outlined.AutoAwesome) {
                Text(intro, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(displayRecommendation.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            SectionCard(title = "Suggested Career Options", icon = Icons.Default.School) {
                displayRecommendation.careers.forEach { career ->
                    ActionRow(
                        icon = Icons.Default.CheckCircle,
                        title = career,
                        subtitle = "Good fit based on selected interests and goals",
                        actionLabel = "",
                        onClick = {},
                    )
                    if (career != displayRecommendation.careers.last()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }

        item {
            SectionCard(title = "Required Skills", icon = Icons.Default.Star) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    displayRecommendation.requiredSkills.forEach { skill ->
                        AssistChip(onClick = {}, label = { Text(skill) })
                    }
                }
            }
        }

        item {
            SectionCard(title = "Step-by-step Roadmap", icon = Icons.AutoMirrored.Filled.ArrowForwardIos) {
                displayRecommendation.roadmap.forEach { step ->
                    RoadmapStepItem(step)
                    if (step != displayRecommendation.roadmap.last()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }
        }

        item {
            SectionCard(title = "Actions", icon = Icons.AutoMirrored.Filled.Send) {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share via"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Share recommendation")
                }
            }
        }

        items(displayRecommendation.resources) { resource ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resource.url))
                        context.startActivity(intent)
                    },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.size(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(resource.title, style = MaterialTheme.typography.titleMedium)
                        Text(resource.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

private data class SavedPlan(
    val title: String,
    val savedAt: String,
    val progress: Float,
    val completedCount: Int,
    val totalCount: Int,
    val tags: List<String>,
    val icon: ImageVector,
    val accent: Color,
    val isFavorite: Boolean,
)

@Composable
private fun SavedScreen(
    viewModel: PlannerViewModel,
    onOpenRecommendation: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(0) }
    val filters = listOf("All Plans (4)", "In Progress (3)", "Completed (1)", "Favorites (2)")
    val savedPlans = listOf(
        SavedPlan(
            title = "Software Developer",
            savedAt = "Saved on 20 May 2024 · 10:30 AM",
            progress = 0.6f,
            completedCount = 3,
            totalCount = 5,
            tags = listOf("High Growth", "High Demand"),
            icon = Icons.Default.School,
            accent = Color(0xFF18A38C),
            isFavorite = true,
        ),
        SavedPlan(
            title = "Data Analyst",
            savedAt = "Saved on 18 May 2024 · 4:45 PM",
            progress = 0.4f,
            completedCount = 2,
            totalCount = 5,
            tags = listOf("High Growth", "In Demand"),
            icon = Icons.Default.EmojiObjects,
            accent = Color(0xFF5A60F2),
            isFavorite = false,
        ),
        SavedPlan(
            title = "Product Manager",
            savedAt = "Saved on 15 May 2024 · 11:20 AM",
            progress = 0.2f,
            completedCount = 1,
            totalCount = 5,
            tags = listOf("High Growth", "Leadership"),
            icon = Icons.Default.Person,
            accent = Color(0xFFF59E0B),
            isFavorite = false,
        ),
        SavedPlan(
            title = "Government Jobs",
            savedAt = "Saved on 10 May 2024 · 9:15 AM",
            progress = 1f,
            completedCount = 5,
            totalCount = 5,
            tags = listOf("Stable Career", "Job Security"),
            icon = Icons.Default.Public,
            accent = Color(0xFF1BAA9B),
            isFavorite = true,
        ),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Saved Plans", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Your saved career roadmaps and plans",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add plan", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (viewModel.savedCourses.isNotEmpty()) {
            item {
                Text("Saved Courses", style = MaterialTheme.typography.titleLarge)
            }
            items(viewModel.savedCourses, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onOpen = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(course.videoUrl))
                        context.startActivity(intent)
                    },
                )
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                filters.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedFilter == index,
                        onClick = { selectedFilter = index },
                        label = { Text(label) },
                    )
                }
            }
        }

        items(savedPlans) { plan ->
            SavedPlanCard(plan = plan, onClick = onOpenRecommendation)
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Save your favorite career plans", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "You can view, continue, or update them anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(onClick = onOpenChat) {
                        Text("Ask AI")
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: SavedCourse,
    onOpen: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(course.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(course.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SavedPlanCard(
    plan: SavedPlan,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(plan.accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(plan.icon, contentDescription = null, tint = plan.accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(plan.savedAt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        if (plan.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Favorite",
                        tint = if (plan.isFavorite) plan.accent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(6.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { plan.progress },
                modifier = Modifier.fillMaxWidth(),
                color = plan.accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${(plan.progress * 100).toInt()}% Completed",
                    style = MaterialTheme.typography.labelLarge,
                    color = plan.accent,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "${plan.completedCount} of ${plan.totalCount} skills completed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                plan.tags.forEach { tag ->
                    AssistChip(
                        onClick = {},
                        label = { Text(tag) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = plan.accent.copy(alpha = 0.12f),
                            labelColor = plan.accent,
                        ),
                        border = null,
                    )
                }
            }
        }
    }
}

private data class ChatMessage(
    val id: Int,
    val text: String,
    val isUser: Boolean,
    val timeLabel: String,
)

@Composable
private fun CareerChatScreen(
    viewModel: PlannerViewModel,
    onOpenProfile: () -> Unit,
) {
    val profile = viewModel.profile
    val scope = rememberCoroutineScope()
    val messages = remember {
        mutableStateListOf(
            ChatMessage(1, "Hi! I built your plan based on your interests. Ask me anything.", false, "Now"),
            ChatMessage(2, "Can you shorten my roadmap into 4 weeks?", true, "Now"),
            ChatMessage(3, "Sure! I’ll compress your roadmap into weekly milestones and key skills.", false, "Now"),
        )
    }
    var nextId by remember { mutableStateOf(4) }
    var input by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    val suggestions = listOf(
        "Show me top careers",
        "Give a 4-week roadmap",
        "Skills I should focus",
        "Interview prep plan",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Career Coach", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Using ${profile.educationLevel.ifBlank { "your" }} profile data",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = onOpenProfile) {
                    Text("Update")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                ChatBubble(message = message)
            }
            if (isSending) {
                item {
                    TypingIndicator()
                }
            }
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            suggestions.forEach { chip ->
                AssistChip(
                    onClick = {
                        input = chip
                        sendChatMessage(
                            input = input,
                            profile = profile,
                            messages = messages,
                            nextId = { id -> nextId = id },
                            isSending = { isSending = it },
                            scope = scope,
                        )
                        input = ""
                    },
                    label = { Text(chip) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Ask about your roadmap...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    sendChatMessage(
                        input = input,
                        profile = profile,
                        messages = messages,
                        nextId = { id -> nextId = id },
                        isSending = { isSending = it },
                        scope = scope,
                    )
                    input = ""
                },
                enabled = input.isNotBlank() && !isSending,
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val textColor = if (message.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Card(
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(message.text, color = textColor)
                Spacer(Modifier.height(4.dp))
                Text(
                    message.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(600, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
    )
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(600, delayMillis = 150, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
    )
    val alpha3 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(600, delayMillis = 300, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
    )

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha1)),
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha2)),
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha3)),
                )
                Text(
                    "AI is typing",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun sendChatMessage(
    input: String,
    profile: UserProfile,
    messages: MutableList<ChatMessage>,
    nextId: (Int) -> Unit,
    isSending: (Boolean) -> Unit,
    scope: CoroutineScope,
) {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return
    val currentId = (messages.maxOfOrNull { it.id } ?: 0) + 1
    messages.add(ChatMessage(currentId, trimmed, true, "Now"))
    isSending(true)
    scope.launch {
        val response = try {
            GeminiChatService.sendMessage(profile, trimmed).ifBlank {
                delay(900)
                buildAiResponse(trimmed, profile)
            }
        } catch (_: Exception) {
            delay(1300)
            buildAiResponse(trimmed, profile)
        }
        messages.add(ChatMessage(currentId + 1, response, false, "Now"))
        nextId(currentId + 2)
        isSending(false)
    }
}

private fun buildAiResponse(input: String, profile: UserProfile): String {
    val interests = if (profile.interests.isEmpty()) "your interests" else profile.interests.joinToString()
    return when {
        input.contains("roadmap", ignoreCase = true) ->
            "Based on $interests, focus on 3 weekly milestones: fundamentals, project build, and review + interview prep."
        input.contains("career", ignoreCase = true) ->
            "Top picks for $interests: Data Analyst, Android Developer, and Product Analyst. Want a deeper breakdown?"
        input.contains("skill", ignoreCase = true) ->
            "Prioritize Kotlin/Java, problem solving, and project delivery. Add one portfolio project this week."
        input.contains("interview", ignoreCase = true) ->
            "Spend 30 minutes daily on DSA basics + 1 mock interview per week. I can schedule a plan if you want."
        else ->
            "I can help you refine your roadmap, prep for interviews, or choose a career path. What would you like to do?"
    }
}

@Composable
private fun MiniStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RoadmapStepItem(step: RoadmapStep) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(step.title, style = MaterialTheme.typography.titleMedium)
            Text("${(step.completion * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(step.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { step.completion }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(title = "About PlannerPro", icon = Icons.Default.Info) {
            Text(
                "A UI-first college project that gives personalized career direction using mock AI recommendations.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SectionCard(title = "Demo Highlights", icon = Icons.Default.EmojiObjects) {
            Text("- Splash with LaunchedEffect")
            Text("- Spinner-like dropdowns, custom rating bar, progress indicators")
            Text("- Date picker and time picker")
            Text("- Intent-based sharing and learning links")
            Text("- Structured card-based Material UI")
        }
        SectionCard(title = "Current Scope", icon = Icons.Default.CheckCircle) {
            Text("Backend and real AI integration are intentionally deferred for later iterations.")
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.size(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            content()
        }
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (actionLabel.isNotBlank()) {
            Text(actionLabel, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        } else {
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
