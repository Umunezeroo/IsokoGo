package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.model.GroceryProduct
import com.example.data.model.LocalStore
import com.example.data.model.RwandaCity
import com.example.data.model.StoreCategory
import com.example.i18n.LocalAppLanguage
import com.example.ui.components.CitySelectorBottomSheet
import com.example.ui.components.PriceCompareBottomSheet
import com.example.ui.viewmodel.CartUiState

@Composable
fun ExploreMarketsScreen(
    selectedCity: RwandaCity,
    selectedSector: String,
    selectedCategory: StoreCategory,
    searchQuery: String,
    cartState: CartUiState,
    extraReviewsByStore: Map<String, Int>,
    extraRatingSumByStore: Map<String, Long>,
    availableStockLookup: (GroceryProduct) -> Int,
    onSelectCity: (RwandaCity, String) -> Unit,
    onSelectCategory: (StoreCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddProduct: (GroceryProduct) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onOpenStore: (LocalStore) -> Unit,
    onOpenStoreById: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeLanguage = LocalAppLanguage.current
    var showCitySheet by remember { mutableStateOf(false) }
    var showCompareSheet by remember { mutableStateOf(false) }

    val matchingProductByStore = remember(selectedCity.id, selectedCategory, searchQuery, activeLanguage) {
        val base = RwandaGroceryCatalog.getStoresForCity(selectedCity.id, selectedCategory)
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyMap()
        else {
            base.associate { store ->
                val match = RwandaGroceryCatalog.getProductsForStore(store.id).firstOrNull { product ->
                    val localizedName = context.getString(product.nameRes)
                    val localizedFarm = product.farmerSourceRes?.let { context.getString(it) } ?: ""
                    product.name.contains(q, ignoreCase = true) ||
                        localizedName.contains(q, ignoreCase = true) ||
                        product.localName.contains(q, ignoreCase = true) ||
                        (product.farmerSource?.contains(q, ignoreCase = true) == true) ||
                        localizedFarm.contains(q, ignoreCase = true)
                }
                store.id to match?.let { context.getString(it.nameRes) }
            }
        }
    }

    val filteredStores = remember(selectedCity.id, selectedCategory, searchQuery, matchingProductByStore, activeLanguage) {
        val base = RwandaGroceryCatalog.getStoresForCity(selectedCity.id, selectedCategory)
        val q = searchQuery.trim()
        if (q.isEmpty()) base
        else base.filter { store ->
            val localizedTagline = context.getString(store.taglineRes)
            store.name.contains(q, ignoreCase = true) ||
                store.sector.contains(q, ignoreCase = true) ||
                store.tagline.contains(q, ignoreCase = true) ||
                localizedTagline.contains(q, ignoreCase = true) ||
                matchingProductByStore[store.id] != null
        }
    }

    val priceGroups = remember(selectedCity.id, availableStockLookup) {
        RwandaGroceryCatalog.getPriceComparisonsForCity(selectedCity.id, availableStockLookup)
    }

    val rescueDeals = remember(selectedCity.id, availableStockLookup) {
        RwandaGroceryCatalog.getFoodRescueDealsForCity(selectedCity.id)
    }

    val farmDirectItems = remember(selectedCity.id, availableStockLookup) {
        RwandaGroceryCatalog.getFarmDirectProductsForCity(selectedCity.id)
    }

    if (showCitySheet) {
        CitySelectorBottomSheet(
            selectedCityId = selectedCity.id,
            selectedSector = selectedSector,
            onSelectCityAndSector = onSelectCity,
            onDismiss = { showCitySheet = false }
        )
    }

    if (showCompareSheet) {
        PriceCompareBottomSheet(
            cityName = selectedCity.name,
            selectedSector = selectedSector,
            groups = priceGroups,
            cartState = cartState,
            onAddOffer = onAddProduct,
            onDecrementOffer = onDecrementProduct,
            onOpenStore = onOpenStoreById,
            onOpenCart = onOpenCart,
            onDismiss = { showCompareSheet = false }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .testTag("explore_markets_list"),
            contentPadding = PaddingValues(bottom = if (cartState.totalItemCount > 0) 96.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Delivery Header Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(min = 48.dp)
                            .clickable { showCitySheet = true }
                            .testTag("city_selector_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = stringResource(R.string.cd_delivery_city),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.deliver_to_sector_city, selectedSector, selectedCity.name),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(
                                        R.string.city_province_eta,
                                        stringResource(selectedCity.provinceRes),
                                        selectedCity.avgEtaMinutes
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.cd_switch_city),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onOpenCart,
                        modifier = Modifier.testTag("top_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartState.totalItemCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ) {
                                        Text(cartState.totalItemCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBasket,
                                contentDescription = stringResource(R.string.cd_open_basket),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Editorial Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(172.dp)
                        .clip(MaterialTheme.shapes.large)
                        .clickable { showCitySheet = true }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_kigali_market),
                        contentDescription = stringResource(R.string.cd_local_market_produce, selectedCity.name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF0A2E1E).copy(alpha = 0.90f),
                                        Color(0xFF0A2E1E).copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp)
                            .fillMaxWidth(0.84f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.hero_badge_city, selectedCity.name.uppercase()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.hero_title_door, selectedSector),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(selectedCity.taglineRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Smart Price Comparison Banner Card
            if (priceGroups.isNotEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clickable { showCompareSheet = true }
                            .testTag("open_price_compare_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.smart_price_compare_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(
                                        R.string.smart_price_compare_subtitle,
                                        priceGroups.size,
                                        selectedCity.name
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                onClick = { showCompareSheet = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("compare_prices_button")
                            ) {
                                Text(stringResource(R.string.btn_compare))
                            }
                        }
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.search_markets_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("market_search_input")
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StoreCategory.entries) { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(category) },
                            label = { Text(stringResource(category.labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("category_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Food Rescue Spotlight
            if (rescueDeals.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.food_rescue_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = stringResource(R.string.food_rescue_discount_cap),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(rescueDeals, key = { it.second.id }) { (store, product) ->
                                val stock = availableStockLookup(product)
                                val qtyInCart = if (cartState.storeId == store.id) {
                                    cartState.quantities[product.id] ?: 0
                                } else 0
                                RescueDealCard(
                                    store = store,
                                    product = product,
                                    availableStock = stock,
                                    qtyInCart = qtyInCart,
                                    onAdd = { onAddProduct(product) },
                                    onOpenStore = { onOpenStore(store) }
                                )
                            }
                        }
                    }
                }
            }

            // Direct from Rwandan Farmers Spotlight
            if (farmDirectItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Agriculture,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = stringResource(R.string.farm_direct_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = stringResource(R.string.farm_direct_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(farmDirectItems, key = { it.second.id }) { (store, product) ->
                                val stock = availableStockLookup(product)
                                val qtyInCart = if (cartState.storeId == store.id) {
                                    cartState.quantities[product.id] ?: 0
                                } else 0
                                FarmDirectMiniCard(
                                    store = store,
                                    product = product,
                                    availableStock = stock,
                                    qtyInCart = qtyInCart,
                                    onAdd = { onAddProduct(product) },
                                    onOpenStore = { onOpenStore(store) }
                                )
                            }
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.verified_stores_title, selectedCity.name),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = stringResource(R.string.stores_available_count, filteredStores.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (filteredStores.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.no_matching_stores_title, selectedCity.name),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.no_matching_stores_body, selectedCity.name),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (searchQuery.isNotBlank() || selectedCategory != StoreCategory.ALL) {
                                OutlinedButton(
                                    onClick = {
                                        onSearchQueryChange("")
                                        onSelectCategory(StoreCategory.ALL)
                                    }
                                ) {
                                    Text(stringResource(R.string.btn_reset_filters))
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredStores, key = { it.id }) { store ->
                    val extraReviews = extraReviewsByStore[store.id] ?: 0
                    val extraRatingSum = extraRatingSumByStore[store.id] ?: 0L
                    val effectiveRating = if (extraReviews > 0) {
                        val totalPoints = store.rating * store.reviewCount + extraRatingSum
                        ((totalPoints / (store.reviewCount + extraReviews)) * 10.0).toInt() / 10.0
                    } else {
                        store.rating
                    }
                    StoreCard(
                        store = store,
                        sameSector = store.sector.equals(selectedSector, ignoreCase = true),
                        displayRating = effectiveRating,
                        displayReviewCount = store.reviewCount + extraReviews,
                        matchedProductName = matchingProductByStore[store.id],
                        onClick = { onOpenStore(store) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }

        // Sticky Basket Footer on Explore Markets
        AnimatedVisibility(
            visible = cartState.totalItemCount > 0,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 760.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = onOpenCart,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("explore_view_basket_bar")
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBasket,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(
                        R.string.items_count_label,
                        cartState.store?.name ?: stringResource(R.string.basket_fallback_name),
                        cartState.totalItemCount
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = RwandaGroceryCatalog.formatRwf(cartState.totalRwf(selectedSector)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RescueDealCard(
    store: LocalStore,
    product: GroceryProduct,
    availableStock: Int,
    qtyInCart: Int,
    onAdd: () -> Unit,
    onOpenStore: () -> Unit
) {
    val remainingToAdd = (availableStock - qtyInCart).coerceAtLeast(0)
    val rescueReasonText = product.rescueReasonRes?.let { res ->
        if (res == R.string.rescue_reason_farm) {
            stringResource(res, product.rescueDiscountPercent ?: 25)
        } else {
            stringResource(res)
        }
    } ?: stringResource(R.string.rescue_surplus_fallback)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onOpenStore)
            .testTag("rescue_card_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = stringResource(R.string.rescue_badge_pct, product.rescueDiscountPercent ?: 25),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = when {
                        availableStock <= 0 -> stringResource(R.string.rescue_sold_out)
                        qtyInCart > 0 -> stringResource(R.string.qty_in_basket, qtyInCart)
                        else -> stringResource(R.string.qty_left, availableStock)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = stringResource(product.nameRes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${store.name} • $rescueReasonText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = RwandaGroceryCatalog.formatRwf(product.priceRwf),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.originalPriceRwf != null) {
                        Text(
                            text = RwandaGroceryCatalog.formatRwf(product.originalPriceRwf),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onAdd,
                    enabled = remainingToAdd > 0,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("rescue_add_${product.id}")
                ) {
                    Text(
                        when {
                            availableStock <= 0 -> stringResource(R.string.btn_gone)
                            remainingToAdd <= 0 -> stringResource(R.string.btn_maxed)
                            qtyInCart > 0 -> stringResource(R.string.btn_plus_one)
                            else -> stringResource(R.string.btn_rescue)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmDirectMiniCard(
    store: LocalStore,
    product: GroceryProduct,
    availableStock: Int,
    qtyInCart: Int,
    onAdd: () -> Unit,
    onOpenStore: () -> Unit
) {
    val remainingToAdd = (availableStock - qtyInCart).coerceAtLeast(0)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier
            .width(215.dp)
            .clickable(onClick = onOpenStore)
            .testTag("farm_card_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = product.farmerSourceRes?.let { stringResource(it) }
                    ?: stringResource(R.string.coop_fallback_name),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(product.nameRes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${stringResource(product.unitRes)} • " + when {
                    availableStock <= 0 -> stringResource(R.string.stock_out_of_stock)
                    qtyInCart > 0 -> stringResource(R.string.qty_in_basket, qtyInCart)
                    else -> stringResource(R.string.stock_in_stock_count, availableStock)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = RwandaGroceryCatalog.formatRwf(product.priceRwf),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(
                    onClick = onAdd,
                    enabled = remainingToAdd > 0,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("farm_add_${product.id}")
                ) {
                    Text(
                        when {
                            availableStock <= 0 -> stringResource(R.string.btn_gone)
                            remainingToAdd <= 0 -> stringResource(R.string.btn_maxed)
                            qtyInCart > 0 -> stringResource(R.string.btn_plus_one)
                            else -> stringResource(R.string.btn_add)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreCard(
    store: LocalStore,
    sameSector: Boolean,
    displayRating: Double,
    displayReviewCount: Int,
    matchedProductName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("store_card_${store.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Image(
                    painter = painterResource(id = store.bannerDrawable),
                    contentDescription = store.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${stringResource(store.category.labelRes)} • ${stringResource(store.verificationTierRes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                if (sameSector) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.same_sector_fee_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeliveryDining,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.eta_minutes_short, store.etaMinutes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = store.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (store.verifiedLocal) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = stringResource(R.string.cd_verified_store),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$displayRating ($displayReviewCount)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(store.taglineRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (matchedProductName != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.stocks_matched_product, matchedProductName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.store_meta_row,
                            store.sector,
                            store.onTimeRatePercent,
                            RwandaGroceryCatalog.formatRwf(store.minOrderRwf)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            R.string.store_fee_label,
                            RwandaGroceryCatalog.formatRwf(store.deliveryFeeRwf)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
