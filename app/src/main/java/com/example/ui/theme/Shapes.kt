package com.example.ui.theme

import android.graphics.Matrix
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import com.example.model.IconShapeStyle

/**
 * Official Material 3 Expressive corner scale + optical nesting tokens + 8dp spacing grid.
 * Note: Shapes.full does not exist in Compose Material3 1.5.0, so full pills use KromaPillShape
 * (RoundedCornerShape(50)).
 */
val KromaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val KromaPillShape: Shape = RoundedCornerShape(50)

/**
 * Optical corner nesting: innerRadius = (outerRadius - padding).coerceAtLeast(4.dp).
 */
fun nestedCornerShape(outerRadius: Dp, padding: Dp): RoundedCornerShape =
    RoundedCornerShape((outerRadius - padding).coerceAtLeast(4.dp))

val KromaNestedCardShape: Shape = nestedCornerShape(outerRadius = 28.dp, padding = 8.dp) // 20.dp
val KromaInnerTileShape: Shape = nestedCornerShape(outerRadius = 20.dp, padding = 8.dp)  // 12.dp
val KromaTopSheetShape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * 8dp Material 3 spacing grid tokens.
 */
object KromaSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 16.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp
    val touchTargetMin: Dp = 48.dp
}

/**
 * Converts a MaterialShapes RoundedPolygon into a Compose Shape for punctual expressive moments
 * (loading, timer completion badge, avatar container).
 */
class RoundedPolygonShape(private val polygon: RoundedPolygon) : Shape {
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = polygon.toPath()
        val bounds = polygon.calculateBounds()
        val bw = (bounds[2] - bounds[0]).coerceAtLeast(0.001f)
        val bh = (bounds[3] - bounds[1]).coerceAtLeast(0.001f)
        matrix.reset()
        matrix.postTranslate(-bounds[0], -bounds[1])
        matrix.postScale(size.width / bw, size.height / bh)
        path.transform(matrix)
        return Outline.Generic(path.asComposePath())
    }
}

/**
 * Uniform icon shape applied consistently across all app icons (not a random shape per icon).
 */
fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(26)
    IconShapeStyle.CIRCLE -> RoundedCornerShape(50)
    IconShapeStyle.SCALLOP -> RoundedCornerShape(22)
    IconShapeStyle.CLOVER -> RoundedCornerShape(30)
    IconShapeStyle.PEBBLE -> RoundedCornerShape(
        topStartPercent = 44,
        topEndPercent = 30,
        bottomEndPercent = 44,
        bottomStartPercent = 30
    )
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 18,
        bottomStartPercent = 50
    )
}

/**
 * Subtle corner morph when pressing an app icon (fastSpatialSpec tactile feedback).
 */
fun IconShapeStyle.toPressedShape(): Shape = when (this) {
    IconShapeStyle.CIRCLE -> RoundedCornerShape(38)
    else -> RoundedCornerShape(36)
}
