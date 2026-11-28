package com.example.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.HabitCategory
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

enum class ExpressiveShapeKind {
    CLOVER_4_LEAF,
    PENTAGON,
    HEXAGON,
    SCALLOPED_8,
    SOFT_DIAMOND,
    STARBURST_12
}

/**
 * Material 3 Expressive geometric shapes with smooth polar sampling so any category shape
 * can smoothly morph into a 12-sided starburst achievement badge when a habit reaches 100%.
 */
data class ExpressiveMorphShape(
    val from: ExpressiveShapeKind,
    val to: ExpressiveShapeKind = ExpressiveShapeKind.STARBURST_12,
    val morphFraction: Float = 0f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = min(size.width, size.height) / 2f
        val t = morphFraction.coerceIn(0f, 1f)
        val steps = 120
        val twoPi = (2.0 * PI).toFloat()

        for (i in 0 until steps) {
            val angle = (i.toFloat() / steps) * twoPi
            val rFrom = polarRadius(from, angle)
            val rTo = polarRadius(to, angle)
            val r = (rFrom + (rTo - rFrom) * t) * maxRadius
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Material 3 Expressive outer container shape that smoothly morphs between a standard
 * rounded square (morphFraction = 0f) and a slanted rounded parallelogram (morphFraction = 1f)
 * without skewing or distorting any inner content.
 */
data class SlantedRoundedParallelogramShape(
    val cornerRadius: Dp = 28.dp,
    val slantDegrees: Float = 7f,
    val morphFraction: Float = 0f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val rPx = with(density) { cornerRadius.toPx() }.coerceAtMost(min(w, h) * 0.45f)
        val t = morphFraction.coerceIn(0f, 1f)

        if (t <= 0.001f) {
            return Outline.Rounded(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = w,
                    bottom = h,
                    cornerRadius = CornerRadius(rPx, rPx)
                )
            )
        }

        val slantRad = (slantDegrees * PI / 180.0).toFloat()
        val slantDx = (h * tan(slantRad) * t).coerceAtMost(w * 0.25f)

        val vertices = if (layoutDirection == LayoutDirection.Rtl) {
            listOf(
                Offset(0f, 0f),
                Offset(w - slantDx, 0f),
                Offset(w, h),
                Offset(slantDx, h)
            )
        } else {
            listOf(
                Offset(slantDx, 0f),
                Offset(w, 0f),
                Offset(w - slantDx, h),
                Offset(0f, h)
            )
        }

        val path = Path()
        for (i in vertices.indices) {
            val prev = vertices[(i + 3) % 4]
            val curr = vertices[i]
            val next = vertices[(i + 1) % 4]

            val inDx = curr.x - prev.x
            val inDy = curr.y - prev.y
            val inLen = hypot(inDx, inDy).coerceAtLeast(0.001f)
            val inDir = Offset(inDx / inLen, inDy / inLen)

            val outDx = next.x - curr.x
            val outDy = next.y - curr.y
            val outLen = hypot(outDx, outDy).coerceAtLeast(0.001f)
            val outDir = Offset(outDx / outLen, outDy / outLen)

            val dot = ((-inDir.x * outDir.x) + (-inDir.y * outDir.y)).coerceIn(-0.999f, 0.999f)
            val theta = acos(dot)
            val maxOffset = min(inLen, outLen) * 0.45f
            val tangentDist = (rPx / tan(theta / 2f)).coerceAtMost(maxOffset)

            val tIn = Offset(curr.x - inDir.x * tangentDist, curr.y - inDir.y * tangentDist)
            val tOut = Offset(curr.x + outDir.x * tangentDist, curr.y + outDir.y * tangentDist)

            val sweep = PI.toFloat() - theta
            val handleLen = if (tangentDist > 0.001f) {
                ((4f / 3f) * tan(sweep / 4f) * rPx).coerceIn(0f, tangentDist * 0.85f)
            } else {
                0f
            }
            val cp1 = Offset(tIn.x + inDir.x * handleLen, tIn.y + inDir.y * handleLen)
            val cp2 = Offset(tOut.x - outDir.x * handleLen, tOut.y - outDir.y * handleLen)

            if (i == 0) {
                path.moveTo(tIn.x, tIn.y)
            } else {
                path.lineTo(tIn.x, tIn.y)
            }
            path.cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, tOut.x, tOut.y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

object ExpressiveShapes {
    val Clover4Leaf: Shape = ExpressiveMorphShape(ExpressiveShapeKind.CLOVER_4_LEAF)
    val Pentagon: Shape = ExpressiveMorphShape(ExpressiveShapeKind.PENTAGON)
    val Hexagon: Shape = ExpressiveMorphShape(ExpressiveShapeKind.HEXAGON)
    val Scalloped8: Shape = ExpressiveMorphShape(ExpressiveShapeKind.SCALLOPED_8)
    val SoftDiamond: Shape = ExpressiveMorphShape(ExpressiveShapeKind.SOFT_DIAMOND)
    val Starburst12: Shape = ExpressiveMorphShape(ExpressiveShapeKind.STARBURST_12)
}

fun HabitCategory?.expressiveShapeKind(): ExpressiveShapeKind = when (this) {
    HabitCategory.HEALTH -> ExpressiveShapeKind.CLOVER_4_LEAF
    HabitCategory.FITNESS -> ExpressiveShapeKind.PENTAGON
    HabitCategory.NUTRITION -> ExpressiveShapeKind.HEXAGON
    HabitCategory.MINDFULNESS -> ExpressiveShapeKind.SCALLOPED_8
    HabitCategory.FOCUS -> ExpressiveShapeKind.SOFT_DIAMOND
    HabitCategory.PERSONAL -> ExpressiveShapeKind.PENTAGON
    null -> ExpressiveShapeKind.CLOVER_4_LEAF
}

fun HabitCategory?.expressiveShape(): Shape = ExpressiveMorphShape(expressiveShapeKind())

private fun polarRadius(kind: ExpressiveShapeKind, angle: Float): Float {
    val topOffset = (-PI / 2.0).toFloat()
    return when (kind) {
        ExpressiveShapeKind.CLOVER_4_LEAF -> {
            val u = 4f * (angle - (PI / 4.0).toFloat())
            0.84f + 0.14f * cos(u) + 0.02f * cos(2f * u)
        }
        ExpressiveShapeKind.PENTAGON -> {
            val u = 5f * (angle - topOffset)
            0.885f + 0.095f * cos(u) + 0.020f * cos(2f * u)
        }
        ExpressiveShapeKind.HEXAGON -> {
            val u = 6f * (angle - topOffset)
            0.920f + 0.066f * cos(u) + 0.014f * cos(2f * u)
        }
        ExpressiveShapeKind.SCALLOPED_8 -> {
            0.88f + 0.12f * cos(8f * angle)
        }
        ExpressiveShapeKind.SOFT_DIAMOND -> {
            val u = 4f * (angle - topOffset)
            0.855f + 0.120f * cos(u) + 0.025f * cos(2f * u)
        }
        ExpressiveShapeKind.STARBURST_12 -> {
            0.865f + 0.135f * cos(12f * angle)
        }
    }
}
