package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.repository.IsokoRepository
import com.example.ui.components.SwitchStoreConfirmationDialog
import com.example.ui.screens.AddressesScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.ExploreMarketsScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.viewmodel.IsokoViewModel
import com.google.firebase.firestore.FirebaseFirestore

object IsokoRoutes {
    const val EXPLORE = "explore"
    const val ORDERS = "orders"
    const val ADDRESSES = "addresses"
    const val PROFILE = "profile"
    const val CART = "cart"
    const val STORE_DETAIL = "store/{storeId}"
    const val ORDER_TRACKING = "order/{orderId}"

    fun storeDetail(storeId: String) = "store/$storeId"
    fun orderTracking(orderId: String) = "order/$orderId"
}

private enum class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    EXPLORE(
        route = IsokoRoutes.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_tab_explore"
    ),
    ORDERS(
        route = IsokoRoutes.ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_tab_orders"
    ),
    ADDRESSES(
        route = IsokoRoutes.ADDRESSES,
        labelRes = R.string.nav_addresses,
        selectedIcon = Icons.Filled.LocationOn,
        unselectedIcon = Icons.Outlined.LocationOn,
        testTag = "nav_tab_addresses"
    ),
    PROFILE(
        route = IsokoRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile"
    )
}

@Composable
fun IsokoApp(
    currentUserId: String,
    userName: String?,
    userEmail: String?
) {
    val viewModel: IsokoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                IsokoViewModel(IsokoRepository(db), currentUserId)
            }
        }
    )

    val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val selectedCityId by viewModel.selectedCityId.collectAsStateWithLifecycle()
    val selectedSector by viewModel.selectedSector.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartState by viewModel.cart.collectAsStateWithLifecycle()
    val purchasedStockCounts by viewModel.purchasedStockCounts.collectAsStateWithLifecycle()
    val switchStorePrompt by viewModel.switchStorePrompt.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val selectedCity = RwandaGroceryCatalog.getCityById(selectedCityId)
    val allOrders = (ordersState as? UiState.Success)?.data ?: emptyList()
    val activeOrdersCount = allOrders.count { !it.parsedStatus.isTerminal }
    val ratedOrdersByStore = remember(allOrders) {
        allOrders.filter { it.ratingStars != null }.groupBy { it.storeId }
    }
    val extraReviewsByStore = remember(ratedOrdersByStore) {
        ratedOrdersByStore.mapValues { (_, list) -> list.size }
    }
    val extraRatingSumByStore = remember(ratedOrdersByStore) {
        ratedOrdersByStore.mapValues { (_, list) -> list.sumOf { it.ratingStars ?: 0L } }
    }
    val stockLookup = remember(purchasedStockCounts) {
        { product: com.example.data.model.GroceryProduct ->
            (product.stockCount - (purchasedStockCounts[product.id] ?: 0)).coerceAtLeast(0)
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in TopTab.entries.map { it.route }
    val hasStickyBottomCta = cartState.totalItemCount > 0 && (
        currentRoute == IsokoRoutes.EXPLORE ||
            currentRoute == IsokoRoutes.STORE_DETAIL ||
            currentRoute == IsokoRoutes.CART
        )

    val context = androidx.compose.ui.platform.LocalContext.current
    val activeLanguage = com.example.i18n.LocalAppLanguage.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage, activeLanguage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg.resolve(context))
        viewModel.consumeFeedbackMessage()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .then(
                            if (!showTopLevelChrome) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            else Modifier
                        )
                        .padding(bottom = if (hasStickyBottomCta) 78.dp else 0.dp)
                )
            },
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (showTopLevelChrome && !useNavigationRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab == TopTab.ORDERS && activeOrdersCount > 0) {
                                                Badge { Text(activeOrdersCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab == TopTab.ORDERS && activeOrdersCount > 0) {
                                                Badge { Text(activeOrdersCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = IsokoRoutes.EXPLORE,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    composable(IsokoRoutes.EXPLORE) {
                        ExploreMarketsScreen(
                            selectedCity = selectedCity,
                            selectedSector = selectedSector,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            cartState = cartState,
                            extraReviewsByStore = extraReviewsByStore,
                            extraRatingSumByStore = extraRatingSumByStore,
                            availableStockLookup = stockLookup,
                            onSelectCity = viewModel::selectCity,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onAddProduct = { product ->
                                viewModel.addProductToCart(product, showAddedFeedback = true)
                            },
                            onDecrementProduct = viewModel::decrementProductInCart,
                            onOpenStore = { store ->
                                navController.navigate(IsokoRoutes.storeDetail(store.id))
                            },
                            onOpenStoreById = { storeId ->
                                navController.navigate(IsokoRoutes.storeDetail(storeId))
                            },
                            onOpenCart = {
                                navController.navigate(IsokoRoutes.CART)
                            }
                        )
                    }

                    composable(
                        route = IsokoRoutes.STORE_DETAIL,
                        arguments = listOf(navArgument("storeId") { type = NavType.StringType })
                    ) { entry ->
                        val storeId = entry.arguments?.getString("storeId") ?: ""
                        val store = RwandaGroceryCatalog.getStoreById(storeId)
                        if (store != null) {
                            StoreDetailScreen(
                                store = store,
                                selectedSector = selectedSector,
                                cartState = cartState,
                                extraReviewsCount = extraReviewsByStore[store.id] ?: 0,
                                extraRatingSum = extraRatingSumByStore[store.id] ?: 0L,
                                userReviews = ratedOrdersByStore[store.id] ?: emptyList(),
                                availableStockLookup = stockLookup,
                                onBack = { navController.popBackStack() },
                                onAddProduct = { product ->
                                    viewModel.addProductToCart(product, showAddedFeedback = false)
                                },
                                onDecrementProduct = viewModel::decrementProductInCart,
                                onOpenCart = { navController.navigate(IsokoRoutes.CART) },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = MaterialTheme.shapes.extraLarge
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.store_unavailable),
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        Button(onClick = { navController.popBackStack() }) {
                                            Text(stringResource(R.string.back_to_markets))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    composable(IsokoRoutes.CART) {
                        CartCheckoutScreen(
                            cartState = cartState,
                            addressesState = addressesState,
                            selectedCityName = selectedCity.name,
                            selectedSector = selectedSector,
                            isSubmitting = isSubmitting,
                            availableStockLookup = stockLookup,
                            onBack = { navController.popBackStack() },
                            onAddProduct = { product ->
                                viewModel.addProductToCart(product, showAddedFeedback = false)
                            },
                            onDecrementProduct = viewModel::decrementProductInCart,
                            onClearCart = viewModel::clearCart,
                            onSelectPayment = viewModel::selectPaymentMethod,
                            onSelectDeliveryMode = viewModel::selectDeliveryMode,
                            onDeliveryNoteChange = viewModel::updateDeliveryNote,
                            onSaveAddress = viewModel::saveAddress,
                            onPlaceOrder = { addressText, deliveryCity, deliverySector, phone ->
                                viewModel.placeOrder(
                                    deliveryAddressText = addressText,
                                    deliveryCity = deliveryCity,
                                    deliverySector = deliverySector,
                                    recipientPhone = phone,
                                    productNameResolver = { context.getString(it.nameRes) },
                                    unitResolver = { context.getString(it.unitRes) }
                                ) { orderId ->
                                    navController.navigate(IsokoRoutes.orderTracking(orderId)) {
                                        popUpTo(IsokoRoutes.EXPLORE)
                                    }
                                }
                            },
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            onRetryAddresses = viewModel::retryAddresses
                        )
                    }

                    composable(IsokoRoutes.ORDERS) {
                        OrdersScreen(
                            ordersState = ordersState,
                            onOpenOrder = { order ->
                                navController.navigate(IsokoRoutes.orderTracking(order.id))
                            },
                            onExploreMarkets = {
                                navController.navigate(IsokoRoutes.EXPLORE) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onRetry = viewModel::retryOrders
                        )
                    }

                    composable(
                        route = IsokoRoutes.ORDER_TRACKING,
                        arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                    ) { entry ->
                        val orderId = entry.arguments?.getString("orderId") ?: ""
                        val order = allOrders.firstOrNull { it.id == orderId }
                        OrderTrackingScreen(
                            order = order,
                            isOrdersLoaded = ordersState !is UiState.Loading,
                            isSubmitting = isSubmitting,
                            onBack = { navController.popBackStack() },
                            onAdvanceStatus = viewModel::advanceOrderStatus,
                            onCancelOrder = viewModel::cancelOrder,
                            onRateOrder = viewModel::rateOrder,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            ordersErrorMessage = (ordersState as? UiState.Error)?.message,
                            onRetryOrders = viewModel::retryOrders
                        )
                    }

                    composable(IsokoRoutes.ADDRESSES) {
                        AddressesScreen(
                            addressesState = addressesState,
                            defaultCityName = selectedCity.name,
                            defaultSector = selectedSector,
                            isSubmitting = isSubmitting,
                            onSaveAddress = viewModel::saveAddress,
                            onSetPrimary = viewModel::setPrimaryAddress,
                            onDeleteAddress = viewModel::deleteAddress,
                            onRetry = viewModel::retryAddresses
                        )
                    }

                    composable(IsokoRoutes.PROFILE) {
                        ProfileScreen(
                            userName = userName,
                            userEmail = userEmail,
                            addressesState = addressesState,
                            ordersState = ordersState
                        )
                    }
                }
            }
        }
    }

    if (switchStorePrompt != null) {
        SwitchStoreConfirmationDialog(
            prompt = switchStorePrompt!!,
            onConfirm = { viewModel.confirmSwitchStoreCart() },
            onDismiss = { viewModel.dismissSwitchStorePrompt() }
        )
    }
}
