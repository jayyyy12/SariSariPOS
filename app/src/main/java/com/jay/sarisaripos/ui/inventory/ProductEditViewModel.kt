package com.jay.sarisaripos.ui.inventory

import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.data.repo.ProductRepository
import com.jay.sarisaripos.util.parsePesoToCentavos
import com.jay.sarisaripos.util.priceWithMarkup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: ProductRepository,
) : ViewModel() {
    private val productId: Long = savedStateHandle.get<Long>("productId") ?: -1L
    private var existing: Product? = null
    val isNew = productId == -1L

    var name by mutableStateOf("")
    var barcode by mutableStateOf("")
    var cost by mutableStateOf("")
    var price by mutableStateOf("")
    var markupPercent by mutableStateOf("20")
    var stock by mutableStateOf("0")
    var unit by mutableStateOf("pc")
    var lowStock by mutableStateOf("5")
    var error by mutableStateOf<String?>(null)

    init {
        if (!isNew) viewModelScope.launch {
            repo.get(productId)?.let { p ->
                existing = p
                name = p.name
                barcode = p.barcode.orEmpty()
                cost = "%.2f".format(p.costCentavos / 100.0)
                price = "%.2f".format(p.priceCentavos / 100.0)
                stock = p.stockQty.toString()
                unit = p.unit
                lowStock = p.lowStockThreshold.toString()
            }
        }
    }

    /** Same idea the receipt scanner will use: cost + markup -> suggested selling price. */
    fun applyMarkup() {
        val c = parsePesoToCentavos(cost) ?: return
        val m = markupPercent.toDoubleOrNull() ?: return
        price = "%.2f".format(priceWithMarkup(c, m) / 100.0)
    }

    fun save(onDone: () -> Unit) {
        val costC = parsePesoToCentavos(cost)
        val priceC = parsePesoToCentavos(price)
        val stockQty = stock.toIntOrNull()
        when {
            name.isBlank() -> error = "Enter a product name"
            costC == null -> error = "Enter a valid cost"
            priceC == null -> error = "Enter a valid selling price"
            stockQty == null || stockQty < 0 -> error = "Enter a valid stock quantity"
            else -> viewModelScope.launch {
                val product = (existing ?: Product(name = "", costCentavos = 0, priceCentavos = 0, stockQty = 0)).copy(
                    name = name.trim(),
                    barcode = barcode.trim().ifBlank { null },
                    costCentavos = costC,
                    priceCentavos = priceC,
                    stockQty = stockQty,
                    unit = unit.trim().ifBlank { "pc" },
                    lowStockThreshold = lowStock.toIntOrNull() ?: 5,
                )
                try {
                    if (isNew) repo.add(product) else repo.update(product)
                    onDone()
                } catch (e: SQLiteConstraintException) {
                    error = "That barcode is already used by another product"
                }
            }
        }
    }

    fun delete(onDone: () -> Unit) {
        val p = existing ?: return
        viewModelScope.launch { repo.delete(p); onDone() }
    }
}
