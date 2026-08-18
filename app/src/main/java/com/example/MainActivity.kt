package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import android.content.Intent
import com.example.service.AppBlockerService
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.data.local.AppDatabase
import com.example.data.repository.AppManagerRepository
import com.example.data.repository.TodoRepository
import com.example.ui.screens.ProductivityInsightsScreen
import com.example.ui.screens.ScreenTimeScreen
import com.example.ui.screens.TodoScreen
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoHeroLavender
import com.example.ui.theme.BentoHeroNavy
import com.example.ui.theme.BentoHeroNavyMuted
import com.example.ui.theme.BentoSurfaceLight
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScreenTimeViewModel
import com.example.ui.viewmodel.TodoViewModel
import com.example.util.TaskNotificationManager

enum class MainNavDestination(val label: String, val icon: ImageVector, val tag: String) {
    SCREEN_TIME("Bento", Icons.Default.GridView, "nav_screen_time"),
    TODO_LIST("Tasks", Icons.Default.TaskAlt, "nav_todo_list"),
    INSIGHTS("Insights", Icons.Default.Insights, "nav_insights")
}

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getInstance(applicationContext) }
    private val appManagerRepository by lazy { AppManagerRepository(applicationContext, database) }
    private val todoRepository by lazy { TodoRepository(database) }

    private val screenTimeViewModel: ScreenTimeViewModel by viewModels {
        ScreenTimeViewModel.Factory(appManagerRepository)
    }

    private val todoViewModel: TodoViewModel by viewModels {
        TodoViewModel.Factory(todoRepository)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Notification Channels and schedule 9:00 PM daily check
        TaskNotificationManager.createNotificationChannel(this)
        TaskNotificationManager.scheduleEndOfDayCheck(this)

        setContent {
            LaunchedEffect(Unit) {
                screenTimeViewModel.checkUsagePermission()
            }
            
            val screenTimeState by screenTimeViewModel.uiState.collectAsStateWithLifecycle()
            
            LaunchedEffect(screenTimeState.hasUsagePermission, screenTimeState.hasOverlayPermission) {
                if (screenTimeState.hasUsagePermission && screenTimeState.hasOverlayPermission) {
                    ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, AppBlockerService::class.java))
                }
            }

            val systemTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemTheme) }
            var profilePicUri by remember { mutableStateOf<Uri?>(null) }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }
                var currentDestination by remember { mutableStateOf(MainNavDestination.SCREEN_TIME) }

                // Request POST_NOTIFICATIONS runtime permission on Android 13+
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = { /* handled */ }
                )

                val pickMedia = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia(),
                    onResult = { uri -> if (uri != null) profilePicUri = uri }
                )

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                val screenTimeUiState by screenTimeViewModel.uiState.collectAsStateWithLifecycle()
                val todoUiState by todoViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(screenTimeUiState.userMessage) {
                    screenTimeUiState.userMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        screenTimeViewModel.clearUserMessage()
                    }
                }

                LaunchedEffect(todoUiState.userMessage) {
                    todoUiState.userMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        todoViewModel.clearUserMessage()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = when (currentDestination) {
                                                MainNavDestination.SCREEN_TIME -> "Daily Limits • Screen Time"
                                                MainNavDestination.TODO_LIST -> "Daily Goals • Focus"
                                                MainNavDestination.INSIGHTS -> "Analytics • Balance"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Chronos",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            letterSpacing = (-0.5).sp
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Quick trigger test notification button
                                        IconButton(
                                            onClick = {
                                                todoViewModel.triggerIncompleteTasksAlert(context)
                                            },
                                            modifier = Modifier.testTag("topbar_reminder_test_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.NotificationsActive,
                                                contentDescription = "Test Incomplete Task Notification",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        // Bento User Avatar Circle
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .clickable {
                                                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (profilePicUri != null) {
                                                AsyncImage(
                                                    model = profilePicUri,
                                                    contentDescription = "Profile Picture",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Text(
                                                    text = "MS",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            windowInsets = WindowInsets.statusBars
                        )
                    },
                    bottomBar = {
                        Surface(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            NavigationBar(
                                modifier = Modifier.testTag("main_bottom_nav"),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                tonalElevation = 0.dp
                            ) {
                                MainNavDestination.entries.forEach { destination ->
                                    val isSelected = currentDestination == destination
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentDestination = destination },
                                        icon = {
                                            Icon(
                                                imageVector = destination.icon,
                                                contentDescription = destination.label,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destination.label,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(destination.tag)
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { isDarkTheme = !isDarkTheme },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme"
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(
                            targetState = currentDestination,
                            label = "nav_crossfade"
                        ) { destination ->
                            when (destination) {
                                MainNavDestination.SCREEN_TIME -> {
                                    ScreenTimeScreen(viewModel = screenTimeViewModel)
                                }
                                MainNavDestination.TODO_LIST -> {
                                    TodoScreen(viewModel = todoViewModel)
                                }
                                MainNavDestination.INSIGHTS -> {
                                    ProductivityInsightsScreen(
                                        screenTimeViewModel = screenTimeViewModel,
                                        todoViewModel = todoViewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
