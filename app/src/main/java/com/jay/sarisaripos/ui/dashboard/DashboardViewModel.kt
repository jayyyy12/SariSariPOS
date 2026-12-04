package com.jay.sarisaripos.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.data.repo.ProductRepository
import com.jay.sarisaripos.data.repo.Report
import com.jay.sarisaripos.data.repo.ReportRepository
import com.jay.sarisaripos.domain.Period
import com.jay.sarisaripos.domain.rangeFor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    reports: ReportRepository,
    products: ProductRepository,
) : ViewModel() {
    val period = MutableStateFlow(Period.TODAY)

    val report: StateFlow<Report?> = period
        .flatMapLatest { reports.observe(rangeFor(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val lowStock: StateFlow<List<Product>> = products.observeLowStock()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
