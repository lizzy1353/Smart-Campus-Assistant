package com.elizabeth.smartcampusassistant.ui.homescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.elizabeth.smartcampusassistant.navigation.Routes
import com.elizabeth.smartcampusassistant.ui.theme.SmartCampusAssistantTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    HomeContent(
        onFeatureClick = { route -> navController.navigate(route) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    onFeatureClick: (String) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val features = listOf(
        HomeFeature("Timetable", Icons.Default.Schedule, "Daily classes & labs", MaterialTheme.colorScheme.primary, Routes.TIMETABLE),
        HomeFeature("Assignments", Icons.Default.Assignment, "Deadlines & tasks", MaterialTheme.colorScheme.secondary, Routes.ASSIGNMENTS),
        HomeFeature("AI Tutor", Icons.Default.AutoAwesome, "Instant academic help", MaterialTheme.colorScheme.tertiary, Routes.AI_HELPER),
        HomeFeature("Student Hub", Icons.AutoMirrored.Filled.Chat, "Campus community", Color(0xFFE91E63), Routes.STUDENT_HUB),
        HomeFeature("Directory", Icons.Default.People, "Connect with peers", Color(0xFF673AB7), Routes.VIEW_USERS)
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { 
                    Column {
                        Text("Smart Campus", fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                        Text("Welcome back, Student", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    }
                },
                actions = {
                    IconButton(onClick = { onFeatureClick(Routes.NOTIFICATIONS) }) {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(Icons.Default.NotificationsActive, null) 
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { onFeatureClick(Routes.PROFILE) }) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.padding(6.dp))
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    scrolledContainerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f)),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Academic Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("You're doing great! 85% of tasks completed this week.", 
                                style = MaterialTheme.typography.bodySmall, 
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { 0.85f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Main Services", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = {}) { Text("See All") }
                }
            }

            items(features) { feature ->
                Surface(
                    onClick = { onFeatureClick(feature.route) },
                    modifier = Modifier.height(160.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(20.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = feature.color.copy(alpha = 0.12f)
                        ) {
                            Icon(feature.icon, null, Modifier.padding(12.dp), tint = feature.color)
                        }
                        Column {
                            Text(feature.title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, letterSpacing = (-0.5).sp)
                            Text(feature.desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

data class HomeFeature(val title: String, val icon: ImageVector, val desc: String, val color: Color, val route: String)

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SmartCampusAssistantTheme { HomeContent(onFeatureClick = {}) }
}
