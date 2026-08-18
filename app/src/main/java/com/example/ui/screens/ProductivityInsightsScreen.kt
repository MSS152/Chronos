package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.ProductivityStats
import com.example.ui.theme.BentoAmber
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoGreen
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
import com.example.ui.viewmodel.ScreenTimeViewModel
import com.example.ui.viewmodel.TodoViewModel

@Composable
fun ProductivityInsightsScreen(
    screenTimeViewModel: ScreenTimeViewModel,
    todoViewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val allApps by screenTimeViewModel.appsList.collectAsStateWithLifecycle()
    val allTasks by todoViewModel.tasksList.collectAsStateWithLifecycle()

    val totalUsedMinutes = allApps.sumOf { it.usedTimeMinutes }
    val totalLimitMinutes = allApps.sumOf { it.timeLimitMinutes }
    val hiddenAppsCount = allApps.count { it.isHidden }
    val visibleAppsCount = allApps.count { !it.isHidden }

    val completedTasks = allTasks.count { it.isCompleted }
    val totalTasks = allTasks.size

    val stats = ProductivityStats(
        totalTasks = totalTasks,
        completedTasks = completedTasks,
        totalLimitMinutes = totalLimitMinutes,
        totalUsedMinutes = totalUsedMinutes,
        hiddenAppsCount = hiddenAppsCount,
        activeAppsCount = visibleAppsCount
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("insights_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Hero Focus Score Tile
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_score_card"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = BentoHeroLavender),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(BentoHeroGlow.copy(alpha = 0.6f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAILY FOCUS INDEX",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = BentoHeroNavy,
                                letterSpacing = 0.8.sp
                            )
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = BentoHeroNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "${stats.productivityScore}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            fontSize = 46.sp,
                            color = BentoHeroNavy
                        )
                        Text(
                            text = "DISCIPLINE SCORE / 100",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoHeroNavyMuted,
                            letterSpacing = 0.8.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = when {
                                stats.productivityScore >= 80 -> "Exceptional Discipline! 30m screen limits enforced & high task completion."
                                stats.productivityScore >= 50 -> "Balanced Focus: Keep distracting apps limited and complete remaining tasks."
                                else -> "Needs Attention: Adjust screen thresholds and complete daily priority goals."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = BentoHeroNavyMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // Two-Column Asymmetrical Bento Stat Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tile A: Time Saved
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoSurfaceLight),
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "TIME SAVED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                        Column {
                            Text(
                                text = "${stats.screenTimeSavedMinutes}m",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = BentoGreen
                            )
                            Text(
                                text = "under daily cap",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Tile B: Hidden Shield Count
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = if (hiddenAppsCount > 0) BentoRed else BentoSurfaceLight),
                    border = BorderStroke(1.dp, if (hiddenAppsCount > 0) BentoRed else BentoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "OVERUSED APPS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = if (hiddenAppsCount > 0) BentoRedContainer else BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                        Column {
                            Text(
                                text = String.format("%02d", hiddenAppsCount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = if (hiddenAppsCount > 0) Color.White else BentoTextPrimary
                            )
                            Text(
                                text = "limit reached",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hiddenAppsCount > 0) BentoRedContainer else BentoTextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Screen Time Budget Breakdown Tile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = BentoHeroNavyMuted, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SCREEN TIME BUDGET",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total App Usage", style = MaterialTheme.typography.bodyMedium, color = BentoTextPrimary)
                        Text("${totalUsedMinutes}m / ${totalLimitMinutes}m", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val usageRatio = if (totalLimitMinutes > 0) (totalUsedMinutes.toFloat() / totalLimitMinutes).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { usageRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (usageRatio > 0.8f) BentoAmber else BentoHeroNavyMuted,
                        trackColor = BentoBorder
                    )
                }
            }
        }

        // To-Do Completion Tile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BentoGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = "TASK COMPLETION RATE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Accomplished Goals", style = MaterialTheme.typography.bodyMedium, color = BentoTextPrimary)
                        Text(
                            text = "${(stats.taskCompletionRate * 100).toInt()}% ($completedTasks of $totalTasks)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { stats.taskCompletionRate },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = BentoGreen,
                        trackColor = BentoBorder
                    )
                }
            }
        }

        // Digital Wellbeing Rules & Tips Tile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurfaceLight),
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = BentoAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = "BENTO SHIELD RULES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• 30-Minute Threshold: Apps automatically lock and hide when their 30-minute limit is reached.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Unhiding Flow: Select any locked app, raise its threshold (e.g. 45m or 60m), and it will immediately unhide and reappear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Daily Reset: Usage counters reset each midnight, automatically restoring all apps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                }
            }
        }
    }
}
