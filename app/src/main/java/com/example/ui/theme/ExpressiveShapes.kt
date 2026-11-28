package com.example.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.HabitCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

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
