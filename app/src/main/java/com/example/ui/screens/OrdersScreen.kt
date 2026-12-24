package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.FulfilmentType
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.PriceBreakdownRow
import com.example.ui.components.SubScreenHeader
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipSuccess
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    uiState: SipPortUiState,
    onOpenCart: () -> Unit,
    onExplore: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onReorder: (Order) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val list = if (selectedTab == 0) uiState.activeOrders else uiState.pastOrders

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Orders", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                Text("Track live orders & reorder favourites", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
            }
            CartBadgeIconButton(uiState.cartSummary.itemCount, onOpenCart)
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SipCream,
            contentColor = SipTeal,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = SipTeal
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Active (${uiState.activeOrders.size})", color = if (selectedTab == 0) SipNavy else SipSlateMuted) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Past (${uiState.pastOrders.size})", color = if (selectedTab == 1) SipNavy else SipSlateMuted) }
            )
        }

        if (list.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.ReceiptLong,
                title = if (selectedTab == 0) "No active orders" else "No completed orders yet",
                message = "Explore participating Kano shops to place your next drink or shawarma order.",
                actionLabel = "Explore Shops",
                onAction = onExplore,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { it.id }) { order ->
                    OrderSummaryCard(
                        order = order,
                        onClick = { onOpenOrderDetail(order.id) },
                        onReorder = { onReorder(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: Order,
    onClick: () -> Unit,
    onReorder: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("order_card_${order.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SipWhite,
        border = BorderStroke(1.dp, SipBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.reference, style = MaterialTheme.typography.labelLarge, color = SipTeal)
                OrderStatusChip(order.status)
            }
            Text(order.merchantName, style = MaterialTheme.typography.titleMedium, color = SipNavy)
            Text(
                text = order.items.joinToString(", ") { "${it.quantity}× ${it.productName}" },
                style = MaterialTheme.typography.bodyMedium,
                color = SipSlateMuted,
                maxLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.fulfilmentType.label} • ${dateFmt.format(Date(order.createdAtMillis))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SipSlateMuted
                    )
                    Text(
                        text = MoneyFormatter.formatKobo(order.totalKobo),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SipCharcoal
                    )
                }
                if (order.status == OrderStatus.COMPLETED || order.status == OrderStatus.CANCELLED) {
                    OutlinedButton(
                        onClick = onReorder,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SipTeal)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null, tint = SipTeal, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reorder", color = SipTeal)
                    }
                } else {
                    Text("Track →", style = MaterialTheme.typography.labelLarge, color = SipTeal)
                }
            }
        }
    }
}

