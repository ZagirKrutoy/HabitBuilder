package com.example.habittracker.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun ColorPicker(initial: Int, onConfirm: (Int) -> Unit, onBack: () -> Unit) {
    val hsv = remember(initial) { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var hue by rememberSaveable { mutableFloatStateOf(hsv[0]) }
    var saturation by rememberSaveable { mutableFloatStateOf(hsv[1]) }
    var brightness by rememberSaveable { mutableFloatStateOf(hsv[2]) }
    val color = Color.hsv(hue, saturation, brightness)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Цвет кирпича", style = MaterialTheme.typography.headlineMedium)
        Box(Modifier.size(48.dp).background(color, RoundedCornerShape(8.dp)).border(1.dp, Color.Gray, RoundedCornerShape(8.dp)))
        Text("Яркость")
        Slider(brightness, { brightness = it })
        Canvas(Modifier.fillMaxWidth().height(220.dp).pointerInput(Unit) {
            awaitEachGesture {
                var point = awaitFirstDown()
                do {
                    hue = (point.position.x / size.width).coerceIn(0f, 1f) * 359.99f
                    saturation = 1 - (point.position.y / size.height).coerceIn(0f, 1f)
                    point.consume()
                    point = awaitPointerEvent().changes.first()
                } while (point.pressed)
            }
        }) {
            drawRect(Brush.horizontalGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.White)))
            drawRect(Color.Black.copy(alpha = 1 - brightness))
            val center = Offset(size.width * hue / 360, size.height * (1 - saturation))
            drawCircle(Color.Black, 10.dp.toPx(), center)
            drawCircle(Color.White, 8.dp.toPx(), center)
            drawCircle(color, 6.dp.toPx(), center)
        }
        Row {
            TextButton(onClick = onBack) { Text("Отмена") }
            Button(onClick = { onConfirm(color.toArgb()) }) { Text("Выбрать цвет") }
        }
    }
}
