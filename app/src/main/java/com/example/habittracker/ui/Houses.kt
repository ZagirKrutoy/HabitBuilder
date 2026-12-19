package com.example.habittracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.model.HabitItem
import java.text.DateFormat
import com.example.habittracker.model.Priority
import java.time.LocalDate
import java.time.ZoneId

private val HabitItem.percent: Long get() = 100L * completedCount / targetCount

@Composable
fun GoalDetail(item: HabitItem, onBrick: () -> Unit, onEdit: () -> Unit, onBack: () -> Unit) {
    var confirming by rememberSaveable(item.uid) { mutableStateOf(false) }
    var animateCount by remember(item.uid, item.targetCount) { mutableStateOf<Int?>(null) }
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) { Text("К списку") }
                TextButton(onClick = onEdit) { Text("Редактировать") }
            }
            Text(item.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            item.description?.let { Text(it, color = colors.onSurfaceVariant) }
            House(
                item,
                Modifier.fillMaxWidth().aspectRatio(1.55f).clip(RoundedCornerShape(24.dp)),
                detailed = true,
                animateCount = animateCount
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${item.completedCount} из ${item.targetCount} · ${item.percent} %",
                    Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                )
                if (item.isDone) CompletionLabel()
            }
            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (item.isDone) colors.tertiary else colors.primary,
                trackColor = colors.surfaceContainerHighest
            )
            item.deadline?.let { Text("Срок · " + DateFormat.getDateInstance().format(it), color = colors.onSurfaceVariant) }
            Button(
                onClick = { confirming = true },
                enabled = !item.isDone,
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
            ) { Text("Добавить кирпичик", style = MaterialTheme.typography.titleMedium) }
        }
    }
    if (confirming && !item.isDone) BrickDialog(item, { confirming = false }) {
        confirming = false
        animateCount = item.completedCount + 1
        onBrick()
    }
}

@Composable
private fun BrickDialog(goal: HabitItem, dismiss: () -> Unit, confirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Отметить выполнение?") },
        text = { Text(goal.title) },
        confirmButton = { TextButton(onClick = confirm) { Text("Добавить") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Отмена") } }
    )
}

@Composable
fun Goals(
    items: List<HabitItem>, onAdd: () -> Unit, onEdit: (String) -> Unit,
    onOpen: (String) -> Unit, onDelete: (String) -> Unit,
    onBrick: (String) -> Unit, createdUid: String?, onCreatedVisible: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(createdUid, items) {
        val uid = createdUid ?: return@LaunchedEffect
        val index = items.indexOfFirst { it.uid == uid }
        if (index >= 0) {
            // The first list item is the app header.
            listState.scrollToItem(index + 1)
            onCreatedVisible()
        }
    }
    Scaffold(floatingActionButton = {
        if (items.isNotEmpty()) {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                modifier = Modifier.semantics { contentDescription = "Добавить цель" }
            ) { Text("+", fontSize = 30.sp) }
        }
    }) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val firstGoalHeight = maxHeight * .78f
            LazyColumn(
                Modifier.widthIn(max = 640.dp).fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp,
                    bottom = if (items.isEmpty()) 20.dp else 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                        Icon(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.size(52.dp), tint = colors.primary)
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    }
                }
                if (items.isEmpty()) {
                    item { FirstGoal(onAdd, Modifier.heightIn(min = firstGoalHeight)) }
                }
                items(items, key = { it.uid }) { goal -> GoalRow(goal, onEdit, onOpen, onDelete, onBrick) }
            }
        }
    }
}

@Composable
private fun FirstGoal(onAdd: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        House(null, Modifier.fillMaxWidth().aspectRatio(1.65f).clip(RoundedCornerShape(24.dp)), detailed = true)
        Spacer(Modifier.height(28.dp))
        Text("С чего начнём?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Каждое выполнение добавляет один кирпичик к вашему дому.",
            Modifier.widthIn(max = 320.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onAdd, modifier = Modifier.heightIn(min = 52.dp)
            .semantics { contentDescription = "Добавить цель" }) {
            Text("Создать первую цель", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CompletionLabel() {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer, shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("✓", style = MaterialTheme.typography.labelLarge)
            Text("Завершена", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun GoalRow(goal: HabitItem, edit: (String) -> Unit, open: (String) -> Unit, delete: (String) -> Unit, onBrick: (String) -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    var animateCount by remember(goal.uid, goal.targetCount) { mutableStateOf<Int?>(null) }
    val colors = MaterialTheme.colorScheme
    var asking by rememberSaveable { mutableStateOf(false) }
    val swipe = rememberSwipeToDismissBoxState(confirmValueChange = {
        if (it == SwipeToDismissBoxValue.EndToStart) asking = true
        false
    })
    val shape = RoundedCornerShape(22.dp)
    SwipeToDismissBox(swipe, enableDismissFromStartToEnd = false, backgroundContent = {
        Box(Modifier.fillMaxSize().background(colors.errorContainer, shape).padding(16.dp),
            contentAlignment = Alignment.CenterEnd) { Text("Удалить", color = colors.onErrorContainer) }
    }) {
        Card(
            modifier = Modifier.fillMaxWidth().clip(shape).clickable(onClickLabel = "Редактировать") { edit(goal.uid) },
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest, contentColor = colors.onSurface),
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                House(goal, Modifier.size(width = 98.dp, height = 82.dp), animateCount = animateCount)
                Column(Modifier.weight(1f)) {
                    Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    val unit = if (goal.targetCount % 10 == 1 && goal.targetCount % 100 != 11) "кирпича" else "кирпичей"
                    Text("${goal.completedCount} из ${goal.targetCount} $unit · ${goal.percent} %",
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    GoalMetadata(goal)
                    if (goal.isDone) {
                        Spacer(Modifier.height(6.dp))
                        CompletionLabel()
                    }
                    if (!goal.isDone) {
                        Spacer(Modifier.height(6.dp))
                        FilledTonalButton(onClick = { confirming = true }) { Text("+ Кирпичик") }
                    }
                    TextButton(onClick = { open(goal.uid) }, contentPadding = PaddingValues(0.dp)) {
                        Text("Открыть дом")
                        Spacer(Modifier.width(8.dp))
                        Text("→", fontSize = 18.sp)
                    }
                }
            }
        }
    }
    if (confirming && !goal.isDone) BrickDialog(goal, { confirming = false }) {
        confirming = false
        animateCount = goal.completedCount + 1
        onBrick(goal.uid)
    }
    if (asking) AlertDialog(
        onDismissRequest = { asking = false },
        title = { Text("Удалить цель «${goal.title}»?") },
        confirmButton = { TextButton(onClick = { asking = false; delete(goal.uid) }) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = { asking = false }) { Text("Отмена") } }
    )
}


@Composable
private fun GoalMetadata(goal: HabitItem) {
    val colors = MaterialTheme.colorScheme
    val priority = when (goal.priority) {
        Priority.LOW -> "Низкий приоритет"
        Priority.NORMAL -> "Обычный приоритет"
        Priority.HIGH -> "Высокий приоритет"
    }
    Text(priority, style = MaterialTheme.typography.labelMedium,
        color = if (goal.priority == Priority.HIGH) colors.primary else colors.onSurfaceVariant)
    goal.deadline?.let { deadline ->
        val date = deadline.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        val overdue = !goal.isDone && date.isBefore(LocalDate.now())
        val label = if (overdue) "Просрочена" else "Срок"
        Text("$label · ${DateFormat.getDateInstance().format(deadline)}",
            style = MaterialTheme.typography.labelMedium,
            color = if (overdue) colors.error else colors.onSurfaceVariant)
    }
}
