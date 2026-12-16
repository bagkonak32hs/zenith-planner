@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.selcuk.zenithplanner.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.selcuk.zenithplanner.R
import com.selcuk.zenithplanner.data.ScheduleEntryEntity
import com.selcuk.zenithplanner.data.TaskEntity
import com.selcuk.zenithplanner.ui.theme.PlannerGold
import java.time.LocalDate

@Composable
internal fun DailyPlannerScreen(viewModel: PlannerViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val dailyPlan by viewModel.dailyPlan.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val schedule by viewModel.schedule.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val habitLogs by viewModel.habitLogs.collectAsState()
    val doneHabitIds = habitLogs.filter { it.isDone }.map { it.habitId }.toSet()
    val context = LocalContext.current
    val movedTemplate = stringResource(R.string.carried_over)
    val wide = LocalConfiguration.current.screenWidthDp >= 840

    val tasksCard: @Composable () -> Unit = {
        PlannerCard {
            SectionHeader(stringResource(R.string.top_three_tasks))
            tasks.take(3).forEach { task ->
                TaskRow(
                    task = task,
                    onDone = { viewModel.updateTaskDone(task.id, it) },
                    onTitle = { viewModel.updateTaskTitle(task.id, it) },
                    onPriority = { viewModel.updateTaskPriority(task.id, (task.priority + 1) % 3) },
                    onDelete = null
                )
            }
            val extra = tasks.drop(3)
            if (extra.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                SectionHeader(stringResource(R.string.extra_tasks))
                extra.forEach { task ->
                    TaskRow(
                        task = task,
                        onDone = { viewModel.updateTaskDone(task.id, it) },
                        onTitle = { viewModel.updateTaskTitle(task.id, it) },
                        onPriority = { viewModel.updateTaskPriority(task.id, (task.priority + 1) % 3) },
                        onDelete = { viewModel.deleteTask(task.id) }
                    )
                }
            }
            AddTaskRow(onAdd = { title -> viewModel.addTask(title, 0) })
            OutlinedButton(
                onClick = {
                    viewModel.carryOverToTomorrow { count ->
                        Toast.makeText(context, movedTemplate.format(count), Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.EventRepeat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.carry_over))
            }
        }
    }
    val habitsCard: @Composable () -> Unit = {
        PlannerCard {
            SectionHeader(stringResource(R.string.habits_today))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                habits.forEach { habit ->
                    FilterChip(
                        selected = habit.id in doneHabitIds,
                        onClick = { viewModel.setHabitDone(habit.id, habit.id !in doneHabitIds) },
                        label = { Text(habit.name) },
                        leadingIcon = { Icon(habitIcon(habit), contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        }
    }
    val scheduleCard: @Composable () -> Unit = {
        PlannerCard {
            SectionHeader(stringResource(R.string.hourly_schedule))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                schedule.forEach { entry ->
                    ScheduleRow(entry = entry, onChange = { viewModel.updateScheduleTitle(entry.id, it) })
                }
            }
        }
    }
    val notesCard: @Composable () -> Unit = {
        PlannerCard {
            SectionHeader(stringResource(R.string.daily_notes))
            OutlinedTextField(
                value = dailyPlan?.notes.orEmpty(),
                onValueChange = viewModel::updateNotes,
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.note_body)) }
            )
            Spacer(Modifier.height(12.dp))
            SectionHeader(stringResource(R.string.reflection_question))
            OutlinedTextField(
                value = dailyPlan?.reflection.orEmpty(),
                onValueChange = viewModel::updateReflection,
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    ScreenColumn(title = stringResource(R.string.daily_planner), subtitle = selectedDate.longLabel()) {
        DayNavigator(
            date = selectedDate,
            onChange = viewModel::selectDate
        )
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    tasksCard(); habitsCard(); notesCard()
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    scheduleCard()
                }
            }
        } else {
            tasksCard(); habitsCard(); scheduleCard(); notesCard()
        }
    }
}

@Composable
private fun DayNavigator(date: LocalDate, onChange: (LocalDate) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = { onChange(date.minusDays(1)) }) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = stringResource(R.string.previous_day))
        }
        TextButton(onClick = { onChange(LocalDate.now()) }, modifier = Modifier.weight(1f)) {
            Text(
                text = if (date == LocalDate.now()) stringResource(R.string.today) else date.longLabel(),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
        }
        IconButton(onClick = { onChange(date.plusDays(1)) }) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = stringResource(R.string.next_day))
        }
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    onDone: (Boolean) -> Unit,
    onTitle: (String) -> Unit,
    onPriority: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = task.isDone, onCheckedChange = onDone)
        OutlinedTextField(
            value = task.title,
            onValueChange = onTitle,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
            ),
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.title)) }
        )
        val label = stringResource(R.string.priority)
        IconButton(onClick = onPriority) {
            Icon(
                Icons.Outlined.Flag,
                contentDescription = label,
                tint = if (task.priority == 0) MaterialTheme.colorScheme.outline else priorityColor(task.priority)
            )
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AddTaskRow(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.add_task)) }
        )
        IconButton(
            onClick = {
                if (text.isNotBlank()) {
                    onAdd(text)
                    text = ""
                }
            }
        ) {
            Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.add_task), tint = PlannerGold)
        }
    }
}

@Composable
private fun ScheduleRow(entry: ScheduleEntryEntity, onChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "%02d:00".format(entry.hour),
            color = PlannerGold,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(64.dp)
        )
        OutlinedTextField(
            value = entry.title,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.title)) }
        )
    }
}
