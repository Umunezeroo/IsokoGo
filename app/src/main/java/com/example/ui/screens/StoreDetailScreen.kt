package com.example.ui.screens

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.model.GroceryOrder
import com.example.data.model.GroceryProduct
import com.example.data.model.LocalStore
import com.example.i18n.LocalAppLanguage
import com.example.ui.components.QuantityStepper
import com.example.ui.viewmodel.CartUiState

private enum class StoreAisleFilter(@param:StringRes val labelRes: Int) {
    ALL(R.string.aisle_all),
    IN_STOCK(R.string.aisle_in_stock),
    RESCUE(R.string.aisle_rescue),
    FARM_DIRECT(R.string.aisle_farm_direct)
}

@Composable
fun StoreDetailScreen(
    store: LocalStore,
    selectedSector: String,
    cartState: CartUiState,
    extraReviewsCount: Int,
    extraRatingSum: Long,
    userReviews: List<GroceryOrder>,
    availableStockLookup: (GroceryProduct) -> Int,
    onBack: () -> Unit,
    onAddProduct: (GroceryProduct) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeLanguage = LocalAppLanguage.current
    var productQuery by remember { mutableStateOf("") }
    var aisleFilter by remember { mutableStateOf(StoreAisleFilter.ALL) }

    val cityPriceGroups = remember(store.cityId, availableStockLookup) {
        RwandaGroceryCatalog.getPriceComparisonsForCity(store.cityId, availableStockLookup)
            .associateBy { it.stapleName }
    }

    val storeProducts = remember(store.id, productQuery, aisleFilter, availableStockLookup, activeLanguage) {
        val all = RwandaGroceryCatalog.getProductsForStore(store.id)
        val filteredByChip = when (aisleFilter) {
            StoreAisleFilter.ALL -> all
            StoreAisleFilter.IN_STOCK -> all.filter { availableStockLookup(it) > 0 }
            StoreAisleFilter.RESCUE -> all.filter { it.isRescueDeal && availableStockLookup(it) > 0 }
            StoreAisleFilter.FARM_DIRECT -> all.filter { it.farmerSource != null }
        }
        val q = productQuery.trim()
        if (q.isEmpty()) filteredByChip
        else filteredByChip.filter { product ->
            val localizedName = context.getString(product.nameRes)
            val localizedFarm = product.farmerSourceRes?.let { context.getString(it) } ?: ""
            product.name.contains(q, ignoreCase = true) ||
                localizedName.contains(q, ignoreCase = true) ||
                product.localName.contains(q, ignoreCase = true) ||
                (product.farmerSource?.contains(q, ignoreCase = true) == true) ||
                localizedFarm.contains(q, ignoreCase = true)
        }
    }

    val activeCartMatchesThisStore = cartState.storeId == store.id && cartState.totalItemCount > 0
    val sameSector = store.sector.equals(selectedSector, ignoreCase = true)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .testTag("store_detail_list"),
            contentPadding = PaddingValues(bottom = if (cartState.totalItemCount > 0) 104.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Store Banner Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                ) {
                    Image(
                        painter = painterResource(id = store.bannerDrawable),
                        contentDescription = store.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.45f),
                                        Color(0xFF0A2E1E).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("store_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_markets),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = stringResource(R.string.cd_verified_store_short),
                                tint = Color(0xFF74DBA8),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${stringResource(store.verificationTierRes)} • ${store.sector}, ${store.cityName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = store.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFCA45),
                                    modifier = Modifier.size(16.dp)
                                )
                                val effectiveRating = if (extraReviewsCount > 0) {
                                    val totalPoints = store.rating * store.reviewCount + extraRatingSum
                                    ((totalPoints / (store.reviewCount + extraReviewsCount)) * 10.0).toInt() / 10.0
                                } else {
                                    store.rating
                                }
                                Text(
                                    text = "$effectiveRating (${store.reviewCount + extraReviewsCount})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.store_ontime_min,
                                    store.onTimeRatePercent,
                                    RwandaGroceryCatalog.formatRwf(store.minOrderRwf)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.store_open_hours_fee,
                                store.openHours,
                                RwandaGroceryCatalog.formatRwf(store.deliveryFeeRwf)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Delivery optimization hint if same sector
            if (sameSector) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.same_sector_bonus_banner, store.sector),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // In-store search
            item {
                OutlinedTextField(
                    value = productQuery,
                    onValueChange = { productQuery = it },
                    placeholder = { Text(stringResource(R.string.store_product_search_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (productQuery.isNotEmpty()) {
                            IconButton(onClick = { productQuery = "" }) {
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
                        .testTag("store_product_search")
                )
            }

            // Aisle Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StoreAisleFilter.entries) { filter ->
                        FilterChip(
                            selected = aisleFilter == filter,
                            onClick = { aisleFilter = filter },
                            label = { Text(stringResource(filter.labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("store_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.fresh_aisles_count, storeProducts.size),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            if (storeProducts.isEmpty()) {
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
                                text = stringResource(R.string.aisle_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.aisle_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    productQuery = ""
                                    aisleFilter = StoreAisleFilter.ALL
                                }
                            ) {
                                Text(stringResource(R.string.btn_show_all_items))
                            }
                        }
                    }
                }
            } else {
                items(storeProducts, key = { it.id }) { product ->
                    val qty = if (cartState.storeId == store.id) {
                        cartState.quantities[product.id] ?: 0
                    } else 0
                    val stockLeft = availableStockLookup(product)
                    val compGroup = cityPriceGroups[product.name]
                    val isBestPrice = compGroup != null &&
                        stockLeft > 0 &&
                        compGroup.offers.firstOrNull()?.product?.id == product.id &&
                        compGroup.maxSavingsRwf > 0L
                    val priceHint = when {
                        compGroup == null || stockLeft <= 0 -> null
                        isBestPrice -> stringResource(R.string.best_price_in_city, store.cityName)
                        compGroup.lowestPriceRwf < product.priceRwf -> stringResource(
                            R.string.cheaper_price_hint,
                            RwandaGroceryCatalog.formatRwf(compGroup.lowestPriceRwf),
                            compGroup.offers.first().store.name
                        )
                        else -> null
                    }

                    ProductRowCard(
                        product = product,
                        quantity = qty,
                        availableStock = stockLeft,
                        priceHint = priceHint,
                        isBestPrice = isBestPrice,
                        onAdd = { onAddProduct(product) },
                        onRemove = { onDecrementProduct(product.id) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            if (userReviews.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.your_verified_ratings),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        userReviews.forEach { reviewOrder ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.rating_stars_order,
                                                (reviewOrder.ratingStars ?: 5L).toInt(),
                                                reviewOrder.orderNumber
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (!reviewOrder.reviewComment.isNullOrBlank()) {
                                        Text(
                                            text = "\"${reviewOrder.reviewComment}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Basket Footer
        AnimatedVisibility(
            visible = cartState.totalItemCount > 0,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 760.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp)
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
                    .height(58.dp)
                    .testTag("view_basket_bar")
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBasket,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (activeCartMatchesThisStore) {
                        stringResource(R.string.view_basket_count, cartState.totalItemCount)
                    } else {
                        stringResource(
                            R.string.basket_from_other_store,
                            cartState.store?.name ?: stringResource(R.string.basket_fallback_name),
                            cartState.totalItemCount
                        )
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
private fun ProductRowCard(
    product: GroceryProduct,
    quantity: Int,
    availableStock: Int,
    priceHint: String?,
    isBestPrice: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (product.isRescueDeal) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = stringResource(R.string.rescue_pill_pct, product.rescueDiscountPercent ?: 25),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (product.organic) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Eco,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.fresh_organic_pill),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Stock pill
                    val (stockBg, stockFg, stockText) = when {
                        availableStock <= 0 -> Triple(
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer,
                            stringResource(R.string.stock_out_of_stock)
                        )
                        availableStock <= 5 -> Triple(
                            MaterialTheme.colorScheme.tertiaryContainer,
                            MaterialTheme.colorScheme.onTertiaryContainer,
                            stringResource(R.string.only_left_pill, availableStock)
                        )
                        else -> Triple(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            stringResource(R.string.stock_in_stock_count, availableStock)
                        )
                    }
                    Surface(
                        color = stockBg,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = stockText,
                            style = MaterialTheme.typography.labelSmall,
                            color = stockFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(product.nameRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${product.localName} • ${stringResource(product.unitRes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (product.farmerSourceRes != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Agriculture,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(product.farmerSourceRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (product.rescueReasonRes != null) {
                    val reasonText = if (product.rescueReasonRes == R.string.rescue_reason_farm) {
                        stringResource(product.rescueReasonRes, product.rescueDiscountPercent ?: 25)
                    } else {
                        stringResource(product.rescueReasonRes)
                    }
                    Text(
                        text = reasonText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = RwandaGroceryCatalog.formatRwf(product.priceRwf),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.originalPriceRwf != null) {
                        Text(
                            text = RwandaGroceryCatalog.formatRwf(product.originalPriceRwf),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                if (priceHint != null) {
                    Text(
                        text = priceHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isBestPrice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            QuantityStepper(
                quantity = quantity,
                availableStock = availableStock,
                onAdd = onAdd,
                onRemove = onRemove,
                productTag = product.id
            )
        }
    }
}
