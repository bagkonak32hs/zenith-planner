@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.selcuk.zenithplanner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selcuk.zenithplanner.R
import com.selcuk.zenithplanner.ui.theme.PlannerGold
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun CalendarScreen(viewModel: PlannerViewModel, onOpenDay: () -> Unit) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val dailyPlan by viewModel.dailyPlan.collectAsState()
    val activeDates by viewModel.activeDates.collectAsState()
    var month by remember(selectedDate.year, selectedDate.monthValue) { mutableStateOf(YearMonth.from(selectedDate)) }
    val days = remember(month) { month.calendarCells() }
    val weekdays = remember { weekdayLabels() }
    val wide = LocalConfiguration.current.screenWidthDp >= 840
    val monthTitle = month.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + month.year

    val calendarCard: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            PlannerCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = stringResource(R.string.previous_month))
                    }
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { month = month.plusMonths(1) }) {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = stringResource(R.string.next_month))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = { month = YearMonth.now() }) { Text(stringResource(R.string.today)) }
                }
                Row(Modifier.fillMaxWidth()) {
                    weekdays.forEach {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                // Plain rows (instead of a fixed-height grid) so the calendar scales on any screen size.
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    days.chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            week.forEach { date ->
                                Box(Modifier.weight(1f)) {
                                    CalendarDayCell(
                                        date = date,
                                        selectedDate = selectedDate,
                                        currentMonth = month,
                                        hasActiveTasks = date.toString() in activeDates,
                                        onSelect = {
                                            viewModel.selectDate(it)
                                            onOpenDay()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    val detailCard: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            PlannerCard {
                SectionHeader(selectedDate.longLabel())
                tasks.take(3).forEach { task ->
                    Text("• " + task.title.ifBlank { stringResource(R.string.top_three_tasks) })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    dailyPlan?.notes?.ifBlank { stringResource(R.string.daily_notes) } ?: stringResource(R.string.daily_notes),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    ScreenColumn(title = stringResource(R.string.calendar), subtitle = monthTitle) {
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                calendarCard(Modifier.weight(1.4f))
                detailCard(Modifier.weight(1f))
            }
        } else {
            calendarCard(Modifier.fillMaxWidth().widthIn(max = 640.dp))
            detailCard(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    selectedDate: LocalDate,
    currentMonth: YearMonth,
    hasActiveTasks: Boolean,
    onSelect: (LocalDate) -> Unit
) {
    val isSelected = date == selectedDate
    val isCurrentMonth = date.month == currentMonth.month
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = { onSelect(date) },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) scheme.inverseSurface else scheme.surface,
        contentColor = if (isSelected) scheme.inverseOnSurface else scheme.onSurface,
        border = if (date == LocalDate.now()) BorderStroke(1.dp, PlannerGold) else null,
        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = date.dayOfMonth.toString(),
                    fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrentMonth || isSelected) androidx.compose.ui.graphics.Color.Unspecified else scheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                if (hasActiveTasks) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) scheme.inverseOnSurface else PlannerGold)
                    )
                }
            }
        }
    }
}
