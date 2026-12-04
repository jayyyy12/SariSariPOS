package com.jay.sarisaripos.ui.pos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.domain.Cart
import com.jay.sarisaripos.util.formatPeso
import com.jay.sarisaripos.util.parsePesoToCentavos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(vm: PosViewModel = hiltViewModel()) {
    val products by vm.products.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showPay by remember { mutableStateOf(false) }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.message = null
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sell") }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                label = { Text("Search item") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (products.isEmpty()) {
                Text(
                    if (query.isBlank()) "No products yet. Add items in the Inventory tab." else "No match.",
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f).padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(products, key = { it.id }) { p -> ProductTile(p) { vm.add(p) } }
            }
            if (!cart.isEmpty) {
                CartPanel(cart, vm::increment, vm::decrement, vm::clear) { showPay = true }
            }
        }
    }

    if (showPay) {
        PayDialog(
            total = cart.totalCentavos,
            onDismiss = { showPay = false },
            onConfirm = { showPay = false; vm.checkout() },
        )
    }
}

@Composable
private fun ProductTile(p: Product, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${p.stockQty} ${p.unit} left",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (p.isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(formatPeso(p.priceCentavos), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CartPanel(
    cart: Cart,
    onInc: (Long) -> Unit,
    onDec: (Long) -> Unit,
    onClear: () -> Unit,
    onCharge: () -> Unit,
) {
    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LazyColumn(Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(cart.lines, key = { it.productId }) { line ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(line.name, style = MaterialTheme.typography.bodyLarge)
                            Text("${formatPeso(line.priceCentavos)} each", style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(
                            onClick = { onDec(line.productId) },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(36.dp),
                        ) { Text("−") }
                        Text("${line.qty}", Modifier.padding(horizontal = 12.dp))
                        OutlinedButton(
                            onClick = { onInc(line.productId) },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(36.dp),
                        ) { Text("+") }
                        Text(
                            formatPeso(line.subtotalCentavos),
                            modifier = Modifier.width(84.dp),
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total (${cart.itemCount} items)", style = MaterialTheme.typography.titleMedium)
                Text(formatPeso(cart.totalCentavos), style = MaterialTheme.typography.titleLarge)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onClear) { Text("Clear") }
                Button(onClick = onCharge, modifier = Modifier.weight(1f)) { Text("Charge") }
            }
        }
    }
}

@Composable
private fun PayDialog(total: Long, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    var cash by remember { mutableStateOf("") }
    // Blank means exact payment.
    val received = if (cash.isBlank()) total else parsePesoToCentavos(cash)
    val change = received?.minus(total)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Total ${formatPeso(total)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cash,
                    onValueChange = { cash = it },
                    label = { Text("Cash received (blank = exact)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(100, 500, 1000).forEach { amount ->
                        OutlinedButton(
                            onClick = { cash = amount.toString() },
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("₱$amount") }
                    }
                }
                Text(
                    when {
                        change == null -> "Invalid amount"
                        change < 0 -> "Short by ${formatPeso(-change)}"
                        else -> "Change: ${formatPeso(change)}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = change != null && change >= 0) { Text("Confirm sale") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
