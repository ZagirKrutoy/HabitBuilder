package com.example.habittracker.ui

import androidx.compose.ui.res.stringResource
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
import com.example.habittracker.R
import com.example.habittracker.model.HabitItem
import kotlin.math.*

@Composable
fun House(item: HabitItem, modifier: Modifier, detailed: Boolean = false) {
    val stone = MaterialTheme.colorScheme.outline
    val layout = remember(item.targetCount) { BrickLayout(item.targetCount) }
    Canvas(modifier) {
        val width = min(size.width * .9f, size.height * 1.45f)
        if (width <= 0f) return@Canvas
        val left = (size.width - width) / 2
        val bottom = size.height * .88f
        val height = size.height * .61f
        val h = height / layout.rows
        val brick = if (item.color == -1) Color(0xFFD89072) else Color(item.color)
        withHouseCoordinates(left, bottom, width) {
            foundation(layout.rows, detailed, stone, size.height * .08f / width)
        }
        val full = layout.fullRows(item.completedCount)
        val partial = item.completedCount - layout.capacity(full)
        if (width / layout.maxColumns < 2 || h < 2) {
            drawRect(brick, Offset(left, bottom - full * h), Size(width, full * h))
            if (partial > 0) {
                val partialWidth = width * partial / layout.columns(full)
                drawRect(brick, Offset(left, bottom - (full + 1) * h), Size(partialWidth, h))
            }
        } else {
            val visibleRows = full + if (partial > 0) 1 else 0
            repeat(visibleRows) { row ->
                val columns = layout.columns(row)
                val w = width / columns
                val count = if (row < full) columns else partial
                val top = bottom - (row + 1) * h
                repeat(count) { column ->
                    val gap = if (column + 1 < columns) min(w * .1f, 2f) else 0f
                    val seam = if (row > 0) min(h * .1f, 2f) else 0f
                    drawRect(brick, Offset(left + column * w, top), Size(w - gap, h - seam))
                }
            }
        }
        withHouseCoordinates(left, bottom, width) {
            facade(layout, item.completedCount, item.isDone, height / width, detailed)
        }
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
        House(item, Modifier.fillMaxWidth().height(170.dp), detailed = true)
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
            item { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge) }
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
