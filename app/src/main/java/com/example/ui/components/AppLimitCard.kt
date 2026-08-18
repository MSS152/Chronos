package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLimitItem
import com.example.ui.theme.BentoAmber
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoBorderStrong
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoHeroLavender
import com.example.ui.theme.BentoHeroNavy
import com.example.ui.theme.BentoHeroNavyMuted
import com.example.ui.theme.BentoRed
import com.example.ui.theme.BentoRedContainer
import com.example.ui.theme.BentoRedDark
import com.example.ui.theme.BentoSurfaceLight

@Composable
fun AppLimitCard(
    app: AppLimitItem,
    onEditThreshold: (AppLimitItem) -> Unit,
    onAddQuickTime: (packageName: String, minutes: Int) -> Unit,
    onStartSimulation: (AppLimitItem) -> Unit,
    onResetUsage: (packageName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isExceeded = app.isTimeExceeded
    val isWarning = app.isWarningThreshold && !isExceeded

    val cardBg = if (isExceeded) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surface
    }

    val cardBorderColor = if (isExceeded) {
        BentoRed.copy(alpha = 0.5f)
    } else if (isWarning) {
        BentoAmber.copy(alpha = 0.6f)
    } else {
        BentoBorder
    }

    val progressColor = if (isExceeded) {
        BentoRed
    } else if (isWarning) {
        BentoAmber
    } else {
        BentoHeroNavyMuted
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onEditThreshold(app) }
            .testTag("app_card_${app.packageName}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExceeded) 1.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Icon, App Name & Category, Status Pill, Edit Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(app = app, size = 44.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BentoSurfaceLight
                        ) {
                            Text(
                                text = app.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoHeroNavyMuted,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (isExceeded) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BentoRedContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = BentoRedDark,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "OVERUSED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = BentoRedDark,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BentoHeroLavender
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = BentoHeroNavy,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoHeroNavy,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Edit Threshold Button
                IconButton(
                    onClick = { onEditThreshold(app) },
                    modifier = Modifier.testTag("edit_threshold_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Threshold",
                        tint = BentoHeroNavyMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Time usage indicator row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${app.usedTimeMinutes}m / ${app.timeLimitMinutes}m",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isExceeded) BentoRed else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (isExceeded) {
                        "Exceeded by ${app.usedTimeMinutes - app.timeLimitMinutes}m"
                    } else {
                        "${app.remainingMinutes}m remaining"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isExceeded) BentoRed else if (isWarning) BentoAmber else BentoGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { app.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = progressColor,
                trackColor = BentoBorder
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Exceeded Lock Banner with Direct Action to Change Threshold and Unhide
            AnimatedVisibility(visible = isExceeded) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = BentoRedContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BentoRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = BentoRedDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "App is overused. Adjust limit to reveal!",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoRedDark,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = { onEditThreshold(app) },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("unhide_app_btn_${app.packageName}")
                        ) {
                            Text("Reveal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quick +5m
                OutlinedButton(
                    onClick = { onAddQuickTime(app.packageName, 5) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_5m_${app.packageName}")
                ) {
                    Text("+5m Use", fontSize = 11.sp, color = BentoHeroNavyMuted, fontWeight = FontWeight.SemiBold)
                }

                // Simulate Live Active Foreground Session
                FilledTonalButton(
                    onClick = { onStartSimulation(app) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = BentoHeroLavender),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("simulate_session_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = BentoHeroNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Simulate", fontSize = 11.sp, color = BentoHeroNavy, fontWeight = FontWeight.Bold)
                }

                // Reset Usage
                IconButton(
                    onClick = { onResetUsage(app.packageName) },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("reset_usage_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset usage to 0m",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
