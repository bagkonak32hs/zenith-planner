@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.selcuk.zenithplanner.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.selcuk.zenithplanner.R
import com.selcuk.zenithplanner.data.FinanceEntryEntity
import com.selcuk.zenithplanner.subscription.FREE_FINANCE_LIMIT
import com.selcuk.zenithplanner.ui.theme.PlannerBlack
import com.selcuk.zenithplanner.ui.theme.PlannerGold
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val IncomeColor = Color(0xFF617462)
private val ExpenseColor = Color(0xFF8E4B4B)

@Composable
internal fun FinanceScreen(viewModel: PlannerViewModel, onUpgrade: () -> Unit) {
    val allEntries by viewModel.financeEntries.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val context = LocalContext.current
    val atLimit = !isPro && allEntries.size >= FREE_FINANCE_LIMIT
    var month by remember { mutableStateOf<YearMonth?>(YearMonth.now()) }
    var showSheet by remember { mutableStateOf(false) }

    val entries = remember(allEntries, month) {
        val m = month
        if (m == null) allEntries else allEntries.filter { it.date.startsWith(m.toString()) }
    }
    val income = entries.filter { it.type == "income" }.sumOf { it.amount }
    val expense = entries.filter { it.type == "expense" }.sumOf { it.amount }
    val monthLabel = month?.let { it.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + it.year }
        ?: stringResource(R.string.all_months)

    ScreenColumn(title = stringResource(R.string.finance), subtitle = stringResource(R.string.balance) + ": " + money(income - expense)) {
        // Month selector
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { month = (month ?: YearMonth.now()).minusMonths(1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = stringResource(R.string.previous_month))
            }
            Text(
                monthLabel,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { month = (month ?: YearMonth.now()).plusMonths(1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = stringResource(R.string.next_month))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = month == YearMonth.now(),
                onClick = { month = YearMonth.now() },
                label = { Text(stringResource(R.string.this_month)) }
            )
            FilterChip(
                selected = month == null,
                onClick = { month = null },
                label = { Text(stringResource(R.string.all_months)) }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FinanceMetric(stringResource(R.string.income), income, IncomeColor, Modifier.weight(1f))
            FinanceMetric(stringResource(R.string.expense), expense, ExpenseColor, Modifier.weight(1f))
            FinanceMetric(stringResource(R.string.balance), income - expense, PlannerBlack, Modifier.weight(1f))
        }

        CategoryBreakdown(entries.filter { it.type == "expense" })

        if (atLimit) {
            ProLimitBanner(
                message = stringResource(R.string.pro_limit_finance, FREE_FINANCE_LIMIT),
                onUpgrade = onUpgrade
            )
        } else {
            Button(onClick = { showSheet = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.add_transaction))
            }
        }
        if (allEntries.isNotEmpty()) {
            OutlinedButton(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "zenith-finance.csv")
                        putExtra(Intent.EXTRA_TEXT, entries.toCsv())
                    }
                    context.startActivity(Intent.createChooser(send, null))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.export_csv))
            }
        }

        if (entries.isEmpty()) {
            EmptyState(stringResource(R.string.no_finance))
        } else {
            ResponsiveGrid(
                maxColumns = 2,
                items = entries.map { entry ->
                    @Composable { FinanceEntryRow(entry, onDelete = { viewModel.deleteFinanceEntry(entry.id) }) }
                }
            )
        }
    }

    if (showSheet) {
        AddTransactionSheet(
            onDismiss = { showSheet = false },
            onSave = { title, category, amount, type ->
                viewModel.addFinanceEntry(title, category, amount, type)
                showSheet = false
            }
        )
    }
}

@Composable
private fun AddTransactionSheet(onDismiss: () -> Unit, onSave: (String, String, Double, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("expense") }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(stringResource(R.string.add_transaction))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = type == "expense", onClick = { type = "expense" }, label = { Text(stringResource(R.string.expense)) })
                FilterChip(selected = type == "income", onClick = { type = "income" }, label = { Text(stringResource(R.string.income)) })
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                placeholder = { Text(stringResource(R.string.amount)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(stringResource(R.string.title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                placeholder = { Text(stringResource(R.string.category)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = {
                        val amount = parseAmount(amountText)
                        if (amount != null && amount > 0.0) onSave(title, category, amount, type)
                    },
                    enabled = (parseAmount(amountText) ?: 0.0) > 0.0,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.add)) }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CategoryBreakdown(expenses: List<FinanceEntryEntity>) {
    if (expenses.isEmpty()) return
    val total = expenses.sumOf { it.amount }
    val byCategory = expenses.groupBy { it.category }
        .map { it.key to it.value.sumOf { e -> e.amount } }
        .sortedByDescending { it.second }
        .take(6)
    PlannerCard {
        SectionHeader(stringResource(R.string.by_category))
        byCategory.forEach { (name, amount) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, style = MaterialTheme.typography.bodyMedium)
                    Text(money(amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(
                    progress = { if (total > 0) (amount / total).toFloat() else 0f },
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

@Composable
private fun FinanceMetric(label: String, amount: Double, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = Color(0xFFE8DBC0), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            Text(
                money(amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FinanceEntryRow(entry: FinanceEntryEntity, onDelete: () -> Unit) {
    PlannerCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(entry.title, fontWeight = FontWeight.SemiBold)
                Text(
                    "${entry.category} • ${entry.date}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = (if (entry.type == "income") "+" else "-") + money(entry.amount),
                color = if (entry.type == "income") IncomeColor else ExpenseColor,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun List<FinanceEntryEntity>.toCsv(): String = buildString {
    appendLine("date,type,category,title,amount")
    this@toCsv.forEach { e ->
        fun q(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
        appendLine("${e.date},${e.type},${q(e.category)},${q(e.title)},${e.amount}")
    }
}
