package com.example.habittracker.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.habittracker.model.HabitItem
import kotlin.math.min

@Composable
internal fun House(
    item: HabitItem?,
    modifier: Modifier,
    detailed: Boolean = false,
    animateCount: Int? = null
) {
    val night = MaterialTheme.colorScheme.background.luminance() < .5f
    val stone = MaterialTheme.colorScheme.outline
    val layout = remember(item?.targetCount) { item?.let { BrickLayout(it.targetCount) } }
    // Only a confirmed increment starts the sequence. Each new count has its own timeline.
    val phase = remember(item?.uid, item?.targetCount, item?.completedCount) {
        val placing = animateCount != null && item?.completedCount == animateCount
        Animatable(if (placing) 0f else 3f)
    }
    LaunchedEffect(phase) {
        if (phase.value == 0f) {
            phase.animateTo(1f, tween(240, easing = FastOutLinearInEasing))
            if (item?.isDone == true) {
                phase.animateTo(2f, tween(180))
                phase.animateTo(3f, tween(220))
            }
        }
    }

    Canvas(modifier) {
        val width = if (detailed) min(size.width * .55f, size.height * .98f) else size.width * .90f
        if (width <= 0f || size.height <= 0f) return@Canvas
        val left = (size.width - width) / 2
        val ground = size.height * if (detailed) .84f else .96f
        val depth = size.height * if (detailed) .055f else .08f
        val bottom = ground - depth
        val height = size.height * if (detailed) .49f else .61f
        if (detailed) landscape(night, ground, width)
        if (item == null || item.completedCount == 0) houseOutline(left, bottom, width, height, night)
        withHouseCoordinates(left, bottom, width) {
            foundation(layout?.rows ?: 1, detailed, stone, depth / width)
        }
        if (item == null || layout == null) return@Canvas

        val frame = phase.value
        val placing = frame < 1f
        val settled = if (placing) item.completedCount - 1 else item.completedCount
        val color = if (item.color == -1) Color(0xFFD98B67) else Color(item.color)
        val lift = (1f - frame).coerceAtLeast(0f) * 22.dp.toPx()
        drawWall(layout, item.completedCount, left, bottom, width, height, color, lift)
        val finish = if (item.isDone) (frame - 1f).coerceAtLeast(0f) else 0f
        withHouseCoordinates(left, bottom, width) {
            facade(layout, settled, finish, height / width, detailed)
        }
    }
}

private fun DrawScope.drawWall(
    layout: BrickLayout, count: Int, left: Float, bottom: Float,
    width: Float, height: Float, color: Color, lift: Float
) {
    val full = layout.fullRows(count)
    val partial = count - layout.capacity(full)
    val h = height / layout.rows
    // Merge subpixel bricks so drawing time stays bounded on very large goals.
    if (width / layout.maxColumns < 2 || h < 2) {
        drawRect(color, Offset(left, bottom - full * h), Size(width, full * h))
        if (partial > 0) {
            val partialWidth = width * partial / layout.columns(full)
            drawRect(color, Offset(left, bottom - (full + 1) * h), Size(partialWidth, h))
        }
        return
    }

    val visibleRows = full + if (partial > 0) 1 else 0
    repeat(visibleRows) { row ->
        val columns = layout.columns(row)
        val w = width / columns
        val visible = if (row < full) columns else partial
        val top = bottom - (row + 1) * h
        val seam = if (row > 0) min(h * .1f, 1.dp.toPx()) else 0f
        repeat(visible) { column ->
            val gap = if (column + 1 < columns) min(w * .1f, 1.dp.toPx()) else 0f
            val last = row == visibleRows - 1 && column == visible - 1
            val y = if (last) top - lift else top
            drawRect(color, Offset(left + column * w, y), Size(w - gap, h - seam))
        }
    }
}
