package com.example.habittracker.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.alpha
import android.app.DatePickerDialog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.habittracker.model.*
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun HabitEditor(item: HabitItem?, onSave: (HabitItem) -> Unit, onBack: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(item?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(item?.description.orEmpty()) }
    var target by rememberSaveable { mutableStateOf(item?.targetCount?.toString().orEmpty()) }
    var deadline by rememberSaveable { mutableStateOf(item?.deadline?.time) }
    var color by rememberSaveable { mutableIntStateOf(item?.color ?: android.graphics.Color.WHITE) }
    var priority by rememberSaveable { mutableStateOf(item?.priority ?: Priority.NORMAL) }
    var finished by rememberSaveable { mutableStateOf(item?.isDone == true) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var custom by rememberSaveable { mutableStateOf<Int?>(item?.color?.takeUnless { it == -1 }) }
    BackHandler(enabled = picking) { picking = false }
    val count = target.toIntOrNull()
    val previous = item?.completedCount ?: 0
    val valid = count != null && count > 0 && (finished || count >= previous)

    var editorBounds by remember { mutableStateOf(Rect.Zero) }
    var origin by remember { mutableStateOf(TransformOrigin.Center) }
    AnimatedContent(
        targetState = picking,
        modifier = Modifier.onGloballyPositioned { editorBounds = it.boundsInRoot() },
        transitionSpec = {
            if (targetState) {
                val expand = scaleIn(
                    initialScale = .08f,
                    transformOrigin = origin,
                    animationSpec = spring(dampingRatio = .6f, stiffness = 330f)
                )
                (expand + fadeIn(tween(160))) togetherWith fadeOut(tween(200))
            } else {
                val shrink = scaleOut(tween(240), targetScale = .08f, transformOrigin = origin)
                fadeIn(tween(220)) togetherWith (shrink + fadeOut(tween(240)))
            }
        },
        label = "Палитра"
    ) { showPicker ->
    if (showPicker) {
        ColorPicker(custom ?: color, { custom = it; color = it; picking = false }, { picking = false })
    } else Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onBack) { Text("Назад") }
            Text(if (item == null) "Новая цель" else "Редактирование", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth().alpha(if (finished) .65f else 1f), label = { Text("Название") })
            OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), minLines = 2,
                label = { Text("Описание") })
            OutlinedTextField(target, { target = it }, Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = target.isNotEmpty() && !valid, label = { Text("Количество кирпичиков") })
            DeadlineField(deadline) { deadline = it }
            Text("Приоритет")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Priority.entries.zip(listOf("Низкий", "Обычный", "Высокий")).forEach { (value, label) ->
                    FilterChip(priority == value, { priority = value }, label = { Text(label) })
                }
            }
            Text("Цвет кирпича")
            ColorChoices(color, custom, { color = it }) { center ->
                if (!editorBounds.isEmpty) {
                    origin = TransformOrigin(
                        (center.x - editorBounds.left) / editorBounds.width,
                        (center.y - editorBounds.top) / editorBounds.height
                    )
                }
                picking = true
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(finished, { finished = it })
                Text("Цель завершена")
            }
            Button(enabled = title.isNotBlank() && valid, onClick = {
                val total = count ?: return@Button
                val base = item ?: HabitItem(title = title.trim(), targetCount = total)
                val completed = when {
                    finished -> total
                    item?.isDone == true -> minOf(previous, total - 1)
                    else -> previous
                }
                onSave(base.copy(title = title.trim(), description = description.trim().ifEmpty { null },
                    targetCount = total, completedCount = completed, deadline = deadline?.let(::Date),
                    color = color, priority = priority))
            }) { Text("Сохранить") }
        }
    }
    }
}

@Composable
private fun DeadlineField(timestamp: Long?, onChange: (Long?) -> Unit) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = {
            val date = Calendar.getInstance().apply { timestamp?.let { timeInMillis = it } }
            DatePickerDialog(context, { _, year, month, day ->
                date.clear()
                date.set(year, month, day)
                onChange(date.timeInMillis)
            }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).show()
        }) { Text(timestamp?.let { DateFormat.getDateInstance().format(Date(it)) } ?: "Выбрать срок") }
        if (timestamp != null) TextButton(onClick = { onChange(null) }) { Text("Убрать") }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ColorChoices(selected: Int, custom: Int?, onSelect: (Int) -> Unit, onPick: (androidx.compose.ui.geometry.Offset) -> Unit) {
    var center by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(-1 to "Белый", 0xFFE59977.toInt() to "Терракота", 0xFFB5C9AE.toInt() to "Шалфей",
            0xFF99BED6.toInt() to "Голубой").forEach { (value, label) ->
            Box(Modifier.size(44.dp).background(Color(value)).border(1.dp, Color.Black)
                .clickable { onSelect(value) }.semantics { contentDescription = label },
                contentAlignment = Alignment.Center) {
                if (selected == value) Text("✓", color = Color.Black)
            }
        }
        Box(Modifier.size(44.dp).background(custom?.let { Color(it) } ?: Color.LightGray)
            .onGloballyPositioned { center = it.boundsInRoot().center }
            .border(1.dp, Color.Black)
            .combinedClickable(onClick = { custom?.let(onSelect) ?: onPick(center) }, onLongClick = { onPick(center) })
            .semantics { contentDescription = "Свой цвет" }, contentAlignment = Alignment.Center) {
            Text(if (custom != null && selected == custom) "✓" else "◉", color = Color.Black)
        }
    }
}
