package com.example.habittracker.ui

import androidx.compose.ui.semantics.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.example.habittracker.model.HabitItem
import kotlin.math.*

@Composable
fun House(item: HabitItem, modifier: Modifier) {
    val mortar = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val width = min(size.width * .9f, size.height * 1.45f)
        val left = (size.width - width) / 2
        val bottom = size.height * .95f
        val height = size.height * .61f
        val columns = ceil(sqrt(item.targetCount.toDouble())).toInt()
        val rows = ceil(item.targetCount.toDouble() / columns).toInt()
        val w = width / columns
        val h = height / rows
        val brick = if (item.color == -1) Color(0xFFD89072) else Color(item.color)
        drawLine(mortar, Offset(left - 3, bottom), Offset(left + width + 3, bottom), 2.dp.toPx())
        if (w < 2 || h < 2) {
            val filled = height * item.progress
            drawRect(brick, Offset(left, bottom - filled), Size(width, filled))
        } else {
            repeat(item.completedCount) { index ->
                drawRect(brick, Offset(left + (index % columns) * w, bottom - (index / columns + 1) * h),
                    Size(w - min(w * .1f, 2f), h - min(h * .1f, 2f)))
            }
        }
        if (item.isDone) drawPath(Path().apply {
            moveTo(left - 2, bottom - height)
            lineTo(left + width / 2, size.height * .06f)
            lineTo(left + width + 2, bottom - height)
            close()
        }, Color(0xFF92523F))
    }
}

private fun HabitItem.caption() = "$completedCount из $targetCount · ${(100L * completedCount / targetCount)} %"

@Composable
fun GoalDetail(item: HabitItem, onBrick: () -> Unit, onEdit: () -> Unit, onBack: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("К списку") }
        Text(item.title, style = MaterialTheme.typography.headlineMedium)
        item.description?.let { Text(it) }
        House(item, Modifier.fillMaxWidth().height(170.dp))
        Text(item.caption(), style = MaterialTheme.typography.titleLarge)
        Text(if (item.isDone) "Завершена" else "В процессе")
        item.deadline?.let { Text("Срок · " + java.text.DateFormat.getDateInstance().format(it)) }
        Button(onClick = { confirming = true }, enabled = !item.isDone) { Text("Добавить кирпичик") }
        TextButton(onClick = onEdit) { Text("Редактировать") }
    }
    if (confirming) AlertDialog(onDismissRequest = { confirming = false }, title = { Text("Отметить выполнение?") },
        confirmButton = { TextButton(onClick = { confirming = false; onBrick() }) { Text("Добавить") } },
        dismissButton = { TextButton(onClick = { confirming = false }) { Text("Отмена") } })
}

@Composable
fun Goals(items: List<HabitItem>, onAdd: () -> Unit, onEdit: (String) -> Unit, onOpen: (String) -> Unit,
          onDelete: (String) -> Unit) {
    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = onAdd, modifier = Modifier.semantics { contentDescription = "Добавить цель" }) { Text("+") }
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("Кирпичик", style = MaterialTheme.typography.headlineLarge) }
            if (items.isEmpty()) item { Text("Создайте первую цель кнопкой «+».") }
            items(items, key = { it.uid }) { goal -> GoalRow(goal, onEdit, onOpen, onDelete) }
        }
    }
}

@Composable
private fun GoalRow(goal: HabitItem, edit: (String) -> Unit, open: (String) -> Unit, delete: (String) -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    val swipe = rememberSwipeToDismissBoxState(confirmValueChange = {
        if (it == SwipeToDismissBoxValue.EndToStart) asking = true
        false
    })
    SwipeToDismissBox(swipe, enableDismissFromStartToEnd = false, backgroundContent = {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(12.dp),
            contentAlignment = Alignment.CenterEnd) { Text("Удалить") }
    }) {
        Card(Modifier.fillMaxWidth().clickable { edit(goal.uid) }) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                House(goal, Modifier.size(66.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(goal.title, style = MaterialTheme.typography.titleMedium,
                        color = if (goal.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                    Text(goal.caption())
                    Text(if (goal.isDone) "Завершена" else "В процессе")
                    TextButton(onClick = { open(goal.uid) }) { Text("Открыть дом") }
                }
            }
        }
    }
    if (asking) AlertDialog(onDismissRequest = { asking = false }, title = { Text("Удалить цель «${goal.title}»?") },
        confirmButton = { TextButton(onClick = { asking = false; delete(goal.uid) }) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = { asking = false }) { Text("Отмена") } })
}
