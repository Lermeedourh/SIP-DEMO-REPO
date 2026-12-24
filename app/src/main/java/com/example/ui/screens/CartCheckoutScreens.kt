package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.DemoCatalog
import com.example.domain.model.Address
import com.example.domain.model.FulfilmentType
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Order
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PriceBreakdownRow
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.resolveSipPortDrawable
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipErrorContainer
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrangeContainer
import com.example.ui.theme.SipOrangeDark
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipSuccess
import com.example.ui.theme.SipSuccessContainer
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite
import java.util.UUID

@Composable
fun CartScreen(
    uiState: SipPortUiState,
    onBack: () -> Unit,
    onExplore: () -> Unit,
    onUpdateQuantity: (localId: String, newQty: Int) -> Unit,
    onRemoveItem: (localId: String) -> Unit,
    onEditItemProduct: (productId: String) -> Unit,
    onClearCart: () -> Unit,
    onApplyPromo: (String) -> Unit,
    onRemovePromo: () -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val summary = uiState.cartSummary
    var promoInput by remember { mutableStateOf(summary.appliedPromoCode.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader(
            title = "Shopping Cart",
            subtitle = summary.merchantName?.let { "$it • Single-merchant checkout" },
            onBack = onBack,
            trailing = {
                if (!summary.isEmpty) {
                    TextButton(onClick = onClearCart) {
                        Text("Clear", color = SipError)
                    }
                }
            }
        )

        if (summary.isEmpty) {
            EmptyStateCard(
                icon = Icons.Filled.ShoppingBag,
                title = "Your SipPort cart is empty",
                message = "Browse Kano coffee shops, slush bars, and shawarma spots to start an order.",
                actionLabel = "Browse Shops",
                onAction = onExplore,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(summary.items, key = { it.localId }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SipWhite,
                        border = BorderStroke(1.dp, SipBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Image(
                                painter = painterResource(resolveSipPortDrawable(item.imageKey)),
                                contentDescription = item.productName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEditItemProduct(item.productId) }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = item.productName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SipNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveItem(item.localId) },
                                        modifier = Modifier.testTag("remove_cart_${item.productId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove item",
                                            tint = SipSlateMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (item.summaryText.isNotBlank()) {
                                    Text(
                                        text = item.summaryText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SipSlateMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = MoneyFormatter.formatKobo(item.lineTotalKobo),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SipCharcoal
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SipCream,
                                        border = BorderStroke(1.dp, SipBorder)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onUpdateQuantity(item.localId, item.quantity - 1) }) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = SipNavy, modifier = Modifier.size(16.dp))
                                            }
                                            Text(item.quantity.toString(), style = MaterialTheme.typography.labelLarge, color = SipNavy)
                                            IconButton(onClick = { onUpdateQuantity(item.localId, item.quantity + 1) }) {
                                                Icon(Icons.Filled.Add, contentDescription = "Increase", tint = SipNavy, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Promo Code Card
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SipWhite,
                        border = BorderStroke(1.dp, SipBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = SipTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Promo Code", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = promoInput,
                                    onValueChange = { promoInput = it.uppercase() },
                                    placeholder = { Text("Try SIPKANO or WELCOME500") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SipTeal,
                                        unfocusedBorderColor = SipBorder
                                    ),
                                    modifier = Modifier.weight(1f).testTag("cart_promo_input")
                                )
                                Button(
                                    onClick = { onApplyPromo(promoInput) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SipNavy),
                                    modifier = Modifier.height(52.dp).testTag("cart_apply_promo_button")
                                ) {
                                    Text("Apply")
                                }
                            }
                            if (summary.appliedPromoCode != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Applied: ${summary.appliedPromoCode}", style = MaterialTheme.typography.labelSmall, color = SipSuccess, fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { promoInput = ""; onRemovePromo() }) {
                                        Text("Remove", color = SipError)
                                    }
                                }
                            } else if (summary.promoError != null) {
                                Text(summary.promoError, style = MaterialTheme.typography.labelSmall, color = SipError)
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DemoCatalog.promoCodes.take(3).forEach { p ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SipTealContainer,
                                            modifier = Modifier.clickable {
                                                promoInput = p.code
                                                onApplyPromo(p.code)
                                            }
                                        ) {
                                            Text(
                                                text = p.code,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SipTeal,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Transparent Breakdown
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SipWhite,
                        border = BorderStroke(1.dp, SipBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Order Summary", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            Spacer(Modifier.height(8.dp))
                            PriceBreakdownRow("Subtotal", MoneyFormatter.formatKobo(summary.subtotalKobo))
                            if (summary.discountKobo > 0) {
                                PriceBreakdownRow(
                                    "Promo Discount (${summary.appliedPromoCode})",
                                    "-${MoneyFormatter.formatKobo(summary.discountKobo)}",
                                    valueColor = SipSuccess
                                )
                            }
                            PriceBreakdownRow(
                                label = if (uiState.checkoutFulfilmentType == FulfilmentType.DELIVERY) "Delivery Fee"
                                else "Fulfilment (${uiState.checkoutFulfilmentType.shortLabel})",
                                value = if (summary.deliveryFeeKobo == 0L) "FREE" else MoneyFormatter.formatKobo(summary.deliveryFeeKobo),
                                valueColor = if (summary.deliveryFeeKobo == 0L) SipSuccess else SipCharcoal
                            )
                            PriceBreakdownRow("Service Fee", MoneyFormatter.formatKobo(summary.serviceFeeKobo))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SipBorder)
                            PriceBreakdownRow(
                                label = "Total Payable",
                                value = MoneyFormatter.formatKobo(summary.totalKobo),
                                valueColor = SipNavy,
                                isBold = true
                            )
                        }
                    }
                }
            }

            Surface(color = SipWhite, shadowElevation = 8.dp) {
                Button(
                    onClick = onProceedToCheckout,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp)
                        .testTag("proceed_checkout_button")
                ) {
                    Text("Proceed to Checkout • ${MoneyFormatter.formatKobo(summary.totalKobo)}")
                }
            }
        }
    }
}