@Composable
fun OrderDetailScreen(
    order: Order,
    onBack: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onCancelOrder: () -> Unit,
    onReorder: () -> Unit
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    val timelineSteps = remember(order.fulfilmentType) {
        when (order.fulfilmentType) {
            FulfilmentType.DELIVERY -> listOf(
                OrderStatus.PLACED,
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.AWAITING_RIDER,
                OrderStatus.OUT_FOR_DELIVERY,
                OrderStatus.COMPLETED
            )
            FulfilmentType.PICKUP, FulfilmentType.IN_STORE_QR -> listOf(
                OrderStatus.PLACED,
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.READY_FOR_PICKUP,
                OrderStatus.COMPLETED
            )
        }
    }
    val currentStepIndex = order.status.stepIndex

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = SipWhite,
            title = { Text("Cancel order ${order.reference}?", color = SipNavy) },
            text = { Text("Cancellation is permitted before preparation starts. Verified sandbox payments will be marked refunded.") },
            confirmButton = {
                Button(
                    onClick = { showCancelDialog = false; onCancelOrder() },
                    colors = ButtonDefaults.buttonColors(containerColor = SipError),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Cancel Order") }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Order", color = SipNavy) }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = SipWhite,
            title = { Text("SipPort Kano Support", color = SipNavy) },
            text = {
                Text(
                    "Need help with ${order.reference}?\n\nPhone: +234 800 SIP PORT\nEmail: support@sipport.demo\n\nLive ticket escalation connects when the shared backend is deployed."
                )
            },
            confirmButton = {
                Button(onClick = { showSupportDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = SipTeal)) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader("Order ${order.reference}", order.merchantName, onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Hero
            Surface(shape = RoundedCornerShape(16.dp), color = SipNavy, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(order.status.label, style = MaterialTheme.typography.headlineMedium, color = SipWhite)
                        DemoNoticeChip("Live Demo")
                    }
                    Text(
                        text = "${order.branchName} • ${order.fulfilmentType.label}" +
                            (order.stationLabel?.let { " ($it)" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SipWhite.copy(alpha = 0.85f)
                    )
                    if (!order.deliveryAddress.isNullOrBlank()) {
                        Text("Deliver to: ${order.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = SipWhite.copy(alpha = 0.78f))
                    }
                    Text("ETA / Slot: ${order.estimatedMinutes}", style = MaterialTheme.typography.labelSmall, color = SipTealContainer)
                }
            }

            // Advance Live Status Demo Control
            if (order.status != OrderStatus.COMPLETED && order.status != OrderStatus.CANCELLED) {
                Button(
                    onClick = onAdvanceStatus,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("advance_order_status_button")
                ) {
                    Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simulate Next Status Update")
                }
            }

            // Order Timeline
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SipWhite,
                border = BorderStroke(1.dp, SipBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Order Timeline", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    if (order.status == OrderStatus.CANCELLED) {
                        Text("This order was cancelled. Payment status: ${order.paymentStatus.label}.", color = SipError, style = MaterialTheme.typography.bodyMedium)
                    } else {
                        timelineSteps.forEach { step ->
                            val done = currentStepIndex >= step.stepIndex
                            val isCurrent = order.status == step
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (done) SipTeal else SipBorder),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = SipWhite, modifier = Modifier.size(15.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = step.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (done) SipNavy else SipSlateMuted
                                )
                            }
                        }
                    }
                }
            }

            // Items
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SipWhite,
                border = BorderStroke(1.dp, SipBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Order Items", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    order.items.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.quantity}× ${item.productName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = SipNavy)
                                Text(item.customizationSummary, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            }
                            Text(MoneyFormatter.formatKobo(item.lineTotalKobo), style = MaterialTheme.typography.bodyMedium, color = SipCharcoal)
                        }
                    }
                    HorizontalDivider(color = SipBorder)
                    PriceBreakdownRow("Subtotal", MoneyFormatter.formatKobo(order.subtotalKobo))
                    if (order.discountKobo > 0) PriceBreakdownRow("Discount", "-${MoneyFormatter.formatKobo(order.discountKobo)}", SipSuccess)
                    PriceBreakdownRow("Delivery", if (order.deliveryFeeKobo == 0L) "FREE" else MoneyFormatter.formatKobo(order.deliveryFeeKobo))
                    PriceBreakdownRow("Service Fee", MoneyFormatter.formatKobo(order.serviceFeeKobo))
                    HorizontalDivider(color = SipBorder)
                    PriceBreakdownRow("Total", MoneyFormatter.formatKobo(order.totalKobo), SipNavy, true)
                }
            }

            // Payment & Loyalty Info
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SipWhite,
                border = BorderStroke(1.dp, SipBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Payment & Rewards", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    Spacer(Modifier.height(6.dp))
                    PriceBreakdownRow("Method", order.paymentMethod.label)
                    PriceBreakdownRow("Reference", order.paymentReference)
                    PriceBreakdownRow("Status", order.paymentStatus.label, if (order.paymentStatus.name == "VERIFIED") SipSuccess else SipCharcoal)
                    PriceBreakdownRow(
                        label = "Loyalty Points",
                        value = if (order.loyaltyCredited) "+${order.loyaltyPointsAwarded} pts credited" else "${order.loyaltyPointsAwarded} pts on completion",
                        valueColor = SipTeal
                    )
                }
            }

            // Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showSupportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp), tint = SipNavy)
                    Spacer(Modifier.width(6.dp))
                    Text("Support", color = SipNavy)
                }
                if (order.status.canCancel) {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SipError),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("cancel_order_button")
                    ) {
                        Text("Cancel Order", color = SipError)
                    }
                } else {
                    Button(
                        onClick = onReorder,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SipNavy),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reorder")
                    }
                }
            }
        }
    }
}
