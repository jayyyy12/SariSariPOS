package com.jay.sarisaripos.ui.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(onDone: () -> Unit, vm: ProductEditViewModel = hiltViewModel()) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isNew) "Add product" else "Edit product") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!vm.isNew) IconButton(onClick = { vm.delete(onDone) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete product")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            val number = KeyboardOptions(keyboardType = KeyboardType.Number)

            OutlinedTextField(vm.name, { vm.name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.barcode, { vm.barcode = it }, label = { Text("Barcode (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(vm.cost, { vm.cost = it }, label = { Text("Cost (₱)") }, keyboardOptions = decimal, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(vm.markupPercent, { vm.markupPercent = it }, label = { Text("Markup %") }, keyboardOptions = decimal, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = vm::applyMarkup, modifier = Modifier.padding(top = 8.dp)) { Text("Set price") }
            }

            OutlinedTextField(vm.price, { vm.price = it }, label = { Text("Selling price (₱)") }, keyboardOptions = decimal, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(vm.stock, { vm.stock = it }, label = { Text("Stock") }, keyboardOptions = number, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(vm.unit, { vm.unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(vm.lowStock, { vm.lowStock = it }, label = { Text("Low at") }, keyboardOptions = number, singleLine = true, modifier = Modifier.weight(1f))
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { vm.save(onDone) }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
        }
    }
}
