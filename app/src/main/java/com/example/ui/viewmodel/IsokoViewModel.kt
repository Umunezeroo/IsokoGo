package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.model.CartLine
import com.example.data.model.DeliveryAddress
import com.example.data.model.DeliveryMode
import com.example.data.model.DeliveryQuote
import com.example.data.model.GroceryOrder
import com.example.data.model.GroceryProduct
import com.example.data.model.LocalStore
import com.example.data.model.PaymentMethod
import com.example.data.model.RwandaCity
import com.example.data.model.StoreCategory
import com.example.data.repository.IsokoRepository
import com.example.i18n.UiText
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val storeId: String? = null,
    val quantities: Map<String, Int> = emptyMap(),
    val selectedPayment: PaymentMethod = PaymentMethod.MTN_MOMO,
    val selectedDeliveryMode: DeliveryMode = DeliveryMode.EXPRESS,
    val deliveryNote: String = ""
) {
    val totalItemCount: Int get() = quantities.values.sum()
    val store: LocalStore? get() = storeId?.let { RwandaGroceryCatalog.getStoreById(it) }
    val lines: List<CartLine>
        get() {
            val id = storeId ?: return emptyList()
            val storeProducts = RwandaGroceryCatalog.getProductsForStore(id).associateBy { it.id }
            return quantities.mapNotNull { (productId, qty) ->
                val product = storeProducts[productId] ?: return@mapNotNull null
                if (qty > 0) CartLine(product, qty) else null
            }
        }
    val subtotalRwf: Long get() = lines.sumOf { it.lineTotalRwf }

    fun deliveryQuote(customerSector: String): DeliveryQuote? {
        val activeStore = store ?: return null
        if (lines.isEmpty()) return null
        return RwandaGroceryCatalog.calculateDeliveryQuote(activeStore, customerSector, selectedDeliveryMode)
    }

    fun deliveryFeeRwf(customerSector: String): Long =
        deliveryQuote(customerSector)?.netFeeRwf ?: 0L

    fun totalRwf(customerSector: String): Long =
        subtotalRwf + deliveryFeeRwf(customerSector)
}

data class SwitchStorePrompt(
    val pendingProduct: GroceryProduct,
    val currentStoreName: String,
    val newStoreName: String
)

