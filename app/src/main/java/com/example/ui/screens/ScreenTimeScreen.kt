package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppCategory
import com.example.model.AppLimitItem
import com.example.ui.components.AddAppDialog
import com.example.ui.components.AppLimitCard
import com.example.ui.components.LiveSimulationBottomSheet
import com.example.ui.components.ThresholdDialog
import com.example.ui.theme.BentoAmber
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoBorderStrong
import com.example.ui.theme.BentoHeroGlow
import com.example.ui.theme.BentoHeroLavender
import com.example.ui.theme.BentoHeroNavy
import com.example.ui.theme.BentoHeroNavyMuted
import com.example.ui.theme.BentoRed
import com.example.ui.theme.BentoRedContainer
import com.example.ui.theme.BentoRedDark
import com.example.ui.theme.BentoSurfaceLight
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.viewmodel.AppViewTab
import com.example.ui.viewmodel.ScreenTimeViewModel

@Composable
fun ScreenTimeScreen(
    viewModel: ScreenTimeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allApps by viewModel.appsList.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()

    val totalUsedMinutes = allApps.sumOf { it.usedTimeMinutes }
    val totalLimitMinutes = allApps.sumOf { it.timeLimitMinutes }
    val hiddenAppsCount = allApps.count { it.isHidden }
    val visibleAppsCount = allApps.count { !it.isHidden }

    var showUsageStatsBanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("screen_time_screen"),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Asymmetric Bento Grid Hero Row
        item {
            BentoHeroGridSection(
                totalUsedMinutes = totalUsedMinutes,
                totalLimitMinutes = totalLimitMinutes,
                hiddenCount = hiddenAppsCount,
                visibleCount = visibleAppsCount,
                onResetAll = { viewModel.resetAllAppsUsage() },
                onSelectHiddenVault = { viewModel.selectTab(AppViewTab.HIDDEN_VAULT) }
            )
        }

        // Live Usage Permission Banner (if not granted)
        if (!uiState.hasUsagePermission || !uiState.hasOverlayPermission) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = BentoSurfaceLight,
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showUsageStatsBanner = !showUsageStatsBanner }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = BentoHeroNavyMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chronos App Blocker",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )
                            }
                            Icon(
                                imageVector = if (showUsageStatsBanner) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = BentoHeroNavyMuted
                            )
                        }
                        AnimatedVisibility(visible = showUsageStatsBanner) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                            ) {
                                if (!uiState.hasUsagePermission) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sync real-time device screen time.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoTextSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.requestUsagePermission() },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BentoBorderStrong),
                                        ) {
                                            Text("Enable", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                                        }
                                    }
                                }
                                if (!uiState.hasOverlayPermission) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Draw over apps to block access.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoTextSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.requestOverlayPermission() },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BentoBorderStrong),
                                        ) {
                                            Text("Enable", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bento Segmented Control: Active vs Hidden Vault vs All
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = BentoSurfaceLight,
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppViewTab.entries.forEach { tab ->
                        val isSelected = uiState.selectedTab == tab
                        val tabTitle = when (tab) {
                            AppViewTab.VISIBLE_APPS -> "Active ($visibleAppsCount)"
                            AppViewTab.HIDDEN_VAULT -> "Overused ($hiddenAppsCount)"
                            AppViewTab.ALL_APPS -> "All (${allApps.size})"
                        }
                        val tabIcon = when (tab) {
                            AppViewTab.VISIBLE_APPS -> Icons.Default.Visibility
                            AppViewTab.HIDDEN_VAULT -> Icons.Default.VisibilityOff
                            AppViewTab.ALL_APPS -> Icons.Default.Apps
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("tab_${tab.name}"),
                            color = if (isSelected) BentoHeroLavender else Color.Transparent,
                            onClick = { viewModel.selectTab(tab) }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tabIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) BentoHeroNavy else BentoTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tabTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) BentoHeroNavy else BentoTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search & Category Filters Bento Container
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Bento Search Bar
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search restricted apps...", color = BentoTextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = BentoHeroNavyMuted)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = BentoTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BentoHeroNavyMuted,
                        unfocusedBorderColor = BentoBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_search_field")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Categories Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AppCategory.entries) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = {
                                Text(
                                    text = cat.displayName.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoHeroLavender,
                                selectedLabelColor = BentoHeroNavy,
                                containerColor = BentoSurfaceLight,
                                labelColor = BentoTextSecondary
                            ),
                            border = BorderStroke(1.dp, if (uiState.selectedCategory == cat) BentoHeroNavyMuted else BentoBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("category_chip_${cat.name}")
                        )
                    }
                }
            }
        }

        // Quick Actions Bento Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.scanDeviceApps() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("scan_device_apps_btn")
                ) {
                    Icon(Icons.Default.Apps, contentDescription = null, tint = BentoHeroNavyMuted, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Scan Apps", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }

                OutlinedButton(
                    onClick = { viewModel.syncUsageStats() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_usage_stats_btn")
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, tint = BentoHeroNavyMuted, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync Live", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (uiState.selectedTab) {
                        AppViewTab.VISIBLE_APPS -> "APP RESTRICTIONS (${filteredApps.size})"
                        AppViewTab.HIDDEN_VAULT -> "OVERUSED APPS (${filteredApps.size})"
                        AppViewTab.ALL_APPS -> "ALL TRACKED APPS (${filteredApps.size})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = BentoTextSecondary,
                    fontSize = 11.sp
                )

                if (uiState.selectedTab == AppViewTab.HIDDEN_VAULT && filteredApps.isNotEmpty()) {
                    Text(
                        text = "Select app to change threshold & reveal",
                        style = MaterialTheme.typography.labelSmall,
                        color = BentoRed,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Empty State Bento Tile
        if (filteredApps.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = BentoSurfaceLight,
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = when (uiState.selectedTab) {
                                AppViewTab.VISIBLE_APPS -> Icons.Default.Visibility
                                AppViewTab.HIDDEN_VAULT -> Icons.Default.Lock
                                AppViewTab.ALL_APPS -> Icons.Default.Apps
                            },
                            contentDescription = null,
                            tint = BentoHeroNavyMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (uiState.selectedTab) {
                                AppViewTab.VISIBLE_APPS -> "No visible apps in this filter"
                                AppViewTab.HIDDEN_VAULT -> "No overused apps! All within 30m limit."
                                AppViewTab.ALL_APPS -> "No apps match search"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (uiState.selectedTab) {
                                AppViewTab.HIDDEN_VAULT -> "When an app exceeds its screen time threshold, it is automatically moved here."
                                else -> "Try adjusting your search or adding a custom app."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // App Cards List
        items(
            items = filteredApps,
            key = { it.packageName }
        ) { app ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                AppLimitCard(
                    app = app,
                    onEditThreshold = { viewModel.openThresholdDialog(it) },
                    onAddQuickTime = { pkg, mins -> viewModel.addQuickTime(pkg, mins) },
                    onStartSimulation = { viewModel.startLiveSimulation(it) },
                    onResetUsage = { viewModel.resetAppUsage(it) }
                )
            }
        }
    }

    // Threshold Modification Dialog
    uiState.editingApp?.let { app ->
        ThresholdDialog(
            app = app,
            onDismiss = { viewModel.dismissThresholdDialog() },
            onSaveThreshold = { pkg, newLimit -> viewModel.updateAppThreshold(pkg, newLimit) },
            onResetUsage = { pkg -> viewModel.resetAppUsage(pkg) }
        )
    }

    // Add App Dialog
    if (uiState.isAddAppDialogOpen) {
        AddAppDialog(
            onDismiss = { viewModel.dismissAddAppDialog() },
            onAddApp = { name, cat, limit -> viewModel.addNewApp(name, cat, limit) }
        )
    }

    // Live Simulation Bottom Sheet
    if (uiState.isSimulatingActive && uiState.simulatingApp != null) {
        val activeApp = allApps.find { it.packageName == uiState.simulatingApp?.packageName } ?: uiState.simulatingApp!!
        LiveSimulationBottomSheet(
            app = activeApp,
            elapsedSeconds = uiState.simulationElapsedSeconds,
            onStopSimulation = { viewModel.stopLiveSimulation() },
            onOpenThresholdDialog = { viewModel.openThresholdDialog(it) },
            onAddFastMinutes = { mins -> viewModel.addQuickTime(activeApp.packageName, mins) }
        )
    }
}

@Composable
private fun BentoHeroGridSection(
    totalUsedMinutes: Int,
    totalLimitMinutes: Int,
    hiddenCount: Int,
    visibleCount: Int,
    onResetAll: () -> Unit,
    onSelectHiddenVault: () -> Unit
) {
    val usagePercentage = if (totalLimitMinutes > 0) {
        ((totalUsedMinutes.toFloat() / totalLimitMinutes) * 100).toInt()
    } else {
        0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tile 1: Daily Usage (Lavender Bento Tile - 62% width)
        Card(
            modifier = Modifier
                .weight(1.7f)
                .height(170.dp)
                .testTag("bento_daily_usage_tile"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = BentoHeroLavender),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = BentoHeroNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "DAILY USAGE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = BentoHeroNavy,
                                letterSpacing = 0.8.sp
                            )
                        }

                        IconButton(
                            onClick = onResetAll,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("reset_all_apps_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset day",
                                tint = BentoHeroNavy,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "${totalUsedMinutes / 60}h ${totalUsedMinutes % 60}m",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = BentoHeroNavy,
                            fontSize = 30.sp
                        )
                        Text(
                            text = "$usagePercentage% of ${totalLimitMinutes / 60}h goal used",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = BentoHeroNavyMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }

        // Tile 2: Apps Overused Punch Tile (Crimson Bento Tile - 38% width)
        Card(
            modifier = Modifier
                .weight(1f)
                .height(170.dp)
                .clickable { onSelectHiddenVault() }
                .testTag("bento_apps_hidden_tile"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = BentoRed),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Circle Block Icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BentoRedContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Overused apps",
                        tint = BentoRedDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%02d", hiddenCount),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontSize = 28.sp
                    )
                    Text(
                        text = "APPS\nHIDDEN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoRedContainer,
                        letterSpacing = 0.8.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 12.sp,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}
