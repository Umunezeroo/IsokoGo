package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.RwandaGroceryCatalog
import com.example.data.firebase.UiState
import com.example.data.model.GroceryOrder
import com.example.data.model.OrderStatus
import com.example.ui.components.OrderStatusChip

@Composable
fun OrdersScreen(
    ordersState: UiState<List<GroceryOrder>>,
    onOpenOrder: (GroceryOrder) -> Unit,
    onExploreMarkets: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {}
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            Text(
                text = stringResource(R.string.orders_screen_title),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )

            when (ordersState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = ordersState.message.ifBlank {
                                        stringResource(R.string.msg_err_load_orders)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Button(
                                    onClick = onRetry,
                                    modifier = Modifier.testTag("retry_orders_button")
                                ) {
                                    Text(stringResource(R.string.btn_retry))
                                }
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val orders = ordersState.data
                    if (orders.isEmpty()) {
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
                                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.orders_empty_title),
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = stringResource(R.string.orders_empty_body),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = onExploreMarkets,
                                        modifier = Modifier.testTag("empty_orders_explore_button")
                                    ) {
                                        Text(stringResource(R.string.btn_explore_markets))
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(orders, key = { it.id }) { order ->
                                OrderSummaryCard(
                                    order = order,
                                    onClick = { onOpenOrder(order) }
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
private fun OrderSummaryCard(
    order: GroceryOrder,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.storeName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.order_meta_row,
                            order.orderNumber,
                            order.city,
                            stringResource(order.parsedDeliveryMode.titleRes)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OrderStatusChip(status = order.parsedStatus)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = order.deliveryAddressText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val baseSummary = stringResource(
                    R.string.order_items_payment,
                    order.itemCount.toInt(),
                    stringResource(order.parsedPayment.titleRes)
                )
                val ratedSuffix = if (order.ratingStars != null) {
                    " " + stringResource(R.string.order_rated_suffix, order.ratingStars.toInt())
                } else ""
                Text(
                    text = baseSummary + ratedSuffix,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = RwandaGroceryCatalog.formatRwf(order.totalRwf),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: GroceryOrder?,
    isOrdersLoaded: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onAdvanceStatus: (GroceryOrder) -> Unit,
    onCancelOrder: (GroceryOrder) -> Unit,
    onRateOrder: (GroceryOrder, Int, String) -> Unit,
    modifier: Modifier = Modifier,
    ordersErrorMessage: String? = null,
    onRetryOrders: () -> Unit = {}
) {
    var selectedStars by remember(order?.id) { mutableIntStateOf(5) }
    var reviewComment by remember(order?.id) { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("order_tracking_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_orders)
                    )
                }
                Text(
                    text = order?.orderNumber ?: stringResource(R.string.delivery_tracking_title),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (order == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isOrdersLoaded) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = stringResource(R.string.loading_delivery_details),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else if (ordersErrorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.extraLarge,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = ordersErrorMessage.ifBlank {
                                        stringResource(R.string.msg_err_load_orders)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Button(
                                    onClick = onRetryOrders,
                                    modifier = Modifier.testTag("retry_tracking_orders_button")
                                ) {
                                    Text(stringResource(R.string.btn_retry))
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.extraLarge,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.order_not_found_title),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = stringResource(R.string.order_not_found_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(onClick = onBack) {
                                    Text(stringResource(R.string.btn_back_to_orders))
                                }
                            }
                        }
                    }
                }
            } else {
                val status = order.parsedStatus
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.testTag("order_tracking_list")
                ) {
                    // Rider Visual Header
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .clip(MaterialTheme.shapes.large)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_delivery_rider),
                                contentDescription = stringResource(R.string.cd_delivery_rider),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Status & ETA Card
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (status) {
                                                OrderStatus.PLACED -> stringResource(R.string.status_headline_placed, order.storeName)
                                                OrderStatus.PACKING -> stringResource(R.string.status_headline_packing)
                                                OrderStatus.ON_THE_WAY -> stringResource(R.string.status_headline_on_the_way, order.riderName)
                                                OrderStatus.DELIVERED -> stringResource(R.string.status_headline_delivered)
                                                OrderStatus.CANCELLED -> stringResource(R.string.status_headline_cancelled)
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (status.isTerminal) {
                                                "${stringResource(order.parsedDeliveryMode.titleRes)} • ${stringResource(status.labelRes)}"
                                            } else {
                                                stringResource(
                                                    R.string.order_active_meta,
                                                    stringResource(order.parsedDeliveryMode.titleRes),
                                                    order.etaMinutes.toInt(),
                                                    order.riderName
                                                )
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OrderStatusChip(status = status)
                                }

                                if (status != OrderStatus.CANCELLED) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    DeliveryStepRow(
                                        icon = Icons.Filled.ShoppingBag,
                                        title = stringResource(R.string.step_received, order.storeName),
                                        completed = status.stepIndex >= 0,
                                        active = status.stepIndex == 0
                                    )
                                    DeliveryStepRow(
                                        icon = Icons.Filled.Inventory2,
                                        title = stringResource(R.string.step_packed),
                                        completed = status.stepIndex >= 1,
                                        active = status.stepIndex == 1
                                    )
                                    DeliveryStepRow(
                                        icon = Icons.Filled.DeliveryDining,
                                        title = stringResource(R.string.step_rider, order.city),
                                        completed = status.stepIndex >= 2,
                                        active = status.stepIndex == 2
                                    )
                                    DeliveryStepRow(
                                        icon = Icons.Filled.CheckCircle,
                                        title = stringResource(R.string.step_delivered),
                                        completed = status.stepIndex >= 3,
                                        active = status.stepIndex == 3
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Rider Simulation / Cancel Controls
                    if (!status.isTerminal) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onAdvanceStatus(order) },
                                    enabled = !isSubmitting,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("advance_order_status_button")
                                ) {
                                    Text(
                                        when (status) {
                                            OrderStatus.PLACED -> stringResource(R.string.sim_start_packing)
                                            OrderStatus.PACKING -> stringResource(R.string.sim_rider_dispatched)
                                            OrderStatus.ON_THE_WAY -> stringResource(R.string.sim_mark_delivered)
                                            else -> stringResource(R.string.btn_update)
                                        }
                                    )
                                }

                                if (status == OrderStatus.PLACED || status == OrderStatus.PACKING) {
                                    OutlinedButton(
                                        onClick = { onCancelOrder(order) },
                                        enabled = !isSubmitting,
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.testTag("cancel_order_button")
                                    ) {
                                        Text(stringResource(R.string.btn_cancel))
                                    }
                                }
                            }
                        }
                    }

                    // Seller Verification & Post-Delivery Rating Card
                    if (status == OrderStatus.DELIVERED) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (order.ratingStars == null) {
                                        Text(
                                            text = stringResource(R.string.rate_store_title, order.storeName),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = stringResource(R.string.rate_store_subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            (1..5).forEach { star ->
                                                IconButton(
                                                    onClick = { selectedStars = star },
                                                    modifier = Modifier.testTag("rate_star_$star")
                                                ) {
                                                    Icon(
                                                        imageVector = if (star <= selectedStars) {
                                                            Icons.Filled.Star
                                                        } else {
                                                            Icons.Outlined.StarOutline
                                                        },
                                                        contentDescription = stringResource(R.string.cd_rate_stars, star),
                                                        tint = if (star <= selectedStars) {
                                                            MaterialTheme.colorScheme.tertiary
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        OutlinedTextField(
                                            value = reviewComment,
                                            onValueChange = { reviewComment = it.take(200) },
                                            label = { Text(stringResource(R.string.rate_comment_label)) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("rate_comment_input")
                                        )
                                        Button(
                                            onClick = { onRateOrder(order, selectedStars, reviewComment) },
                                            enabled = !isSubmitting,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("submit_rating_button")
                                        ) {
                                            if (isSubmitting) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(stringResource(R.string.submitting_review))
                                            } else {
                                                Text(stringResource(R.string.submit_stars_review, selectedStars))
                                            }
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary
                                            )
                                            Text(
                                                text = stringResource(
                                                    R.string.you_rated_store,
                                                    order.storeName,
                                                    order.ratingStars.toInt()
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (!order.reviewComment.isNullOrBlank()) {
                                            Text(
                                                text = "\"${order.reviewComment}\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Receipt & Address Card
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = MaterialTheme.shapes.large,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.delivery_details_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = order.deliveryAddressText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = stringResource(
                                        R.string.phone_payment_line,
                                        order.recipientPhone,
                                        stringResource(order.parsedPayment.titleRes)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!order.deliveryNote.isNullOrBlank()) {
                                    Text(
                                        text = stringResource(R.string.note_line, order.deliveryNote),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                Text(
                                    text = stringResource(R.string.items_section_title, order.itemCount.toInt()),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                order.itemsSummary.forEach { line ->
                                    Text(
                                        text = "• $line",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        stringResource(R.string.subtotal_label),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        RwandaGroceryCatalog.formatRwf(order.subtotalRwf),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        stringResource(
                                            R.string.delivery_fee_mode,
                                            stringResource(order.parsedDeliveryMode.titleRes)
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        RwandaGroceryCatalog.formatRwf(order.deliveryFeeRwf),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (order.deliveryDiscountRwf > 0L) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            stringResource(R.string.route_opt_savings),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "-${RwandaGroceryCatalog.formatRwf(order.deliveryDiscountRwf)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        stringResource(R.string.total_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        RwandaGroceryCatalog.formatRwf(order.totalRwf),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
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
}

@Composable
private fun DeliveryStepRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    completed: Boolean,
    active: Boolean
) {
    val tint = if (completed) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Surface(
            color = if (completed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = CircleShape
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(7.dp)
                    .size(16.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
