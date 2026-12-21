package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.model.IconShapeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

val KromaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

/**
 * Lightweight smooth cubic-bezier organic Material 3 Expressive shapes.
 * Uses only 2 * lobes curve segments instead of 160-vertex polylines for fast HWUI rendering.
 */
fun expressiveScallopShape(lobes: Int = 8, depth: Float = 0.085f): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = min(cx, cy)
    val outerR = maxR
    val innerR = maxR * (1f - depth * 1.85f)
    val step = (2.0 * PI / lobes).toFloat()
    val half = step / 2f

    val startX = cx + innerR * cos(-half)
    val startY = cy + innerR * sin(-half)
    moveTo(startX, startY)

    for (i in 0 until lobes) {
        val midAngle = i * step
        val nextValley = midAngle + half
        val ctrlR = outerR * 1.08f
        val c1Angle = midAngle - half * 0.42f
        val c2Angle = midAngle + half * 0.42f

        cubicTo(
            cx + ctrlR * cos(c1Angle),
            cy + ctrlR * sin(c1Angle),
            cx + ctrlR * cos(c2Angle),
            cy + ctrlR * sin(c2Angle),
            cx + innerR * cos(nextValley),
            cy + innerR * sin(nextValley)
        )
    }
    close()
}

val ExpressiveCloverShape: Shape = expressiveScallopShape(lobes = 4, depth = 0.11f)

val ExpressiveCookieShape: Shape = expressiveScallopShape(lobes = 8, depth = 0.075f)

// Hardware-accelerated convex squircle approximation
val ExpressiveSquircleShape: Shape = RoundedCornerShape(28)

val ExpressivePebbleShape: Shape = RoundedCornerShape(
    topStartPercent = 48,
    topEndPercent = 34,
    bottomEndPercent = 48,
    bottomStartPercent = 36
)

val ExpressiveTeardropShape: Shape = RoundedCornerShape(
    topStartPercent = 50,
    topEndPercent = 50,
    bottomEndPercent = 18,
    bottomStartPercent = 50
)

val ExpressiveArchShape: Shape = RoundedCornerShape(
    topStartPercent = 50,
    topEndPercent = 50,
    bottomStartPercent = 18,
    bottomEndPercent = 18
)

fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.SQUIRCLE -> ExpressiveSquircleShape
    IconShapeStyle.SCALLOP -> ExpressiveCookieShape
    IconShapeStyle.CLOVER -> ExpressiveCloverShape
    IconShapeStyle.PEBBLE -> ExpressivePebbleShape
    IconShapeStyle.TEARDROP -> ExpressiveTeardropShape
}
