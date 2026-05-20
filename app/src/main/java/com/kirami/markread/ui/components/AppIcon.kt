package com.kirami.markread.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

@Composable
fun AppIcon(modifier: Modifier = Modifier) {
    val bgColor = MaterialTheme.colorScheme.primary
    val white = Color.White
    val lightBlue = Color(0xFFE0E7FF)
    val spineColor = Color(0xFFA5B4FC)
    val bookmarkColor = Color(0xFFFCD34D)

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier) {
            val w = size.width
            val h = size.height
            val pad = w * 0.18f
            val centerX = w / 2
            val bottomY = h - pad
            val pageW = (w - pad * 2) * 0.45f
            val spineW = (w - pad * 2) * 0.04f
            val tilt = pageW * 0.12f

            // Left page
            val leftPage = Path().apply {
                moveTo(centerX - spineW / 2 - pageW, pad + tilt)
                lineTo(centerX - spineW / 2 - pageW, bottomY)
                lineTo(centerX - spineW / 2, bottomY - tilt)
                lineTo(centerX - spineW / 2, pad)
                close()
            }
            drawPath(leftPage, white)

            // Right page
            val rightPage = Path().apply {
                moveTo(centerX + spineW / 2, pad)
                lineTo(centerX + spineW / 2, bottomY - tilt)
                lineTo(centerX + spineW / 2 + pageW, bottomY)
                lineTo(centerX + spineW / 2 + pageW, pad + tilt)
                close()
            }
            drawPath(rightPage, lightBlue)

            // Spine
            drawRect(
                color = spineColor,
                topLeft = Offset(centerX - spineW / 2, pad),
                size = Size(spineW, bottomY - pad)
            )

            // Bookmarks
            val bmW = spineW * 1.5f
            val bmH = (bottomY - pad) * 0.4f
            drawRect(
                color = bookmarkColor,
                topLeft = Offset(centerX - bmW / 2, pad - bmH * 0.08f),
                size = Size(bmW, bmH)
            )
        }
    }
}