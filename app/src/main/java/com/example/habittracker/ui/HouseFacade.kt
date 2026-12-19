package com.example.habittracker.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.ceil
import kotlin.math.min

// Origin at the base of the left wall. One drawing unit is the width of the house.
internal fun DrawScope.withHouseCoordinates(
    left: Float, bottom: Float, width: Float, draw: DrawScope.() -> Unit
) = withTransform({
    translate(left, bottom)
    scale(width, width, Offset.Zero)
}, draw)

internal fun DrawScope.foundation(rows: Int, detailed: Boolean, stone: Color, depth: Float) {
    drawRect(stone, Offset(-.04f, 0f), Size(1.08f, depth))
    if (rows >= 3 && detailed) {
        drawRect(Color.White.copy(alpha = .35f), Offset(-.04f, 0f), Size(1.08f, depth * .23f))
        if (rows >= 5) for (joint in 1..4) {
            val x = joint / 5f
            drawLine(Color.Black.copy(alpha = .3f), Offset(x, depth * .23f), Offset(x, depth), .008f)
        }
    }
}

internal fun DrawScope.facade(layout: BrickLayout, completed: Int, finish: Float, height: Float, detailed: Boolean) {
    if (layout.rows >= 3) {
        val windowSize = min(.16f, height * .28f)
        val top = -height * .62f
        val row = (ceil(.62 * layout.rows).toInt() - 1).coerceIn(0, layout.rows - 1)
        val centers = if (layout.rows >= 5) listOf(.28f, .72f) else listOf(.5f)
        for (center in centers) {
            val right = center + windowSize / 2
            val required = layout.capacity(row) + ceil(right.toDouble() * layout.columns(row)).toInt()
            if (completed >= required) window(center - windowSize / 2, top, windowSize, (finish - 1f).coerceIn(0f, 1f), detailed)
        }
    }
    if (finish <= 0f) return
    val reveal = finish.coerceAtMost(1f)
    translate(top = -height * .14f * (1f - reveal)) {
        roof(layout.rows, height, reveal)
    }
}

private fun DrawScope.roof(rows: Int, height: Float, reveal: Float) {
    val eave = -height
    val peak = eave - height * .39f
    val roof = Color(0xFF92523F).copy(alpha = reveal)
    val trim = Color(0xFF653D33).copy(alpha = reveal)
    if (rows >= 5) {
        drawRect(trim, Offset(.73f, peak), Size(.09f, eave - peak))
        drawRect(roof, Offset(.72f, peak), Size(.11f, .021f))
    }
    drawPath(Path().apply {
        moveTo(-.05f, eave)
        lineTo(.5f, peak)
        lineTo(1.05f, eave)
        close()
    }, roof)
    if (rows >= 3) drawLine(trim, Offset(-.05f, eave), Offset(1.05f, eave), .014f)
    if (rows >= 5) drawLine(trim, Offset(.45f, peak + height * .033f), Offset(.5f, peak), .018f)
}

private fun DrawScope.window(x: Float, y: Float, side: Float, light: Float, detailed: Boolean) {
    val frame = Color(0xFF544843)
    val glass = lerp(Color(0xFFA8CBD8), Color(0xFFFFCA69), light)
    val rim = side * .09f
    drawRect(frame, Offset(x, y), Size(side, side))
    drawRect(glass, Offset(x + rim, y + rim), Size(side - 2 * rim, side - 2 * rim))
    if (detailed) {
        drawLine(frame, Offset(x + side / 2, y), Offset(x + side / 2, y + side), rim * .6f)
        drawRect(Color(0xFFF1D8BE), Offset(x - rim, y + side), Size(side + 2 * rim, rim))
    }
}
