package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.model.DeliveryAddress
import com.example.data.model.GroceryProduct
import com.example.data.model.OrderStatus
import com.example.data.model.PriceComparisonGroup
import com.example.data.model.RwandaCity
import com.example.ui.viewmodel.CartUiState
import com.example.ui.viewmodel.SwitchStorePrompt

@Composable
fun OrderStatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatus.PLACED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        OrderStatus.PACKING -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        OrderStatus.ON_THE_WAY -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        OrderStatus.DELIVERED -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        OrderStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    availableStock: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    productTag: String,
    modifier: Modifier = Modifier
) {
    if (availableStock <= 0 && quantity <= 0) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(999.dp),
            modifier = modifier
        ) {
            Text(
                text = "Out of stock",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    } else if (quantity <= 0) {
        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = modifier.testTag("add_item_$productTag")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add to basket",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add", style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
            modifier = modifier
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("dec_item_$productTag")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Decrease quantity",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = quantity.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = onAdd,
                    enabled = quantity < availableStock,
                    modifier = Modifier.testTag("inc_item_$productTag")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Increase quantity",
                        tint = if (quantity < availableStock) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceCompareBottomSheet(
    cityName: String,
    selectedSector: String,
    groups: List<PriceComparisonGroup>,
    cartState: CartUiState,
    onAddOffer: (GroceryProduct) -> Unit,
    onDecrementOffer: (String) -> Unit,
    onOpenStore: (String) -> Unit,
    onOpenCart: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filterQuery by remember { mutableStateOf("") }
    val filtered = remember(groups, filterQuery) {
        val q = filterQuery.trim()
        if (q.isEmpty()) groups
        else groups.filter { group ->
            group.stapleName.contains(q, ignoreCase = true) ||
                group.localName.contains(q, ignoreCase = true) ||
                group.offers.any { it.store.name.contains(q, ignoreCase = true) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Smart Price Compare • $cityName",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Compare in-stock staples across local stores & farm co-ops",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text("Filter staples (e.g., Avocados, Milk, Rice)...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("price_compare_search")
            )

            if (filtered.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No matching staples found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Try searching another staple like Avocados, Potatoes, Milk, or Rice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    items(filtered, key = { it.stapleName }) { group ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = group.stapleName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${group.localName} • ${group.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (group.maxSavingsRwf > 0L) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "Save ${RwandaGroceryCatalog.formatRwf(group.maxSavingsRwf)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider()

                                group.offers.forEachIndexed { idx, offer ->
                                    val isBest = idx == 0
                                    val qtyInCart = if (cartState.storeId == offer.store.id) {
                                        cartState.quantities[offer.product.id] ?: 0
                                    } else 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                onOpenStore(offer.store.id)
                                                onDismiss()
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = offer.store.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (offer.store.verifiedLocal) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Verified,
                                                        contentDescription = "Verified store",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                if (isBest) {
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = RoundedCornerShape(999.dp)
                                                    ) {
                                                        Text(
                                                            text = "Best Price",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${offer.store.sector} • ${offer.availableStock} in stock" +
                                                    if (offer.product.isRescueDeal) " • Rescue Deal" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = RwandaGroceryCatalog.formatRwf(offer.product.priceRwf),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (isBest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (offer.product.originalPriceRwf != null) {
                                                    Text(
                                                        text = RwandaGroceryCatalog.formatRwf(offer.product.originalPriceRwf),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textDecoration = TextDecoration.LineThrough
                                                    )
                                                }
                                            }
                                            QuantityStepper(
                                                quantity = qtyInCart,
                                                availableStock = offer.availableStock,
                                                onAdd = { onAddOffer(offer.product) },
                                                onRemove = { onDecrementOffer(offer.product.id) },
                                                productTag = "compare_${offer.product.id}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (cartState.totalItemCount > 0) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenCart()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("compare_view_basket_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBasket,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "View Basket (${cartState.totalItemCount} items • ${RwandaGroceryCatalog.formatRwf(cartState.totalRwf(selectedSector))})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CitySelectorBottomSheet(
    selectedCityId: String,
    selectedSector: String,
    onSelectCityAndSector: (RwandaCity, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Choose Your Rwandan City",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Browse local markets and farmer co-ops near your door.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(RwandaGroceryCatalog.cities, key = { it.id }) { city ->
                    val isSelectedCity = city.id == selectedCityId
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelectedCity) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = if (isSelectedCity) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectCityAndSector(city, city.sectors.first())
                            }
                            .testTag("city_option_${city.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = city.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = city.province,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${city.avgEtaMinutes} min • ${RwandaGroceryCatalog.formatRwf(city.baseDeliveryFeeRwf)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = city.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isSelectedCity) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Select Sector:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    city.sectors.forEach { sector ->
                                        val sectorSelected = sector == selectedSector
                                        FilterChip(
                                            selected = sectorSelected,
                                            onClick = {
                                                onSelectCityAndSector(city, sector)
                                                onDismiss()
                                            },
                                            label = { Text(sector) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("sector_chip_${sector.lowercase()}")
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressEditorSheet(
    initialAddress: DeliveryAddress?,
    defaultCityName: String,
    defaultSector: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        label: String,
        city: String,
        sector: String,
        streetLandmark: String,
        phoneNumber: String,
        deliveryNote: String,
        primaryAddress: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by remember(initialAddress) { mutableStateOf(initialAddress?.label ?: "Home") }
    var selectedCity by remember(initialAddress) {
        mutableStateOf(
            RwandaGroceryCatalog.getCityByName(initialAddress?.city ?: defaultCityName)
        )
    }
    var sector by remember(initialAddress) {
        mutableStateOf(initialAddress?.sector ?: defaultSector)
    }
    var streetLandmark by remember(initialAddress) {
        mutableStateOf(initialAddress?.streetLandmark ?: "")
    }
    var phoneNumber by remember(initialAddress) {
        mutableStateOf(initialAddress?.phoneNumber ?: "+25078")
    }
    var deliveryNote by remember(initialAddress) {
        mutableStateOf(initialAddress?.deliveryNote ?: "")
    }
    var primaryAddress by remember(initialAddress) {
        mutableStateOf(initialAddress?.primaryAddress ?: true)
    }
    var cityMenuExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialAddress == null) "Add Delivery Address" else "Edit Delivery Address",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Your rider will use these details to bring groceries right to your gate.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Home", "Office", "Family").forEach { preset ->
                    FilterChip(
                        selected = label.equals(preset, ignoreCase = true),
                        onClick = { label = preset },
                        label = { Text(preset) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(40) },
                label = { Text("Address Label") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_label_input")
            )

            ExposedDropdownMenuBox(
                expanded = cityMenuExpanded,
                onExpandedChange = { cityMenuExpanded = !cityMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCity.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rwandan City") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityMenuExpanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("address_city_dropdown")
                )
                ExposedDropdownMenu(
                    expanded = cityMenuExpanded,
                    onDismissRequest = { cityMenuExpanded = false }
                ) {
                    RwandaGroceryCatalog.cities.forEach { city ->
                        DropdownMenuItem(
                            text = { Text("${city.name} (${city.province})") },
                            onClick = {
                                selectedCity = city
                                if (sector !in city.sectors) {
                                    sector = city.sectors.first()
                                }
                                cityMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = sector,
                onValueChange = { sector = it.take(60) },
                label = { Text("Sector / Neighborhood (e.g., ${selectedCity.sectors.first()})") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_sector_input")
            )

            OutlinedTextField(
                value = streetLandmark,
                onValueChange = { streetLandmark = it.take(140) },
                label = { Text("Street Code, House Gate or Landmark") },
                placeholder = { Text("e.g., KG 11 Ave, House #14 near bakery") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_street_input")
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it.take(20) },
                label = { Text("Recipient Phone (+250...)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_phone_input")
            )

            OutlinedTextField(
                value = deliveryNote,
                onValueChange = { deliveryNote = it.take(160) },
                label = { Text("Gate Code or Rider Note (Optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("address_note_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Set as primary doorstep address",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Used automatically at checkout",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = primaryAddress,
                    onCheckedChange = { primaryAddress = it },
                    modifier = Modifier.testTag("address_primary_switch")
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        when {
                            label.trim().isEmpty() -> validationError = "Please enter an address label."
                            sector.trim().length < 2 -> validationError = "Please enter a valid sector."
                            streetLandmark.trim().length < 3 -> validationError = "Please enter a street or landmark."
                            phoneNumber.trim().length < 8 -> validationError = "Please enter a valid Rwandan phone number."
                            else -> {
                                validationError = null
                                onSave(
                                    initialAddress?.id,
                                    label,
                                    selectedCity.name,
                                    sector,
                                    streetLandmark,
                                    phoneNumber,
                                    deliveryNote,
                                    primaryAddress
                                )
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_address_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Address")
                    }
                }
            }
        }
    }
}

@Composable
fun SwitchStoreConfirmationDialog(
    prompt: SwitchStorePrompt,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start a fresh basket?") },
        text = {
            Text(
                "Your basket currently has groceries from ${prompt.currentStoreName}. " +
                    "Adding items from ${prompt.newStoreName} will replace your current basket so one rider can deliver smoothly."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_switch_store_button")
            ) {
                Text("Switch Store")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Current")
            }
        }
    )
}
