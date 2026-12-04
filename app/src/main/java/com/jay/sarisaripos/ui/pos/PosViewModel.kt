package com.jay.sarisaripos.ui.pos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.data.repo.ProductRepository
import com.jay.sarisaripos.data.repo.SaleRepository
import com.jay.sarisaripos.domain.Cart
import com.jay.sarisaripos.util.formatPeso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PosViewModel @Inject constructor(
    productRepo: ProductRepository,
    private val saleRepo: SaleRepository,
) : ViewModel() {
    val query = MutableStateFlow("")

    val products: StateFlow<List<Product>> = query
        .flatMapLatest { productRepo.observe(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart

    /** One-shot message shown as a snackbar, cleared by the screen after showing. */
    var message by mutableStateOf<String?>(null)

    fun add(p: Product) = _cart.update { it.add(p) }
    fun increment(id: Long) = _cart.update { it.increment(id) }
    fun decrement(id: Long) = _cart.update { it.decrement(id) }
    fun clear() { _cart.value = Cart() }

    fun checkout() {
        val c = _cart.value
        if (c.isEmpty) return
        viewModelScope.launch {
            try {
                saleRepo.checkout(c)
                _cart.value = Cart()
                message = "Sale saved: ${formatPeso(c.totalCentavos)}"
            } catch (e: Exception) {
                message = "Could not save the sale. Please try again."
            }
        }
    }
}
