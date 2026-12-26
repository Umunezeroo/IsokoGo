package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.model.DeliveryAddress
import com.example.data.model.DeliveryMode
import com.example.data.model.GroceryOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.StoreCategory
import com.example.ui.screens.AddressesScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.ExploreMarketsScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.theme.IsokoGoTheme
import com.example.ui.viewmodel.CartUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IsokoFeaturesRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `catalog covers all 8 Rwandan cities with verified stores, rescue deals, and farm direct`() {
        assertEquals(8, RwandaGroceryCatalog.cities.size)
        RwandaGroceryCatalog.cities.forEach { city ->
            val cityStores = RwandaGroceryCatalog.getStoresForCity(city.id)
            assertTrue("Expected at least 2 stores in ${city.name}", cityStores.size >= 2)
            assertTrue("Expected verified stores in ${city.name}", cityStores.all { it.verifiedLocal })
            assertTrue("Expected rescue deals in ${city.name}", RwandaGroceryCatalog.getFoodRescueDealsForCity(city.id).isNotEmpty())
            assertTrue("Expected farm direct items in ${city.name}", RwandaGroceryCatalog.getFarmDirectProductsForCity(city.id).isNotEmpty())
            assertTrue("Expected price comparisons in ${city.name}", RwandaGroceryCatalog.getPriceComparisonsForCity(city.id) { it.stockCount }.isNotEmpty())
        }

        val farmDirectStores = RwandaGroceryCatalog.stores.filter { it.category == StoreCategory.FARM_DIRECT }
        assertTrue("Expected multiple Farm Direct co-op stores", farmDirectStores.size >= 6)
        assertEquals(4.9, RwandaGroceryCatalog.effectiveRating(4.85, 100, 1, 5L), 0.001)
    }

    @Test
    fun `smart price comparison sorts lowest first and excludes out of stock`() {
        val comparisons = RwandaGroceryCatalog.getPriceComparisonsForCity("kigali") { product ->
            product.stockCount
        }
        assertTrue(comparisons.isNotEmpty())
        comparisons.forEach { group ->
            assertTrue(group.offers.size >= 2)
            assertTrue(group.offers.all { it.availableStock > 0 })
            val prices = group.offers.map { it.product.priceRwf }
            assertEquals(prices.sorted(), prices)
            assertEquals(prices.last() - prices.first(), group.maxSavingsRwf)
        }
    }

    @Test
    fun `delivery optimization calculates same-sector and grouped route discounts accurately`() {
        val kimironkoStore = RwandaGroceryCatalog.getStoreById("kgl_kimironko")!!

        val expressOtherSector = RwandaGroceryCatalog.calculateDeliveryQuote(
            store = kimironkoStore,
            customerSector = "Kacyiru",
            mode = DeliveryMode.EXPRESS
        )
        assertEquals(1500L, expressOtherSector.netFeeRwf)
        assertEquals(0L, expressOtherSector.discountRwf)

        val expressSameSector = RwandaGroceryCatalog.calculateDeliveryQuote(
            store = kimironkoStore,
            customerSector = "Kimironko",
            mode = DeliveryMode.EXPRESS
        )
        assertEquals(1200L, expressSameSector.netFeeRwf)
        assertEquals(300L, expressSameSector.discountRwf)

        val groupedSameSector = RwandaGroceryCatalog.calculateDeliveryQuote(
            store = kimironkoStore,
            customerSector = "Kimironko",
            mode = DeliveryMode.GROUPED
        )
        assertEquals(700L, groupedSameSector.netFeeRwf)
        assertEquals(800L, groupedSameSector.discountRwf)
        assertEquals(kimironkoStore.etaMinutes + 12, groupedSameSector.etaMinutes)
    }

    @Test
    fun `grocery order create map matches firestore schema without rating fields`() {
        val order = GroceryOrder(
            userId = "user_1",
            orderNumber = "ISK-1234",
            storeId = "kgl_kimironko",
            storeName = "Kimironko Fresh Market",
            city = "Kigali",
            deliveryAddressText = "Kimironko, KG 11 Ave, Kigali",
            recipientPhone = "+250788000111",
            paymentMethod = PaymentMethod.MTN_MOMO.name,
            deliveryMode = DeliveryMode.GROUPED.name,
            subtotalRwf = 5000L,
            deliveryFeeRwf = 700L,
            deliveryDiscountRwf = 800L,
            itemCount = 2L,
            itemsSummary = listOf("2x Ripe Hass Avocados — 3,200 RWF"),
            riderName = "Jean-Paul Habimana",
            etaMinutes = 44L
        )
        val map = order.toCreateMap("user_1")
        assertEquals("GROUPED", map["deliveryMode"])
        assertEquals(700L, map["deliveryFeeRwf"])
        assertEquals(800L, map["deliveryDiscountRwf"])
        assertEquals(5700L, map["totalRwf"])
        assertFalse(map.containsKey("ratingStars"))
        assertFalse(map.containsKey("reviewComment"))
    }

    @Test
    fun `explore markets supports product search, price compare sheet, and sticky basket bar`() {
        val kigali = RwandaGroceryCatalog.getCityById("kigali")
        val avocadoOffer = RwandaGroceryCatalog.getPriceComparisonsForCity("kigali") { it.stockCount }
            .first { it.stapleName.contains("Avocado", ignoreCase = true) }
            .offers.first()

        composeRule.setContent {
            IsokoGoTheme {
                var query by remember { mutableStateOf("") }
                var cart by remember { mutableStateOf(CartUiState()) }
                ExploreMarketsScreen(
                    selectedCity = kigali,
                    selectedSector = "Kimironko",
                    selectedCategory = StoreCategory.ALL,
                    searchQuery = query,
                    cartState = cart,
                    extraReviewsByStore = emptyMap(),
                    extraRatingSumByStore = emptyMap(),
                    availableStockLookup = { it.stockCount },
                    onSelectCity = { _, _ -> },
                    onSelectCategory = {},
                    onSearchQueryChange = { query = it },
                    onAddProduct = { product ->
                        val next = cart.quantities.toMutableMap()
                        next[product.id] = (next[product.id] ?: 0) + 1
                        cart = cart.copy(storeId = product.storeId, quantities = next)
                    },
                    onDecrementProduct = {},
                    onOpenStore = {},
                    onOpenStoreById = {},
                    onOpenCart = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Search by product name matches stores carrying it
        composeRule.onNodeWithTag("market_search_input").performTextInput("Tilapia")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_markets_list")
            .performScrollToNode(hasTestTag("store_card_kgl_nyamirambo_butchery"))
        composeRule.onNodeWithTag("store_card_kgl_nyamirambo_butchery").assertIsDisplayed()

        // Open Smart Price Compare sheet and add cheapest offer
        composeRule.onNodeWithTag("explore_markets_list")
            .performScrollToNode(hasTestTag("compare_prices_button"))
        composeRule.onNodeWithTag("compare_prices_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("price_compare_search").performTextInput("Avocados")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_item_compare_${avocadoOffer.product.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("compare_view_basket_button").assertIsDisplayed()
    }

    @Test
    fun `store detail enforces stock cap and displays verified reviews`() {
        val store = RwandaGroceryCatalog.getStoreById("kgl_kimironko")!!
        val products = RwandaGroceryCatalog.getProductsForStore(store.id)
        val outOfStock = products.first { it.stockCount == 0 }
        val lowStock = products.first { it.stockCount in 1..5 }
        val ratedOrder = GroceryOrder(
            id = "ord_rated",
            orderNumber = "ISK-9001",
            storeId = store.id,
            storeName = store.name,
            status = OrderStatus.DELIVERED.name,
            ratingStars = 5L,
            reviewComment = "Crisp greens delivered fast!"
        )

        composeRule.setContent {
            IsokoGoTheme {
                var cart by remember { mutableStateOf(CartUiState()) }
                StoreDetailScreen(
                    store = store,
                    selectedSector = "Kimironko",
                    cartState = cart,
                    extraReviewsCount = 1,
                    extraRatingSum = 5L,
                    userReviews = listOf(ratedOrder),
                    availableStockLookup = { it.stockCount },
                    onBack = {},
                    onAddProduct = { product ->
                        val next = cart.quantities.toMutableMap()
                        val cur = next[product.id] ?: 0
                        if (cur < product.stockCount) {
                            next[product.id] = cur + 1
                            cart = cart.copy(storeId = store.id, quantities = next)
                        }
                    },
                    onDecrementProduct = {},
                    onOpenCart = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Filter to Food Rescue and add low-stock rescue item up to its stock cap
        composeRule.onNodeWithTag("store_filter_rescue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_detail_list")
            .performScrollToNode(hasTestTag("add_item_${lowStock.id}"))
        composeRule.onNodeWithTag("add_item_${lowStock.id}").performClick()
        composeRule.waitForIdle()
        repeat(lowStock.stockCount - 1) {
            composeRule.onNodeWithTag("inc_item_${lowStock.id}").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("inc_item_${lowStock.id}").assertIsNotEnabled()
        composeRule.onNodeWithTag("view_basket_bar").assertIsDisplayed()

        // Verify out-of-stock item exists and user's verified review is displayed below aisles
        assertEquals(0, outOfStock.stockCount)
        composeRule.onNodeWithTag("store_detail_list")
            .performScrollToNode(hasText("\"Crisp greens delivered fast!\""))
        composeRule.onNodeWithText("\"Crisp greens delivered fast!\"").assertIsDisplayed()
    }

    @Test
    fun `checkout enforces minimum order, city matching, and delivery mode switch`() {
        val store = RwandaGroceryCatalog.getStoreById("kgl_simba_kimihurura")!! // Min order 5,000 RWF in Kigali
        val cheapProduct = RwandaGroceryCatalog.getProductsForStore(store.id)
            .first { it.stockCount > 2 && it.priceRwf < store.minOrderRwf }
        val huyeAddress = DeliveryAddress(
            id = "addr_huye",
            label = "Campus",
            city = "Huye",
            sector = "Ngoma",
            streetLandmark = "NR1 Road",
            phoneNumber = "+250788111222",
            primaryAddress = true
        )
        val kigaliAddress = DeliveryAddress(
            id = "addr_kgl",
            label = "Home",
            city = "Kigali",
            sector = "Kacyiru",
            streetLandmark = "KG 7 Ave",
            phoneNumber = "+250788333444",
            primaryAddress = false
        )

        var placedCity = ""
        composeRule.setContent {
            IsokoGoTheme {
                var addresses by remember { mutableStateOf(listOf(huyeAddress)) }
                var cart by remember {
                    mutableStateOf(
                        CartUiState(
                            storeId = store.id,
                            quantities = mapOf(cheapProduct.id to 1)
                        )
                    )
                }
                CartCheckoutScreen(
                    cartState = cart,
                    addressesState = UiState.Success(addresses),
                    selectedCityName = "Kigali",
                    selectedSector = "Kacyiru",
                    isSubmitting = false,
                    availableStockLookup = { it.stockCount },
                    onBack = {},
                    onAddProduct = { p ->
                        val next = cart.quantities.toMutableMap()
                        next[p.id] = (next[p.id] ?: 0) + 1
                        cart = cart.copy(quantities = next)
                    },
                    onDecrementProduct = {},
                    onClearCart = { addresses = addresses + kigaliAddress },
                    onSelectPayment = {},
                    onSelectDeliveryMode = { mode -> cart = cart.copy(selectedDeliveryMode = mode) },
                    onDeliveryNoteChange = {},
                    onSaveAddress = { _, _, _, _, _, _, _, _, _ -> },
                    onPlaceOrder = { _, city, _, _ -> placedCity = city }
                )
            }
        }
        composeRule.waitForIdle()

        // Below minOrder -> Place Order disabled & warning shown
        composeRule.onNodeWithTag("min_order_warning_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("place_order_button").assertIsNotEnabled()

        // Increase quantity to meet minOrderRwf
        while (true) {
            try {
                composeRule.onNodeWithTag("min_order_warning_banner").assertIsDisplayed()
                composeRule.onNodeWithTag("inc_item_cart_${cheapProduct.id}").performClick()
                composeRule.waitForIdle()
            } catch (_: AssertionError) {
                break
            }
        }

        // Now min order met, Place Order enabled, and Huye mismatch warning is visible
        composeRule.onNodeWithTag("place_order_button").assertIsEnabled()
        composeRule.onNodeWithTag("checkout_list")
            .performScrollToNode(hasTestTag("city_mismatch_warning_card"))
        composeRule.onNodeWithTag("city_mismatch_warning_card").assertIsDisplayed()

        // Switch to Grouped Route and verify Kigali address selection enables order placement
        composeRule.onNodeWithTag("checkout_list")
            .performScrollToNode(hasTestTag("delivery_mode_grouped"))
        composeRule.onNodeWithTag("delivery_mode_grouped").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("clear_cart_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("place_order_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Kigali", placedCity)
    }

    @Test
    fun `order tracking displays rating form when delivered and submits stars and comment`() {
        val deliveredOrder = GroceryOrder(
            id = "ord_deliv",
            orderNumber = "ISK-7777",
            storeId = "kgl_kimironko",
            storeName = "Kimironko Fresh Market",
            city = "Kigali",
            deliveryAddressText = "Kimironko, KG 11 Ave, Kigali",
            recipientPhone = "+250788000111",
            paymentMethod = PaymentMethod.MTN_MOMO.name,
            deliveryMode = DeliveryMode.GROUPED.name,
            status = OrderStatus.DELIVERED.name,
            subtotalRwf = 4200L,
            deliveryFeeRwf = 700L,
            deliveryDiscountRwf = 800L,
            totalRwf = 4900L,
            itemCount = 2L,
            itemsSummary = listOf("2x Fresh Produce — 4,200 RWF"),
            riderName = "Diane Uwimana",
            etaMinutes = 0L
        )
        var submittedStars = 0
        var submittedComment = ""

        composeRule.setContent {
            IsokoGoTheme {
                OrderTrackingScreen(
                    order = deliveredOrder,
                    isOrdersLoaded = true,
                    isSubmitting = false,
                    onBack = {},
                    onAdvanceStatus = {},
                    onCancelOrder = {},
                    onRateOrder = { _, stars, comment ->
                        submittedStars = stars
                        submittedComment = comment
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("order_tracking_list")
            .performScrollToNode(hasTestTag("submit_rating_button"))
        composeRule.onNodeWithTag("rate_star_4").performClick()
        composeRule.onNodeWithTag("rate_comment_input").performTextInput("Fresh avocados!")
        composeRule.onNodeWithTag("submit_rating_button").performClick()
        composeRule.waitForIdle()

        assertEquals(4, submittedStars)
        assertEquals("Fresh avocados!", submittedComment)
    }

    @Test
    fun `orders, addresses, and checkout error states render retry buttons and invoke callbacks`() {
        var ordersRetried = false
        var addressesRetried = false
        var checkoutAddressesRetried = false
        var trackingRetried = false

        val store = RwandaGroceryCatalog.getStoreById("kgl_kimironko")!!
        val product = RwandaGroceryCatalog.getProductsForStore(store.id).first { it.stockCount > 0 }
        var step by mutableStateOf(0)

        composeRule.setContent {
            IsokoGoTheme {
                when (step) {
                    0 -> OrdersScreen(
                        ordersState = UiState.Error("Offline"),
                        onOpenOrder = {},
                        onExploreMarkets = {},
                        onRetry = { ordersRetried = true }
                    )
                    1 -> AddressesScreen(
                        addressesState = UiState.Error("Offline"),
                        defaultCityName = "Kigali",
                        defaultSector = "Kimironko",
                        isSubmitting = false,
                        onSaveAddress = { _, _, _, _, _, _, _, _, _ -> },
                        onSetPrimary = {},
                        onDeleteAddress = {},
                        onRetry = { addressesRetried = true }
                    )
                    2 -> OrderTrackingScreen(
                        order = null,
                        isOrdersLoaded = true,
                        isSubmitting = false,
                        onBack = {},
                        onAdvanceStatus = {},
                        onCancelOrder = {},
                        onRateOrder = { _, _, _ -> },
                        ordersErrorMessage = "Network error",
                        onRetryOrders = { trackingRetried = true }
                    )
                    else -> CartCheckoutScreen(
                        cartState = CartUiState(storeId = store.id, quantities = mapOf(product.id to 1)),
                        addressesState = UiState.Error("Offline"),
                        selectedCityName = "Kigali",
                        selectedSector = "Kimironko",
                        isSubmitting = false,
                        availableStockLookup = { it.stockCount },
                        onBack = {},
                        onAddProduct = {},
                        onDecrementProduct = {},
                        onClearCart = {},
                        onSelectPayment = {},
                        onSelectDeliveryMode = {},
                        onDeliveryNoteChange = {},
                        onSaveAddress = { _, _, _, _, _, _, _, _, _ -> },
                        onPlaceOrder = { _, _, _, _ -> },
                        onRetryAddresses = { checkoutAddressesRetried = true }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("retry_orders_button").performClick()
        assertTrue(ordersRetried)

        step = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("retry_addresses_button").performClick()
        assertTrue(addressesRetried)

        step = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("retry_tracking_orders_button").performClick()
        assertTrue(trackingRetried)

        step = 3
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("checkout_list")
            .performScrollToNode(hasTestTag("checkout_retry_addresses_button"))
        composeRule.onNodeWithTag("checkout_retry_addresses_button").performClick()
        assertTrue(checkoutAddressesRetried)
    }
}
