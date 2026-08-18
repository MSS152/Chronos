package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLimitItem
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveSimulationBottomSheet(
    app: AppLimitItem,
    elapsedSeconds: Int,
    onStopSimulation: () -> Unit,
    onOpenThresholdDialog: (AppLimitItem) -> Unit,
    onAddFastMinutes: (Int) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onStopSimulation,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("simulation_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconBadge(app = app, size = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "LIVE APP SIMULATOR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoHeroNavyMuted,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Simulating: ${app.appName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                    }
                }

                IconButton(onClick = onStopSimulation) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = BentoTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Timer Clock Visual
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        if (app.isTimeExceeded) BentoRedContainer
                        else BentoHeroLavender
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = if (app.isTimeExceeded) BentoRedDark else BentoHeroNavy
                    )
                    Text(
                        text = "active session",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (app.isTimeExceeded) BentoRedDark else BentoHeroNavyMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Threshold status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Usage: ${app.usedTimeMinutes}m / ${app.timeLimitMinutes}m limit",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Text(
                    text = if (app.isTimeExceeded) "THRESHOLD EXCEEDED!" else "${app.remainingMinutes}m remaining",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = if (app.isTimeExceeded) BentoRed else BentoGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { app.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (app.isTimeExceeded) BentoRed else BentoHeroNavyMuted,
                trackColor = BentoBorder
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Exceeded Lock Banner
            AnimatedVisibility(visible = app.isTimeExceeded) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BentoRedContainer,
                    border = BorderStroke(1.dp, BentoRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = BentoRedDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCREEN TIME THRESHOLD REACHED",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = BentoRedDark
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${app.appName} is now overused. Adjust threshold to reveal it again.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = BentoRedDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Fast forward test buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onAddFastMinutes(1) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+1m", fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }
                OutlinedButton(
                    onClick = { onAddFastMinutes(5) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+5m", fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }
                OutlinedButton(
                    onClick = { onAddFastMinutes(10) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+10m", fontWeight = FontWeight.Bold, color = BentoHeroNavyMuted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        onStopSimulation()
                        onOpenThresholdDialog(app)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = BentoHeroLavender),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = BentoHeroNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Limit", fontWeight = FontWeight.Bold, color = BentoHeroNavy)
                }

                Button(
                    onClick = onStopSimulation,
                    colors = ButtonDefaults.buttonColors(containerColor = BentoRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("End Session", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
