package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLimitItem
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoHeroLavender
import com.example.ui.theme.BentoHeroNavy
import com.example.ui.theme.BentoHeroNavyMuted
import com.example.ui.theme.BentoRed
import com.example.ui.theme.BentoRedContainer
import com.example.ui.theme.BentoRedDark
import com.example.ui.theme.BentoSurfaceLight
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThresholdDialog(
    app: AppLimitItem,
    onDismiss: () -> Unit,
    onSaveThreshold: (packageName: String, newMinutes: Int) -> Unit,
    onResetUsage: (packageName: String) -> Unit
) {
    var selectedMinutes by remember(app) {
        val initial = if (app.isTimeExceeded) {
            maxOf(app.timeLimitMinutes + 15, app.usedTimeMinutes + 10)
        } else {
            app.timeLimitMinutes
        }
        mutableIntStateOf(initial.coerceIn(10, 180))
    }

    val willBeVisible = selectedMinutes > app.usedTimeMinutes
    val presets = listOf(15, 30, 45, 60, 90, 120)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("threshold_dialog"),
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppIconBadge(app = app, size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ADJUST SCREEN TIME",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoHeroNavyMuted,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Current stats Bento box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BentoSurfaceLight,
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT USAGE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextSecondary,
                                fontSize = 9.sp
                            )
                            Text(
                                text = "${app.usedTimeMinutes} mins",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = if (app.isTimeExceeded) BentoRed else BentoTextPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CURRENT LIMIT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextSecondary,
                                fontSize = 9.sp
                            )
                            Text(
                                text = "${app.timeLimitMinutes} mins",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = BentoTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Threshold Slider Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEW DAILY LIMIT:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoTextSecondary
                    )
                    Text(
                        text = "$selectedMinutes mins / day",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoHeroNavyMuted
                    )
                }

                // Slider
                Slider(
                    value = selectedMinutes.toFloat(),
                    onValueChange = { selectedMinutes = it.toInt() },
                    valueRange = 10f..180f,
                    steps = 33,
                    colors = SliderDefaults.colors(
                        thumbColor = BentoHeroNavyMuted,
                        activeTrackColor = BentoHeroNavyMuted,
                        inactiveTrackColor = BentoBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("threshold_slider")
                )

                // Quick Preset Chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { minutes ->
                        FilterChip(
                            selected = selectedMinutes == minutes,
                            onClick = { selectedMinutes = minutes },
                            label = { Text("${minutes}m", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoHeroLavender,
                                selectedLabelColor = BentoHeroNavy,
                                containerColor = BentoSurfaceLight,
                                labelColor = BentoTextSecondary
                            ),
                            border = BorderStroke(1.dp, if (selectedMinutes == minutes) BentoHeroNavyMuted else BentoBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("preset_chip_${minutes}m")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Dynamic Status Explanation Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (willBeVisible) BentoHeroLavender.copy(alpha = 0.6f)
                    else BentoRedContainer.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (willBeVisible) BentoHeroNavyMuted.copy(alpha = 0.3f)
                        else BentoRed.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (willBeVisible) Icons.Default.Visibility else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (willBeVisible) BentoHeroNavy else BentoRedDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (willBeVisible) {
                                "New threshold (${selectedMinutes}m) is higher than used time (${app.usedTimeMinutes}m). Saving will UNHIDE and reveal ${app.appName}!"
                            } else {
                                "Threshold (${selectedMinutes}m) is <= used time (${app.usedTimeMinutes}m). App remains overused until limit > ${app.usedTimeMinutes}m."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (willBeVisible) BentoHeroNavy else BentoRedDark
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveThreshold(app.packageName, selectedMinutes) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroNavyMuted),
                modifier = Modifier.testTag("save_threshold_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply & Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = {
                        onResetUsage(app.packageName)
                        onSaveThreshold(app.packageName, selectedMinutes)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier.testTag("reset_usage_in_dialog_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = BentoHeroNavyMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset 0m", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cancel_threshold_btn")
                ) {
                    Text("Cancel", color = BentoTextSecondary)
                }
            }
        }
    )
}