class IsokoViewModel(
    private val repository: IsokoRepository,
    private val currentUserId: String
) : ViewModel() {

    private val addressesRetryTrigger = MutableStateFlow(0)
    private val ordersRetryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val addressesState: StateFlow<UiState<List<DeliveryAddress>>> = addressesRetryTrigger
        .flatMapLatest {
            repository.observeAddresses(currentUserId)
                .map<List<DeliveryAddress>, UiState<List<DeliveryAddress>>> { UiState.Success(it) }
                .onStart { emit(UiState.Loading) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing addresses", rootError)
                    emit(UiState.Error(rootError.message ?: ""))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val ordersState: StateFlow<UiState<List<GroceryOrder>>> = ordersRetryTrigger
        .flatMapLatest {
            repository.observeOrders(currentUserId)
                .map<List<GroceryOrder>, UiState<List<GroceryOrder>>> { UiState.Success(it) }
                .onStart { emit(UiState.Loading) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing orders", rootError)
                    emit(UiState.Error(rootError.message ?: ""))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun retryAddresses() {
        addressesRetryTrigger.update { it + 1 }
    }

    fun retryOrders() {
        ordersRetryTrigger.update { it + 1 }
    }

    private val _selectedCityId = MutableStateFlow(RwandaGroceryCatalog.cities.first().id)
    val selectedCityId: StateFlow<String> = _selectedCityId.asStateFlow()

    private val _selectedSector = MutableStateFlow(RwandaGroceryCatalog.cities.first().sectors.first())
    val selectedSector: StateFlow<String> = _selectedSector.asStateFlow()

    private var hasUserSelectedLocation = false
    private var hasSyncedPrimaryAddress = false

    private val _selectedCategory = MutableStateFlow(StoreCategory.ALL)
    val selectedCategory: StateFlow<StoreCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cart = MutableStateFlow(CartUiState())
    val cart: StateFlow<CartUiState> = _cart.asStateFlow()

    private val _purchasedStockCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val purchasedStockCounts: StateFlow<Map<String, Int>> = _purchasedStockCounts.asStateFlow()
    private val sessionOrderQuantities = mutableMapOf<String, Map<String, Int>>()

    private val _switchStorePrompt = MutableStateFlow<SwitchStorePrompt?>(null)
    val switchStorePrompt: StateFlow<SwitchStorePrompt?> = _switchStorePrompt.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<UiText?>(null)
    val feedbackMessage: StateFlow<UiText?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            addressesState.collect { state ->
                if (!hasSyncedPrimaryAddress && !hasUserSelectedLocation && state is UiState.Success) {
                    val primary = state.data.firstOrNull { it.primaryAddress } ?: state.data.firstOrNull()
                    if (primary != null) {
                        val matchedCity = RwandaGroceryCatalog.getCityByName(primary.city)
                        _selectedCityId.value = matchedCity.id
                        _selectedSector.value = primary.sector.takeIf { it in matchedCity.sectors }
                            ?: matchedCity.sectors.first()
                    }
                    hasSyncedPrimaryAddress = true
                }
            }
        }
    }

    fun availableStock(product: GroceryProduct): Int {
        val sold = _purchasedStockCounts.value[product.id] ?: 0
        return (product.stockCount - sold).coerceAtLeast(0)
    }

    fun selectCity(city: RwandaCity, sector: String? = null) {
        hasUserSelectedLocation = true
        _selectedCityId.value = city.id
        _selectedSector.value = sector?.takeIf { it in city.sectors } ?: city.sectors.first()
    }

    fun selectSector(sector: String) {
        hasUserSelectedLocation = true
        _selectedSector.value = sector
    }

    fun selectCategory(category: StoreCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addProductToCart(product: GroceryProduct, showAddedFeedback: Boolean = false) {
        val stockLeft = availableStock(product)
        if (stockLeft <= 0) {
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_out_of_stock,
                listOf(UiText.StringRef(product.nameRes))
            )
            return
        }

        val current = _cart.value
        val existingStoreId = current.storeId
        if (existingStoreId != null && existingStoreId != product.storeId && current.quantities.isNotEmpty()) {
            val currentName = RwandaGroceryCatalog.getStoreById(existingStoreId)?.name ?: ""
            val newName = RwandaGroceryCatalog.getStoreById(product.storeId)?.name ?: ""
            _switchStorePrompt.value = SwitchStorePrompt(
                pendingProduct = product,
                currentStoreName = currentName,
                newStoreName = newName
            )
            return
        }

        val currentQty = current.quantities[product.id] ?: 0
        if (currentQty >= stockLeft) {
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_stock_limit,
                listOf(stockLeft, UiText.StringRef(product.nameRes))
            )
            return
        }

        _cart.update { state ->
            val updated = state.quantities.toMutableMap()
            updated[product.id] = currentQty + 1
            state.copy(storeId = product.storeId, quantities = updated)
        }
        if (showAddedFeedback) {
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_added_to_basket,
                listOf(UiText.StringRef(product.nameRes), currentQty + 1)
            )
        }
    }

    fun confirmSwitchStoreCart() {
        val prompt = _switchStorePrompt.value ?: return
        if (availableStock(prompt.pendingProduct) <= 0) {
            _switchStorePrompt.value = null
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_out_of_stock,
                listOf(UiText.StringRef(prompt.pendingProduct.nameRes))
            )
            return
        }
        _cart.update { state ->
            state.copy(
                storeId = prompt.pendingProduct.storeId,
                quantities = mapOf(prompt.pendingProduct.id to 1)
            )
        }
        _feedbackMessage.value = UiText.Resource(
            R.string.msg_started_basket_at,
            listOf(
                prompt.newStoreName.ifBlank { UiText.StringRef(R.string.msg_selected_store_fallback) }
            )
        )
        _switchStorePrompt.value = null
    }

    fun dismissSwitchStorePrompt() {
        _switchStorePrompt.value = null
    }

    fun decrementProductInCart(productId: String) {
        _cart.update { state ->
            val updated = state.quantities.toMutableMap()
            val nextQty = (updated[productId] ?: 0) - 1
            if (nextQty <= 0) updated.remove(productId) else updated[productId] = nextQty
            val nextStore = if (updated.isEmpty()) null else state.storeId
            state.copy(storeId = nextStore, quantities = updated)
        }
    }

    fun clearCart() {
        _cart.update { state ->
            state.copy(storeId = null, quantities = emptyMap(), deliveryNote = "")
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _cart.update { it.copy(selectedPayment = method) }
    }

    fun selectDeliveryMode(mode: DeliveryMode) {
        _cart.update { it.copy(selectedDeliveryMode = mode) }
    }

    fun updateDeliveryNote(note: String) {
        _cart.update { it.copy(deliveryNote = note.take(160)) }
    }

    fun consumeFeedbackMessage() {
        _feedbackMessage.value = null
    }

    fun saveAddress(
        existingId: String?,
        label: String,
        city: String,
        sector: String,
        streetLandmark: String,
        phoneNumber: String,
        deliveryNote: String,
        primaryAddress: Boolean,
        onSaved: () -> Unit
    ) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.saveAddress(
                userId = currentUserId,
                existingId = existingId,
                label = label,
                city = city,
                sector = sector,
                streetLandmark = streetLandmark,
                phoneNumber = phoneNumber,
                deliveryNote = deliveryNote,
                primaryAddress = primaryAddress,
                currentAddresses = currentList
            )
            _isSubmitting.value = false
            result.onSuccess {
                val matchedCity = RwandaGroceryCatalog.getCityByName(city)
                selectCity(matchedCity, sector)
                _feedbackMessage.value = UiText.Resource(
                    if (existingId == null) R.string.msg_address_saved else R.string.msg_address_updated
                )
                onSaved()
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_save_address)
            }
        }
    }

    fun setPrimaryAddress(address: DeliveryAddress) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            val result = repository.setPrimaryAddress(currentUserId, address.id, currentList)
            result.onSuccess {
                val matchedCity = RwandaGroceryCatalog.getCityByName(address.city)
                selectCity(matchedCity, address.sector)
                _feedbackMessage.value = UiText.Resource(
                    R.string.msg_primary_address_set,
                    listOf(address.label, address.city)
                )
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_switch_primary)
            }
        }
    }

    fun deleteAddress(addressId: String) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            val result = repository.deleteAddress(currentUserId, addressId, currentList)
            result.onSuccess {
                _feedbackMessage.value = UiText.Resource(R.string.msg_address_removed)
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_delete_address)
            }
        }
    }

    fun placeOrder(
        deliveryAddressText: String,
        deliveryCity: String,
        deliverySector: String,
        recipientPhone: String,
        productNameResolver: (GroceryProduct) -> String = { it.name },
        unitResolver: (GroceryProduct) -> String = { it.unit },
        onOrderPlaced: (orderId: String) -> Unit
    ) {
        val currentCart = _cart.value
        val store = currentCart.store
        if (store == null || currentCart.lines.isEmpty()) {
            _feedbackMessage.value = UiText.Resource(R.string.msg_basket_empty_order)
            return
        }

        if (!deliveryCity.trim().equals(store.cityName, ignoreCase = true)) {
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_store_city_delivery_mismatch,
                listOf(store.name, store.cityName, store.cityName)
            )
            return
        }

        if (currentCart.subtotalRwf < store.minOrderRwf) {
            val remaining = store.minOrderRwf - currentCart.subtotalRwf
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_min_order_needed,
                listOf(
                    RwandaGroceryCatalog.formatRwf(remaining),
                    store.name,
                    RwandaGroceryCatalog.formatRwf(store.minOrderRwf)
                )
            )
            return
        }

        val outOfStockLine = currentCart.lines.firstOrNull { line ->
            line.quantity > availableStock(line.product)
        }
        if (outOfStockLine != null) {
            _feedbackMessage.value = UiText.Resource(
                R.string.msg_line_stock_left,
                listOf(UiText.StringRef(outOfStockLine.product.nameRes), availableStock(outOfStockLine.product))
            )
            return
        }

        val quote = RwandaGroceryCatalog.calculateDeliveryQuote(
            store = store,
            customerSector = deliverySector,
            mode = currentCart.selectedDeliveryMode
        )

        viewModelScope.launch {
            _isSubmitting.value = true
            val orderedQuantities = currentCart.lines.associate { it.product.id to it.quantity }
            val result = repository.placeOrder(
                userId = currentUserId,
                store = store,
                cartLines = currentCart.lines,
                deliveryAddressText = deliveryAddressText,
                recipientPhone = recipientPhone,
                paymentMethod = currentCart.selectedPayment,
                deliveryQuote = quote,
                deliveryNote = currentCart.deliveryNote,
                productNameResolver = productNameResolver,
                unitResolver = unitResolver
            )
            _isSubmitting.value = false
            result.onSuccess { orderId ->
                sessionOrderQuantities[orderId] = orderedQuantities
                _purchasedStockCounts.update { prev ->
                    val next = prev.toMutableMap()
                    orderedQuantities.forEach { (pid, qty) ->
                        next[pid] = (next[pid] ?: 0) + qty
                    }
                    next
                }
                clearCart()
                _feedbackMessage.value = UiText.Resource(R.string.msg_order_confirmed)
                onOrderPlaced(orderId)
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_place_order)
            }
        }
    }

    fun advanceOrderStatus(order: GroceryOrder) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.advanceOrderStatus(currentUserId, order)
            _isSubmitting.value = false
            result.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_update_status)
            }
        }
    }

    fun cancelOrder(order: GroceryOrder) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.cancelOrder(currentUserId, order)
            _isSubmitting.value = false
            result.onSuccess {
                val restored = sessionOrderQuantities.remove(order.id)
                if (restored != null) {
                    _purchasedStockCounts.update { prev ->
                        val next = prev.toMutableMap()
                        restored.forEach { (pid, qty) ->
                            val updated = ((next[pid] ?: 0) - qty).coerceAtLeast(0)
                            if (updated == 0) next.remove(pid) else next[pid] = updated
                        }
                        next
                    }
                }
                _feedbackMessage.value = UiText.Resource(
                    R.string.msg_order_cancelled,
                    listOf(order.orderNumber)
                )
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_cancel_order)
            }
        }
    }

    fun rateOrder(order: GroceryOrder, stars: Int, comment: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.rateDeliveredOrder(currentUserId, order, stars, comment)
            _isSubmitting.value = false
            result.onSuccess {
                _feedbackMessage.value = UiText.Resource(
                    R.string.msg_thanks_rating,
                    listOf(order.storeName)
                )
            }.onFailure { err ->
                _feedbackMessage.value = err.message?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
                    ?: UiText.Resource(R.string.msg_err_submit_review)
            }
        }
    }

    private companion object {
        const val TAG = "IsokoVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
