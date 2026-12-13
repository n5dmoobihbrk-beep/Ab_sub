package com.example.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.model.CurrencyMode
import com.example.data.model.DigitalProduct
import com.example.data.model.PaymentMethod
import com.example.data.model.PlanOption
import com.example.data.model.ProductCatalog
import com.example.data.model.ProductCategory
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CheckoutFormState(
    val customerName: String = "",
    val activationEmail: String = "",
    val whatsappNumber: String = "",
    val selectedPayment: PaymentMethod = PaymentMethod.BARIDIMOB,
    val promoInput: String = "",
    val appliedPromoCode: String? = null,
    val discountPercent: Int = 0,
    val promoMessage: String? = null,
    val isPromoError: Boolean = false,
    val validationError: String? = null
)

data class StoreUiState(
    val products: List<DigitalProduct> = ProductCatalog.products,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val currencyMode: CurrencyMode = CurrencyMode.DZD,
    val darkTheme: Boolean = true,
    val cartItems: List<CartItemEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val checkoutForm: CheckoutFormState = CheckoutFormState(),
    val lastPlacedOrderCode: String? = null
) {
    val filteredProducts: List<DigitalProduct>
        get() = products.filter { product ->
            val matchesCategory =
                selectedCategory == ProductCategory.ALL || product.category == selectedCategory
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                product.name.contains(query, ignoreCase = true) ||
                product.subtitleAr.contains(query, ignoreCase = true) ||
                product.descriptionAr.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

    val cartItemCount: Int get() = cartItems.sumOf { it.quantity }

    val subtotalDzd: Int get() = cartItems.sumOf { it.priceDzd * it.quantity }
    val subtotalUsd: Double get() = cartItems.sumOf { it.priceUsd * it.quantity }

    val discountDzd: Int
        get() = ((subtotalDzd * checkoutForm.discountPercent) / 100.0).roundToInt()

    val discountUsd: Double
        get() = (subtotalUsd * checkoutForm.discountPercent) / 100.0

    val totalDzd: Int get() = (subtotalDzd - discountDzd).coerceAtLeast(0)
    val totalUsd: Double get() = (subtotalUsd - discountUsd).coerceAtLeast(0.0)
}

class StoreViewModel(
    private val repository: StoreRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _currencyMode = MutableStateFlow(CurrencyMode.DZD)
    private val _darkTheme = MutableStateFlow(true)
    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    private val _lastPlacedOrderCode = MutableStateFlow<String?>(null)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<StoreUiState> = combine(
        _selectedCategory,
        _searchQuery,
        _currencyMode,
        _darkTheme,
        repository.cartItems,
        repository.orders,
        repository.favoriteIds,
        _checkoutForm,
        _lastPlacedOrderCode
    ) { values ->
        val category = values[0] as ProductCategory
        val query = values[1] as String
        val currency = values[2] as CurrencyMode
        val isDark = values[3] as Boolean
        @Suppress("UNCHECKED_CAST")
        val cart = values[4] as List<CartItemEntity>
        @Suppress("UNCHECKED_CAST")
        val orders = values[5] as List<OrderEntity>
        @Suppress("UNCHECKED_CAST")
        val favorites = values[6] as List<String>
        val checkout = values[7] as CheckoutFormState
        val lastCode = values[8] as String?

        StoreUiState(
            products = repository.getProducts(),
            selectedCategory = category,
            searchQuery = query,
            currencyMode = currency,
            darkTheme = isDark,
            cartItems = cart,
            orders = orders,
            favoriteIds = favorites.toSet(),
            checkoutForm = checkout,
            lastPlacedOrderCode = lastCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StoreUiState()
    )

    fun selectCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleCurrency() {
        _currencyMode.update {
            if (it == CurrencyMode.DZD) CurrencyMode.USD else CurrencyMode.DZD
        }
    }

    fun toggleTheme() {
        _darkTheme.update { !it }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val isFav = uiState.value.favoriteIds.contains(productId)
            repository.toggleFavorite(productId, isFav)
            _snackbarMessage.value = if (isFav) {
                "تمت الإزالة من المفضلة"
            } else {
                "تم الحفظ في المفضلة"
            }
        }
    }

    fun addToCart(product: DigitalProduct, plan: PlanOption, showMessage: Boolean = true) {
        viewModelScope.launch {
            repository.addToCart(product, plan)
            if (showMessage) {
                _snackbarMessage.value = "تمت إضافة ${product.name} (${plan.durationLabelAr}) إلى السلة"
            }
        }
    }

    fun updateCartQuantity(itemId: Int, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateQuantity(itemId, newQuantity)
        }
    }

    fun removeFromCart(itemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(itemId)
        }
    }

    fun updateCustomerName(value: String) {
        _checkoutForm.update { it.copy(customerName = value, validationError = null) }
    }

    fun updateActivationEmail(value: String) {
        _checkoutForm.update { it.copy(activationEmail = value, validationError = null) }
    }

    fun updateWhatsappNumber(value: String) {
        _checkoutForm.update { it.copy(whatsappNumber = value, validationError = null) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _checkoutForm.update { it.copy(selectedPayment = method) }
    }

    fun updatePromoInput(value: String) {
        _checkoutForm.update {
            it.copy(promoInput = value, promoMessage = null, isPromoError = false)
        }
    }

    fun applyPromoCode() {
        val code = _checkoutForm.value.promoInput.trim().uppercase()
        when (code) {
            "ABSUB10" -> _checkoutForm.update {
                it.copy(
                    appliedPromoCode = code,
                    discountPercent = 10,
                    promoMessage = "تم تطبيق كود ABSUB10 (خصم 10%)",
                    isPromoError = false
                )
            }
            "PRO20" -> _checkoutForm.update {
                it.copy(
                    appliedPromoCode = code,
                    discountPercent = 20,
                    promoMessage = "تم تطبيق كود PRO20 (خصم 20%)",
                    isPromoError = false
                )
            }
            "" -> _checkoutForm.update {
                it.copy(
                    appliedPromoCode = null,
                    discountPercent = 0,
                    promoMessage = "أدخل كود خصم مثل ABSUB10",
                    isPromoError = true
                )
            }
            else -> _checkoutForm.update {
                it.copy(
                    appliedPromoCode = null,
                    discountPercent = 0,
                    promoMessage = "كود الخصم غير صالح. جرب ABSUB10",
                    isPromoError = true
                )
            }
        }
    }

    fun submitOrder(onSuccess: (String) -> Unit) {
        val state = uiState.value
        val form = state.checkoutForm

        if (state.cartItems.isEmpty()) {
            _checkoutForm.update { it.copy(validationError = "سلة المشتريات فارغة") }
            return
        }
        val cleanName = form.customerName.trim()
        val cleanEmail = form.activationEmail.trim()
        val cleanPhone = form.whatsappNumber.trim()

        if (cleanName.length < 2) {
            _checkoutForm.update { it.copy(validationError = "يرجى إدخال الاسم الكامل") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _checkoutForm.update {
                it.copy(validationError = "يرجى إدخال بريد إلكتروني صحيح للتفعيل")
            }
            return
        }
        if (cleanPhone.length < 8) {
            _checkoutForm.update {
                it.copy(validationError = "يرجى إدخال رقم واتساب صحيح للتواصل")
            }
            return
        }

        val orderCode = "AB-${(1000..9999).random()}"
        val summary = state.cartItems.joinToString(" • ") { item ->
            "${item.productName} (${item.planLabel}) ×${item.quantity}"
        }

        val order = OrderEntity(
            orderCode = orderCode,
            itemsSummary = summary,
            totalDzd = state.totalDzd,
            totalUsd = state.totalUsd,
            currencyCode = state.currencyMode.name,
            customerName = cleanName,
            activationEmail = cleanEmail,
            whatsappNumber = cleanPhone,
            paymentMethod = form.selectedPayment.titleAr,
            promoCode = form.appliedPromoCode,
            status = "قيد المراجعة والتفعيل"
        )

        viewModelScope.launch {
            repository.placeOrder(order)
            _lastPlacedOrderCode.value = orderCode
            _checkoutForm.update {
                CheckoutFormState(
                    customerName = cleanName,
                    activationEmail = cleanEmail,
                    whatsappNumber = cleanPhone,
                    selectedPayment = form.selectedPayment
                )
            }
            _snackbarMessage.value = "تم استلام الطلب $orderCode بنجاح"
            onSuccess(orderCode)
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        val nextStatus = when (order.status) {
            "قيد المراجعة والتفعيل" -> "جاري التفعيل"
            "جاري التفعيل" -> "مفعّل بنجاح"
            else -> "مفعّل بنجاح"
        }
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, nextStatus)
        }
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrderCode.value = null
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    companion object {
        fun factory(repository: StoreRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StoreViewModel(repository) as T
                }
            }
        }
    }
}
