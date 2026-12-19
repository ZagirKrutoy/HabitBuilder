package com.example.habittracker.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

internal fun DrawScope.landscape(night: Boolean, ground: Float, houseWidth: Float) {
    val w = size.width
    val h = size.height
    val sky = if (night) {
        listOf(Color(0xFF25334E), Color(0xFF69738A))
    } else {
        listOf(Color(0xFFCBEBF3), Color(0xFFFFF3DC))
    }
    drawRect(Brush.verticalGradient(sky))
    val sun = Offset(.85f * w, .20f * h)
    val light = if (night) Color(0xFFFFF7DC) else Color(0xFFFFCE74)
    drawCircle(light.copy(alpha = .23f), h * .117f, sun)
    drawCircle(light, h * .085f, sun)
    if (night) {
        for (i in 1..13) {
            val star = Offset((i * 37 % 97) * w / 100, (.07f + (i * 17 % 36) / 100f) * h)
            drawCircle(Color.White.copy(alpha = .72f), 1.dp.toPx(), star)
        }
    } else {
        cloud(Offset(.17f * w, .24f * h), .046f * h)
        cloud(Offset(.88f * w, .4f * h), .03f * h)
    }

    val hill = if (night) Color(0xFF405662) else Color(0xFFB5D0B7)
    val field = if (night) Color(0xFF344A4B) else Color(0xFFA0BA8E)
    drawPath(Path().apply {
        moveTo(0f, .55f * h)
        cubicTo(w * .3f, h * .42f, w * .51f, h, w, h * .5f)
        lineTo(w, ground)
        lineTo(0f, ground)
        close()
    }, hill)
    drawPath(Path().apply {
        moveTo(0f, h * .76f)
        cubicTo(w * .29f, h * .85f, w * .58f, h * .49f, w, h * .67f)
        lineTo(w, ground)
        lineTo(0f, ground)
        close()
    }, field)
    val grass = if (night) Color(0xFF273D3C) else Color(0xFFC9D8A5)
    drawRect(grass, Offset(0f, ground), Size(w, h - ground))
    drawLine(field, Offset(0f, ground), Offset(w, ground), 1.dp.toPx())
    val leaf = if (night) Color(0xFF213A3C) else Color(0xFF648E70)
    tree(w * .095f, ground, h * .32f, leaf)
    tree(w * .167f, ground, h * .20f, leaf)
    tree(w * .90f, ground, h * .26f, leaf)
    val shadowWidth = houseWidth * 1.36f
    drawOval(
        Brush.radialGradient(
            listOf(Color.Black.copy(alpha = .25f), Color.Transparent),
            Offset(w / 2, ground), shadowWidth / 2
        ),
        Offset((w - shadowWidth) / 2, ground - h * .032f),
        Size(shadowWidth, h * .08f)
    )
}

private fun DrawScope.cloud(center: Offset, radius: Float) {
    drawPath(Path().apply {
        moveTo(center.x - 2 * radius, center.y)
        relativeCubicTo(0f, -radius, radius, -radius, radius, -radius)
        relativeCubicTo(radius * .4f, -radius * 1.4f, radius * 2, -radius, radius * 2, radius * .15f)
        relativeCubicTo(radius, 0f, radius, radius * .5f, radius, radius * .85f)
        close()
    }, Color.White.copy(alpha = .8f))
}

private fun DrawScope.tree(x: Float, y: Float, height: Float, leaf: Color) {
    drawLine(Color(0xFF614935), Offset(x, y), Offset(x, y - height * .32f), height * .065f)
    drawOval(leaf, Offset(x - height * .19f, y - height), Size(height * .38f, height * .81f))
}

internal fun DrawScope.houseOutline(left: Float, bottom: Float, width: Float, height: Float, night: Boolean) {
    val eave = bottom - height
    val guide = if (night) Color.White else Color(0xFF455A58)
    val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))
    drawPath(Path().apply {
        moveTo(left, bottom)
        lineTo(left, eave)
        lineTo(left + width / 2, eave - .39f * height)
        lineTo(left + width, eave)
        lineTo(left + width, bottom)
    }, guide.copy(alpha = .55f), style = Stroke(1.5.dp.toPx(), pathEffect = dash))
}
