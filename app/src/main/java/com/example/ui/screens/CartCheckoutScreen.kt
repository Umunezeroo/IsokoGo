package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.model.DeliveryAddress
import com.example.data.model.DeliveryMode
import com.example.data.model.GroceryProduct
import com.example.data.model.PaymentMethod
import com.example.ui.components.AddressEditorSheet
import com.example.ui.components.QuantityStepper
import com.example.ui.viewmodel.CartUiState

@Composable
fun CartCheckoutScreen(
    cartState: CartUiState,
    addressesState: UiState<List<DeliveryAddress>>,
    selectedCityName: String,
    selectedSector: String,
    isSubmitting: Boolean,
    availableStockLookup: (GroceryProduct) -> Int,
    onBack: () -> Unit,
    onAddProduct: (GroceryProduct) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onClearCart: () -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onSelectDeliveryMode: (DeliveryMode) -> Unit,
    onDeliveryNoteChange: (String) -> Unit,
    onSaveAddress: (
        existingId: String?,
        label: String,
        city: String,
        sector: String,
        streetLandmark: String,
        phoneNumber: String,
        deliveryNote: String,
        primaryAddress: Boolean,
        onSaved: () -> Unit
    ) -> Unit,
    onPlaceOrder: (addressText: String, deliveryCity: String, deliverySector: String, recipientPhone: String) -> Unit,
    modifier: Modifier = Modifier,
    onRetryAddresses: () -> Unit = {}
) {
    val addresses = (addressesState as? UiState.Success)?.data ?: emptyList()
    var selectedAddressId by remember { mutableStateOf<String?>(null) }
    var knownAddressIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectNextNewAddress by remember { mutableStateOf(false) }
    var showAddressSheet by remember { mutableStateOf(false) }

    val store = cartState.store
    LaunchedEffect(addresses, store?.cityName) {
        val currentIds = addresses.map { it.id }.toSet()
        val newlyAddedId = if (selectNextNewAddress) {
            (currentIds - knownAddressIds).firstOrNull()
        } else null
        knownAddressIds = currentIds

        if (newlyAddedId != null) {
            selectNextNewAddress = false
            selectedAddressId = newlyAddedId
        } else {
            val currentSelection = addresses.firstOrNull { it.id == selectedAddressId }
            val storeCity = store?.cityName
            if (currentSelection == null ||
                (storeCity != null && !currentSelection.city.equals(storeCity, ignoreCase = true))
            ) {
                val cityMatchedPrimary = if (storeCity != null) {
                    addresses.firstOrNull { it.city.equals(storeCity, ignoreCase = true) && it.primaryAddress }
                        ?: addresses.firstOrNull { it.city.equals(storeCity, ignoreCase = true) }
                } else null
                selectedAddressId = cityMatchedPrimary?.id
                    ?: addresses.firstOrNull { it.primaryAddress }?.id
                    ?: addresses.firstOrNull()?.id
            }
        }
    }

    val activeAddress = addresses.firstOrNull { it.id == selectedAddressId }
        ?: addresses.firstOrNull()
    val effectiveSector = activeAddress?.sector ?: selectedSector
    val activeQuote = cartState.deliveryQuote(effectiveSector)
    val addressCityMismatch = activeAddress != null && store != null &&
        !activeAddress.city.equals(store.cityName, ignoreCase = true)
    val belowMinOrder = store != null && cartState.subtotalRwf < store.minOrderRwf
    val minOrderRemaining = if (store != null) (store.minOrderRwf - cartState.subtotalRwf).coerceAtLeast(0L) else 0L

    if (showAddressSheet) {
        AddressEditorSheet(
            initialAddress = null,
            defaultCityName = store?.cityName ?: selectedCityName,
            defaultSector = if (store != null && !store.cityName.equals(selectedCityName, ignoreCase = true)) {
                RwandaGroceryCatalog.getCityById(store.cityId).sectors.first()
            } else {
                selectedSector
            },
            isSaving = isSubmitting,
            onDismiss = { showAddressSheet = false },
            onSave = { existingId, label, city, sector, landmark, phone, note, primary ->
                onSaveAddress(existingId, label, city, sector, landmark, phone, note, primary) {
                    selectNextNewAddress = true
                    showAddressSheet = false
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cart_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.cart_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                if (cartState.lines.isNotEmpty()) {
                    TextButton(
                        onClick = onClearCart,
                        modifier = Modifier.testTag("clear_cart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.btn_clear))
                    }
                }
            }

            if (cartState.lines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBasket,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = stringResource(R.string.cart_empty_title),
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = stringResource(R.string.cart_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onBack) {
                                Text(stringResource(R.string.btn_browse_markets))
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("checkout_list"),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Store Header Summary
                    if (store != null) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = store.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.store_location_eta,
                                                store.sector,
                                                store.cityName,
                                                activeQuote?.etaMinutes ?: store.etaMinutes
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.items_count_only, cartState.totalItemCount),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Cart Lines
                    items(cartState.lines, key = { it.product.id }) { line ->
                        val stockLeft = availableStockLookup(line.product)
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(line.product.nameRes),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${stringResource(line.product.unitRes)} • ${RwandaGroceryCatalog.formatRwf(line.product.priceRwf)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = RwandaGroceryCatalog.formatRwf(line.lineTotalRwf),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (line.quantity >= stockLeft) {
                                            Text(
                                                text = stringResource(R.string.max_stock_hint, stockLeft),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                                QuantityStepper(
                                    quantity = line.quantity,
                                    availableStock = stockLeft,
                                    onAdd = { onAddProduct(line.product) },
                                    onRemove = { onDecrementProduct(line.product.id) },
                                    productTag = "cart_${line.product.id}"
                                )
                            }
                        }
                    }

                    // Minimum order guard banner
                    if (belowMinOrder) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("min_order_warning_banner")
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.min_order_warning,
                                        RwandaGroceryCatalog.formatRwf(minOrderRemaining),
                                        store.name,
                                        RwandaGroceryCatalog.formatRwf(store.minOrderRwf)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    // Delivery Optimization Mode (Express vs Grouped Neighborhood Route)
                    if (store != null) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeliveryDining,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.delivery_route_opt_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                DeliveryMode.entries.forEach { mode ->
                                    val quote = RwandaGroceryCatalog.calculateDeliveryQuote(store, effectiveSector, mode)
                                    val selected = cartState.selectedDeliveryMode == mode
                                    val noteText = quote.optimizationNoteRes?.let { res ->
                                        if (quote.optimizationNoteArg != null) {
                                            stringResource(res, quote.optimizationNoteArg)
                                        } else {
                                            stringResource(res)
                                        }
                                    } ?: stringResource(mode.subtitleRes)

                                    Surface(
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        shape = MaterialTheme.shapes.medium,
                                        border = if (selected) {
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectDeliveryMode(mode) }
                                            .testTag("delivery_mode_${mode.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onSelectDeliveryMode(mode) }
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(start = 4.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.mode_title_eta,
                                                        stringResource(mode.titleRes),
                                                        quote.etaMinutes
                                                    ),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = noteText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = RwandaGroceryCatalog.formatRwf(quote.netFeeRwf),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (quote.discountRwf > 0L) {
                                                    Text(
                                                        text = stringResource(
                                                            R.string.save_amount,
                                                            RwandaGroceryCatalog.formatRwf(quote.discountRwf)
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Doorstep Delivery Address Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.doorstep_destination_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(
                                    onClick = { showAddressSheet = true },
                                    modifier = Modifier.testTag("checkout_add_address_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddLocationAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.btn_new_address))
                                }
                            }

                            if (addressCityMismatch) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showAddressSheet = true }
                                        .testTag("city_mismatch_warning_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.city_mismatch_title, store.name, store.cityName),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.city_mismatch_body,
                                                activeAddress.label,
                                                activeAddress.city,
                                                store.cityName
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }

                            when {
                                addressesState is UiState.Loading -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_addresses_loading")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                text = stringResource(R.string.loading_addresses),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                addressesState is UiState.Error -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_addresses_error")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = addressesState.message.ifBlank {
                                                    stringResource(R.string.msg_err_load_addresses)
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(
                                                onClick = onRetryAddresses,
                                                modifier = Modifier.testTag("checkout_retry_addresses_button")
                                            ) {
                                                Text(stringResource(R.string.btn_retry))
                                            }
                                        }
                                    }
                                }
                                addresses.isEmpty() -> {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showAddressSheet = true }
                                            .testTag("empty_checkout_address_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddLocationAlt,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(R.string.add_address_card_title),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = stringResource(R.string.add_address_card_body),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    addresses.forEach { addr ->
                                        val isSelected = addr.id == activeAddress?.id
                                        Surface(
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            },
                                            shape = MaterialTheme.shapes.medium,
                                            border = if (isSelected) {
                                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                            } else null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedAddressId = addr.id }
                                                .testTag("checkout_addr_${addr.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) {
                                                        Icons.Filled.CheckCircle
                                                    } else {
                                                        Icons.Filled.RadioButtonUnchecked
                                                    },
                                                    contentDescription = null,
                                                    tint = if (isSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${addr.label} • ${addr.city}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = addr.formattedLine(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = addr.phoneNumber,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                    // Payment Method
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.payment_method_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            PaymentMethod.entries.forEach { method ->
                                val selected = cartState.selectedPayment == method
                                Surface(
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectPayment(method) }
                                        .testTag("payment_option_${method.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onSelectPayment(method) }
                                        )
                                        Column(modifier = Modifier.padding(start = 6.dp)) {
                                            Text(
                                                text = stringResource(method.titleRes),
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = stringResource(method.subtitleRes),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Delivery Note
                    item {
                        OutlinedTextField(
                            value = cartState.deliveryNote,
                            onValueChange = onDeliveryNoteChange,
                            label = { Text(stringResource(R.string.rider_note_label)) },
                            placeholder = { Text(stringResource(R.string.rider_note_placeholder)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_note_input")
                        )
                    }

                    // Total Breakdown
                    item {
                        val quote = activeQuote
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryRow(
                                    label = stringResource(R.string.groceries_subtotal),
                                    value = RwandaGroceryCatalog.formatRwf(cartState.subtotalRwf)
                                )
                                SummaryRow(
                                    label = stringResource(R.string.base_moto_fee),
                                    value = RwandaGroceryCatalog.formatRwf(quote?.baseFeeRwf ?: 0L)
                                )
                                if (quote != null && quote.discountRwf > 0L) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.route_savings_label),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "-${RwandaGroceryCatalog.formatRwf(quote.discountRwf)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.total_due_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = RwandaGroceryCatalog.formatRwf(cartState.totalRwf(effectiveSector)),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Place Order CTA
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Button(
                            onClick = {
                                if (activeAddress == null || addressCityMismatch) {
                                    showAddressSheet = true
                                } else {
                                    onPlaceOrder(
                                        activeAddress.formattedLine(),
                                        activeAddress.city,
                                        activeAddress.sector,
                                        activeAddress.phoneNumber
                                    )
                                }
                            },
                            enabled = !isSubmitting && !belowMinOrder,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("place_order_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(stringResource(R.string.confirming_order))
                            } else {
                                Text(
                                    text = when {
                                        belowMinOrder -> stringResource(
                                            R.string.add_to_reach_min,
                                            RwandaGroceryCatalog.formatRwf(minOrderRemaining)
                                        )
                                        activeAddress == null -> stringResource(R.string.add_address_to_order)
                                        addressCityMismatch -> stringResource(R.string.add_city_address, store.cityName)
                                        else -> "${stringResource(R.string.checkout_cta)} • ${RwandaGroceryCatalog.formatRwf(cartState.totalRwf(effectiveSector))}"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