@Composable
fun CheckoutScreen(
    uiState: SipPortUiState,
    onBack: () -> Unit,
    onSelectFulfilment: (FulfilmentType) -> Unit,
    onManageAddresses: () -> Unit,
    onSubmitOrder: (FulfilmentType, Address?, String, PaymentMethod, String) -> Unit
) {
    val summary = uiState.cartSummary
    val qrActive = uiState.activeQrSession?.isValid == true && uiState.activeQrSession.merchantId == summary.merchantId
    var selectedFulfilment by remember(qrActive, uiState.checkoutFulfilmentType) {
        mutableStateOf(if (qrActive) FulfilmentType.IN_STORE_QR else uiState.checkoutFulfilmentType)
    }
    var selectedAddressId by remember(uiState.addresses) {
        mutableStateOf(uiState.defaultAddress?.id)
    }
    var selectedTime by remember { mutableStateOf("ASAP (20–30 min)") }
    var selectedPayment by remember(uiState.preferredPaymentMethod) { mutableStateOf(uiState.preferredPaymentMethod) }
    val idempotencyKey = remember(summary.items.size, summary.totalKobo) { UUID.randomUUID().toString() }

    val merchant = uiState.merchants.find { it.id == summary.merchantId }
    val timeSlots = remember(selectedFulfilment) {
        if (selectedFulfilment == FulfilmentType.IN_STORE_QR) listOf("In-Store Express (8–12 min)", "Prepare in 15 min")
        else listOf("ASAP (20–30 min)", "In 45 minutes", "Later today (6:00 PM)")
    }
    val chosenAddress = uiState.addresses.find { it.id == selectedAddressId } ?: uiState.defaultAddress

    // Recalculate preview fees dynamically using integer kobo
    val deliveryFee = when (selectedFulfilment) {
        FulfilmentType.DELIVERY -> {
            val promo = DemoCatalog.promoCodes.find { it.code == summary.appliedPromoCode }
            if (promo?.freeDelivery == true) 0L else (merchant?.deliveryFeeKobo ?: 70000L)
        }
        FulfilmentType.PICKUP, FulfilmentType.IN_STORE_QR -> 0L
    }
    val serviceFee = if (selectedFulfilment == FulfilmentType.IN_STORE_QR) 10000L else 15000L
    val finalTotal = (summary.subtotalKobo - summary.discountKobo + deliveryFee + serviceFee).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader("Checkout", summary.merchantName ?: "SipPort Order", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DemoNoticeChip("Sandbox Checkout • Prices verified by server in production")

            // Fulfilment Selection
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Fulfilment Method", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(FulfilmentType.DELIVERY, FulfilmentType.PICKUP, FulfilmentType.IN_STORE_QR).forEach { type ->
                            val enabled = when (type) {
                                FulfilmentType.DELIVERY -> merchant?.deliveryAvailable != false
                                FulfilmentType.IN_STORE_QR -> qrActive || merchant?.inStoreQrAvailable == true
                                else -> true
                            }
                            val active = selectedFulfilment == type
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(enabled = enabled) {
                                        selectedFulfilment = type
                                        onSelectFulfilment(type)
                                        selectedTime = if (type == FulfilmentType.IN_STORE_QR) "In-Store Express (8–12 min)" else "ASAP (20–30 min)"
                                    }
                                    .testTag("fulfil_${type.name.lowercase()}"),
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    active -> SipTeal
                                    !enabled -> SipCream
                                    else -> SipWhite
                                },
                                border = BorderStroke(1.dp, if (active) SipTeal else SipBorder)
                            ) {
                                Text(
                                    text = type.shortLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) SipWhite else if (enabled) SipNavy else SipSlateMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                    if (selectedFulfilment == FulfilmentType.IN_STORE_QR) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = SipTeal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Station: ${uiState.activeQrSession?.stationLabel ?: "Counter Express"} • Zero delivery fee",
                                style = MaterialTheme.typography.labelSmall,
                                color = SipTeal
                            )
                        }
                    }
                }
            }

            // Delivery Address
            if (selectedFulfilment == FulfilmentType.DELIVERY) {
                Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Delivery Address", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            TextButton(onClick = onManageAddresses) {
                                Text("Manage", color = SipTeal)
                            }
                        }
                        if (uiState.addresses.isEmpty()) {
                            Text("No address saved yet. Tap Manage to add a Kano address.", style = MaterialTheme.typography.bodyMedium, color = SipError)
                        } else {
                            uiState.addresses.forEach { addr ->
                                val active = addr.id == chosenAddress?.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAddressId = addr.id }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = active,
                                        onClick = { selectedAddressId = addr.id },
                                        colors = RadioButtonDefaults.colors(selectedColor = SipTeal)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(addr.label, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                                        Text(addr.fullDisplay, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                                    }
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = if (active) SipTeal else SipBorder, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Fulfilment Time
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferred Time", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    timeSlots.forEach { slot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTime = slot },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTime == slot,
                                onClick = { selectedTime = slot },
                                colors = RadioButtonDefaults.colors(selectedColor = SipTeal)
                            )
                            Text(slot, style = MaterialTheme.typography.bodyMedium, color = SipCharcoal)
                        }
                    }
                }
            }

            // Payment Method
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Payment Method", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    PaymentMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPayment = method }
                                .padding(vertical = 4.dp)
                                .testTag("pay_method_${method.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPayment == method,
                                onClick = { selectedPayment = method },
                                colors = RadioButtonDefaults.colors(selectedColor = SipTeal)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(method.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = SipNavy)
                                Text(method.subtitle, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = SipSuccess, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("No raw card details are ever stored on device.", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                    }
                }
            }

            // Cost Breakdown
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Payment Breakdown", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    Spacer(Modifier.height(8.dp))
                    PriceBreakdownRow("Product Subtotal (${summary.itemCount} items)", MoneyFormatter.formatKobo(summary.subtotalKobo))
                    if (summary.discountKobo > 0) {
                        PriceBreakdownRow("Discount (${summary.appliedPromoCode})", "-${MoneyFormatter.formatKobo(summary.discountKobo)}", SipSuccess)
                    }
                    PriceBreakdownRow("Delivery Fee", if (deliveryFee == 0L) "FREE" else MoneyFormatter.formatKobo(deliveryFee), if (deliveryFee == 0L) SipSuccess else SipCharcoal)
                    PriceBreakdownRow("Service Fee", MoneyFormatter.formatKobo(serviceFee))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SipBorder)
                    PriceBreakdownRow("Total Payable", MoneyFormatter.formatKobo(finalTotal), SipNavy, true)
                }
            }
        }

        Surface(color = SipWhite, shadowElevation = 10.dp) {
            Button(
                onClick = { onSubmitOrder(selectedFulfilment, chosenAddress, selectedTime, selectedPayment, idempotencyKey) },
                enabled = !summary.isEmpty && (selectedFulfilment != FulfilmentType.DELIVERY || chosenAddress != null),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("place_order_button")
            ) {
                Text("Continue to Payment • ${MoneyFormatter.formatKobo(finalTotal)}")
            }
        }
    }
}

