package com.jay.sarisaripos.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.data.local.TopItem
import com.jay.sarisaripos.domain.Period
import com.jay.sarisaripos.util.formatPeso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: DashboardViewModel = hiltViewModel()) {
    val period by vm.period.collectAsStateWithLifecycle()
    val report by vm.report.collectAsStateWithLifecycle()
    val lowStock by vm.lowStock.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Dashboard") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Period.entries.forEach { p ->
                        FilterChip(
                            selected = p == period,
                            onClick = { vm.period.value = p },
                            label = { Text(p.label) },
                        )
                    }
                }
            }

            report?.let { r ->
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Sales", formatPeso(r.totals.totalCentavos), Modifier.weight(1f))
                        StatCard("Profit", formatPeso(r.items.profitCentavos), Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Transactions", r.totals.txCount.toString(), Modifier.weight(1f))
                        StatCard("Items sold", r.items.itemsSold.toString(), Modifier.weight(1f))
                    }
                }
                item { Text("Best sellers", style = MaterialTheme.typography.titleMedium) }
                if (r.top.isEmpty()) {
                    item { Text("No sales yet for this period.") }
                } else {
                    items(r.top) { TopItemRow(it) }
                }
            }

            item { Text("Low stock (${lowStock.size})", style = MaterialTheme.typography.titleMedium) }
            if (lowStock.isEmpty()) {
                item { Text("All items are well stocked.") }
            } else {
                items(lowStock, key = { it.id }) { LowStockRow(it) }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun TopItemRow(item: TopItem) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.bodyLarge)
            Text("${item.qty} sold", style = MaterialTheme.typography.bodySmall)
        }
        Text(formatPeso(item.revenueCentavos), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LowStockRow(p: Product) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(p.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            "${p.stockQty} ${p.unit} left",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}
