@file:OptIn(ExperimentalLayoutApi::class)

package com.selcuk.zenithplanner.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selcuk.zenithplanner.R
import com.selcuk.zenithplanner.ui.theme.PlannerGold
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private data class DayStat(val date: LocalDate, val taskRate: Float, val habitRate: Float, val tasksDone: Int)

@Composable
internal fun StatsScreen(viewModel: PlannerViewModel) {
    val allTasks by viewModel.allTasks.collectAsState()
    val logs by viewModel.allHabitLogs.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val streaks by viewModel.habitStreaks.collectAsState()

    val stats = remember(allTasks, logs, habits) {
        val today = LocalDate.now()
        (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = date.toString()
            val dayTasks = allTasks.filter { it.date == key && it.title.isNotBlank() }
            val done = dayTasks.count { it.isDone }
            val habitsDone = logs.count { it.date == key && it.isDone && habits.any { h -> h.id == it.habitId } }
            DayStat(
                date = date,
                taskRate = if (dayTasks.isEmpty()) 0f else done.toFloat() / dayTasks.size,
                habitRate = if (habits.isEmpty()) 0f else habitsDone.toFloat() / habits.size,
                tasksDone = done
            )
        }
    }
    val hasData = stats.any { it.taskRate > 0f || it.habitRate > 0f }
    val taskAvg = stats.map { it.taskRate }.averageOrZero()
    val habitAvg = stats.map { it.habitRate }.averageOrZero()
    val bestStreak = streaks.values.maxOrNull() ?: 0
    val totalDone = allTasks.count { it.isDone && it.title.isNotBlank() }
    val labels = stats.map { it.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }

    ScreenColumn(title = stringResource(R.string.stats), subtitle = stringResource(R.string.last_7_days)) {
        ResponsiveGrid(
            items = listOf<@Composable () -> Unit>(
                @Composable { MetricCard(stringResource(R.string.task_rate), taskAvg, "${(taskAvg * 100).roundToInt()}%") },
                @Composable { MetricCard(stringResource(R.string.habit_rate), habitAvg, "${(habitAvg * 100).roundToInt()}%") },
                @Composable { MetricCard(stringResource(R.string.best_streak), (bestStreak / 30f), "$bestStreak") },
                @Composable { MetricCard(stringResource(R.string.tasks_completed_total), (totalDone / 100f), "$totalDone") }
            ),
            maxColumns = 2
        )
        if (!hasData) {
            EmptyState(stringResource(R.string.no_data_yet))
        }
        PlannerCard {
            SectionHeader(stringResource(R.string.task_rate))
            BarChart(values = stats.map { it.taskRate }, labels = labels)
        }
        PlannerCard {
            SectionHeader(stringResource(R.string.habit_rate))
            BarChart(values = stats.map { it.habitRate }, labels = labels)
        }
        if (habits.isNotEmpty()) {
            PlannerCard {
                SectionHeader(stringResource(R.string.habits))
                val from = LocalDate.now().minusDays(6).toString()
                habits.forEach { habit ->
                    val count = logs.count { it.habitId == habit.id && it.isDone && it.date >= from }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(habit.name)
                            Text("$count/7", fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(
                            progress = { count / 7f },
                            color = PlannerGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarChart(values: List<Float>, labels: List<String>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        values.forEachIndexed { index, value ->
            val animated by animateFloatAsState(value.coerceIn(0f, 1f), label = "bar")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animated.coerceAtLeast(0.02f))
                            .clip(RoundedCornerShape(8.dp))
                            .background(PlannerGold)
                    )
                }
                Text(
                    labels.getOrElse(index) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