@Composable
fun PaymentSandboxScreen(
    order: Order,
    onSimulateOutcome: (PaymentStatus) -> Unit,
    onViewOrder: () -> Unit,
    onBackHome: () -> Unit
) {
    val isCounter = order.paymentMethod == PaymentMethod.PAY_AT_COUNTER
    val verified = order.paymentStatus == PaymentStatus.VERIFIED
    val failed = order.paymentStatus == PaymentStatus.FAILED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader(
            title = if (isCounter) "Order Placed" else "Payment Sandbox",
            subtitle = "Ref: ${order.paymentReference}",
            onBack = onBackHome
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DemoNoticeChip("Simulated Backend Verification • Never trusts client UI")

            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = when {
                    verified || isCounter -> SipSuccessContainer
                    failed -> SipErrorContainer
                    else -> SipOrangeContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            verified || isCounter -> Icons.Filled.CheckCircle
                            failed -> Icons.Filled.ErrorOutline
                            else -> Icons.Filled.HourglassTop
                        },
                        contentDescription = null,
                        tint = when {
                            verified || isCounter -> SipSuccess
                            failed -> SipError
                            else -> SipOrangeDark
                        },
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Text(
                text = when {
                    isCounter -> "Pay at Counter Confirmed"
                    verified -> "Payment Verified (Sandbox)"
                    failed -> "Payment Failed"
                    else -> "Awaiting Backend Verification"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = SipNavy,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    isCounter -> "Order ${order.reference} has been sent to ${order.merchantName}. Settle ${MoneyFormatter.formatKobo(order.totalKobo)} directly at the shop."
                    verified -> "Digital receipt generated for ${order.reference}. In production, SipPort only accepts Paystack/Flutterwave webhook confirmation."
                    failed -> "No money was charged in this sandbox. Retry or choose another payment method."
                    else -> "Test how SipPort handles real Paystack/Flutterwave webhook outcomes below."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SipSlateMuted,
                textAlign = TextAlign.Center
            )

            // Digital Receipt Card
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Digital Receipt", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    Spacer(Modifier.height(8.dp))
                    PriceBreakdownRow("Order Reference", order.reference)
                    PriceBreakdownRow("Payment Ref", order.paymentReference)
                    PriceBreakdownRow("Shop", order.merchantName)
                    PriceBreakdownRow("Fulfilment", order.fulfilmentType.label)
                    PriceBreakdownRow("Payment Status", order.paymentStatus.label, if (verified) SipSuccess else if (failed) SipError else SipOrangeDark)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SipBorder)
                    PriceBreakdownRow("Amount", MoneyFormatter.formatKobo(order.totalKobo), SipNavy, true)
                }
            }

            if (!isCounter && !verified) {
                Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipTeal.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Simulate Webhook Verification", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                        Button(
                            onClick = { onSimulateOutcome(PaymentStatus.VERIFIED) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SipSuccess),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sim_payment_success")
                        ) {
                            Text("Verify Payment Success")
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSimulateOutcome(PaymentStatus.PENDING) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Set Pending", color = SipOrangeDark)
                            }
                            OutlinedButton(
                                onClick = { onSimulateOutcome(PaymentStatus.FAILED) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SipError),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sim_payment_fail")
                            ) {
                                Text("Simulate Fail", color = SipError)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onViewOrder,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("track_order_button")
            ) {
                Text("Track Order Status")
            }
            TextButton(onClick = onBackHome) {
                Text("Back to Home", color = SipNavy)
            }
        }
    }
}
