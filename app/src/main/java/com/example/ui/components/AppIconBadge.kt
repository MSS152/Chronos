package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLimitItem
import com.example.ui.theme.BentoAmber
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoRed

/**
 * Safely converts an Android Drawable into an ImageBitmap for Compose rendering.
 */
fun drawableToBitmap(drawable: Drawable, widthPx: Int, heightPx: Int): Bitmap {
    val targetWidth = if (widthPx > 0) widthPx else if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
    val targetHeight = if (heightPx > 0) heightPx else if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
    val bitmap = Bitmap.createBitmap(targetWidth.coerceIn(1, 256), targetHeight.coerceIn(1, 256), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}

@Composable
fun AppIconBadge(
    app: AppLimitItem,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val sizePx = with(density) { size.roundToPx() }

    // Attempt to load the real installed application icon from the device's PackageManager
    val deviceAppIconBitmap = remember(app.packageName, sizePx) {
        try {
            val pm = context.packageManager
            val drawable = pm.getApplicationIcon(app.packageName)
            drawableToBitmap(drawable, sizePx, sizePx).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    val baseColor = Color(app.colorHex)
    val initials = if (app.appName.length >= 2) {
        app.appName.take(2).uppercase()
    } else {
        app.appName.take(1).uppercase()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        if (deviceAppIconBitmap != null) {
            // Render real installed Android App Icon
            Surface(
                modifier = Modifier.size(size),
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent
            ) {
                Image(
                    bitmap = deviceAppIconBitmap,
                    contentDescription = app.appName,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        } else {
            // Graceful fallback to styled Bento initial badge
            Surface(
                modifier = Modifier.size(size),
                shape = RoundedCornerShape(12.dp),
                color = baseColor.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initials,
                        color = baseColor,
                        fontWeight = FontWeight.Black,
                        fontSize = (size.value * 0.36f).sp
                    )
                }
            }
        }

        // Status Badge (Locked/Hidden vs Warning)
        if (app.isTimeExceeded) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(topStart = 6.dp))
                    .background(BentoRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked - Threshold Exceeded",
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        } else if (app.isWarningThreshold) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(topStart = 6.dp))
                    .background(BentoAmber),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning - Approaching Limit",
                    tint = Color.Black,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}
