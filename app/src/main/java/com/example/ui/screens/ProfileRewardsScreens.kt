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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.DemoCatalog
import com.example.domain.model.Address
import com.example.domain.model.PaymentMethod
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.SubScreenHeader
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrange
import com.example.ui.theme.SipOrangeContainer
import com.example.ui.theme.SipOrangeDark
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipSuccess
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun ProfileScreen(
    uiState: SipPortUiState,
    onOpenCart: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenFavourites: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onUpdateNotifications: (Boolean, Boolean) -> Unit,
    onUpdatePreferredPayment: (PaymentMethod) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        var name by remember { mutableStateOf(uiState.user.fullName) }
        var phone by remember { mutableStateOf(uiState.user.phoneNumber) }
        var email by remember { mutableStateOf(uiState.user.email) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = SipWhite,
            title = { Text("Edit Profile", color = SipNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (+234)") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = { onUpdateProfile(name, phone, email); showEditDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = SipNavy) } }
        )
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            containerColor = SipWhite,
            title = { Text("Payment Preference", color = SipNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdatePreferredPayment(method); showPaymentDialog = false },
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.preferredPaymentMethod == method) SipTealContainer else SipCream,
                            border = BorderStroke(1.dp, if (uiState.preferredPaymentMethod == method) SipTeal else SipBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(method.label, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                                Text(method.subtitle, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPaymentDialog = false }) { Text("Close", color = SipTeal) } }
        )
    }

    if (showInfoDialog != null) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            containerColor = SipWhite,
            title = { Text(showInfoDialog!!.first, color = SipNavy) },
            text = { Text(showInfoDialog!!.second, style = MaterialTheme.typography.bodyMedium, color = SipCharcoal) },
            confirmButton = {
                Button(onClick = { showInfoDialog = null }, colors = ButtonDefaults.buttonColors(containerColor = SipTeal)) { Text("Got it") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = SipWhite,
            title = { Text("Delete account data?", color = SipError) },
            text = { Text("This clears local saved cart, favourites, addresses, and resets the demo database.") },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; onDeleteAccount() },
                    colors = ButtonDefaults.buttonColors(containerColor = SipError)
                ) { Text("Delete & Reset") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = SipNavy) } }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Profile", style = MaterialTheme.typography.headlineMedium, color = SipNavy, modifier = Modifier.weight(1f))
                CartBadgeIconButton(uiState.cartSummary.itemCount, onOpenCart)
            }
        }

        // User Card
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = SipNavy
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = uiState.user.fullName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase().ifBlank { "SP" },
                                style = MaterialTheme.typography.titleMedium,
                                color = SipWhite
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(uiState.user.fullName, style = MaterialTheme.typography.titleMedium, color = SipNavy)
                        Text(uiState.user.phoneNumber, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                        Text(
                            text = if (uiState.user.isSignedIn) "Signed in • Demo Session" else "Guest browsing mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.user.isSignedIn) SipSuccess else SipOrangeDark
                        )
                    }
                    IconButton(onClick = { if (uiState.user.isSignedIn) showEditDialog = true else onOpenAuth() }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = SipTeal)
                    }
                }
            }
        }

        if (!uiState.user.isSignedIn) {
            item {
                Button(
                    onClick = onOpenAuth,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_signin_button")
                ) {
                    Text("Sign In / Create Account")
                }
            }
        }

        // Loyalty Wallet Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenRewards)
                    .testTag("profile_loyalty_card"),
                shape = RoundedCornerShape(16.dp),
                color = SipNavy
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp), color = SipOrange) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = SipNavy)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(uiState.membershipTier, style = MaterialTheme.typography.labelSmall, color = SipOrange)
                        Text("${uiState.loyaltyBalance} SipPort Points", style = MaterialTheme.typography.titleLarge, color = SipWhite)
                        Text("Tap to redeem rewards & referral code", style = MaterialTheme.typography.labelSmall, color = SipWhite.copy(alpha = 0.78f))
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SipWhite)
                }
            }
        }

        // Account Section
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column {
                    ProfileMenuRow(Icons.Filled.LocationOn, "Saved Addresses", "${uiState.addresses.size} Kano location(s)", onOpenAddresses)
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.ReceiptLong, "Order History", "${uiState.orders.size} total orders", onOpenOrders)
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.Favorite, "Favourite Shops & Items", "${uiState.favoriteMerchantIds.size} shops • ${uiState.favoriteProductIds.size} items", onOpenFavourites)
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.CreditCard, "Payment Preference", uiState.preferredPaymentMethod.label) { showPaymentDialog = true }
                }
            }
        }

        // Notification Toggles
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = SipTeal, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Notifications (FCM-ready)", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Order status updates", style = MaterialTheme.typography.bodyMedium, color = SipCharcoal, modifier = Modifier.weight(1f))
                        Switch(
                            checked = uiState.orderNotificationsEnabled,
                            onCheckedChange = { onUpdateNotifications(it, uiState.promoNotificationsEnabled) },
                            colors = SwitchDefaults.colors(checkedTrackColor = SipTeal)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Offers & Kano promos", style = MaterialTheme.typography.bodyMedium, color = SipCharcoal, modifier = Modifier.weight(1f))
                        Switch(
                            checked = uiState.promoNotificationsEnabled,
                            onCheckedChange = { onUpdateNotifications(uiState.orderNotificationsEnabled, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = SipTeal)
                        )
                    }
                }
            }
        }

        // Support, Legal & Pilot Architecture Status
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                Column {
                    ProfileMenuRow(Icons.Filled.Info, "Pilot & Integration Status", "Mock vs Live Backend Checklist") {
                        showInfoDialog = "SipPort Integration Status" to
                            "FULLY IMPLEMENTED (ON-DEVICE):\n• Navigation, search, filters, merchant storefronts\n• Dynamic customization & integer-kobo cart math\n• Room persistence for cart, orders, addresses, favourites & loyalty\n• Optional CameraX QR preview & station parser\n\nSIMULATED / DEMO MODE:\n• Catalog listings (Jay Sip, Jay Shawarma are demo records)\n• Authentication & OTP (123456)\n• Paystack / Flutterwave webhook verification\n• Order progression & loyalty crediting\n\nREADY FOR BACKEND:\n• Retrofit API service contracts (DRF / FastAPI)\n• FCM push notifications\n• Google Maps delivery pin selection"
                    }
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.HelpOutline, "Help & Support", "Kano pilot support channels") {
                        showInfoDialog = "Help & Support" to "Email: support@sipport.demo\nPhone: +234 800 SIP PORT\nHours: Daily 8:00 AM – 10:00 PM WAT"
                    }
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.Policy, "Privacy Policy", "Data protection & zero card storage") {
                        showInfoDialog = "Privacy Policy" to "SipPort never stores raw payment card numbers. Location and camera permissions are optional and used strictly when requested for Kano delivery selection or in-store QR scanning."
                    }
                    HorizontalDivider(color = SipBorder)
                    ProfileMenuRow(Icons.Filled.VerifiedUser, "Terms & Conditions", "Marketplace ordering terms") {
                        showInfoDialog = "Terms & Conditions" to "Orders can be cancelled before preparation begins. Final pricing, commissions, and loyalty rewards are validated server-side once production services are live."
                    }
                }
            }
        }

        // Danger / Logout
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SipError),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = SipError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Local Account Data", color = SipError)
                }
                if (uiState.user.isSignedIn) {
                    TextButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null, tint = SipNavy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Log Out", color = SipNavy)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SipTeal, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = SipNavy)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SipSlateMuted)
    }
}

@Composable
fun RewardsScreen(
    uiState: SipPortUiState,
    onBack: () -> Unit,
    onRedeemReward: (title: String, pointsCost: Int, promoToUnlock: String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val progress = (uiState.loyaltyEarnedTotal.toFloat() / uiState.nextTierThreshold.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader("Loyalty & Rewards", uiState.membershipTier, onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = SipNavy, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Available Points", style = MaterialTheme.typography.labelLarge, color = SipWhite.copy(alpha = 0.8f))
                            DemoNoticeChip("1 pt per ₦100")
                        }
                        Text("${uiState.loyaltyBalance} pts", style = MaterialTheme.typography.displayMedium, color = SipWhite)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Earned: ${uiState.loyaltyEarnedTotal}", style = MaterialTheme.typography.labelSmall, color = SipTealContainer)
                            Text("Redeemed: ${uiState.loyaltyRedeemedTotal}", style = MaterialTheme.typography.labelSmall, color = SipOrange)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = SipOrange,
                            trackColor = SipWhite.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                        )
                        Text(
                            text = "${(uiState.nextTierThreshold - uiState.loyaltyEarnedTotal).coerceAtLeast(0)} pts to next tier • Credited once per completed order",
                            style = MaterialTheme.typography.labelSmall,
                            color = SipWhite.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            item {
                Text("Reward Catalogue", style = MaterialTheme.typography.titleMedium, color = SipNavy)
            }
            items(DemoCatalog.rewards, key = { it.id }) { reward ->
                val canRedeem = uiState.loyaltyBalance >= reward.pointsCost
                Surface(shape = RoundedCornerShape(14.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(10.dp), color = SipOrangeContainer) {
                            Text(
                                text = reward.discountValueLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SipOrangeDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reward.title, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            Text(reward.description, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            Text("${reward.pointsCost} pts", style = MaterialTheme.typography.labelSmall, color = SipTeal, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onRedeemReward(reward.title, reward.pointsCost, reward.promoCodeToUnlock) },
                            enabled = canRedeem,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SipTeal)
                        ) {
                            Text("Redeem")
                        }
                    }
                }
            }

            // Referral Card
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Refer Friends in Kano", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                        Text("Share your code to earn 100 bonus points after your friend completes their first order.", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = SipTealContainer) {
                                Text(
                                    text = uiState.user.referralCode,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SipNavy,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(uiState.user.referralCode)) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SipTeal)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = SipTeal, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy", color = SipTeal)
                            }
                        }
                        HorizontalDivider(color = SipBorder)
                        DemoCatalog.demoReferrals.forEach { ref ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(ref.friendName, style = MaterialTheme.typography.bodyMedium, color = SipNavy)
                                    Text(ref.status, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                                }
                                Text(
                                    text = if (ref.bonusPoints > 0) "+${ref.bonusPoints} pts" else "Pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ref.bonusPoints > 0) SipSuccess else SipSlateMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item { Text("Points Ledger", style = MaterialTheme.typography.titleMedium, color = SipNavy) }
            items(uiState.loyaltyTransactions, key = { it.id }) { tx ->
                Surface(shape = RoundedCornerShape(12.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.bodyMedium, color = SipNavy)
                            if (!tx.orderReference.isNullOrBlank()) {
                                Text("Ref: ${tx.orderReference}", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            }
                        }
                        Text(
                            text = if (tx.pointsDelta > 0) "+${tx.pointsDelta} pts" else "${tx.pointsDelta} pts",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.pointsDelta > 0) SipSuccess else SipError
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddressesScreen(
    uiState: SipPortUiState,
    onBack: () -> Unit,
    onSaveAddress: (label: String, street: String, area: String, landmark: String, makeDefault: Boolean) -> Unit,
    onSetDefault: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var label by remember { mutableStateOf("Home") }
        var street by remember { mutableStateOf("") }
        var area by remember { mutableStateOf("Nassarawa GRA") }
        var landmark by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SipWhite,
            title = { Text("Add Kano Address", color = SipNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home / Office)") }, singleLine = true)
                    OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Street / House No.") }, singleLine = true)
                    OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area (e.g. Tarauni)") }, singleLine = true)
                    OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveAddress(label, street, area, landmark, uiState.addresses.isEmpty())
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = SipNavy) } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader(
            title = "Saved Addresses",
            subtitle = "Kano delivery locations",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_address_button")) {
                    Icon(Icons.Filled.Add, contentDescription = "Add address", tint = SipTeal)
                }
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.addresses, key = { it.id }) { addr ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SipWhite,
                    border = BorderStroke(1.dp, if (addr.isDefault) SipTeal else SipBorder)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = if (addr.isDefault) SipTeal else SipSlateMuted)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(addr.label, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                                if (addr.isDefault) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = SipTealContainer) {
                                        Text("Default", style = MaterialTheme.typography.labelSmall, color = SipTeal, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text(addr.fullDisplay, style = MaterialTheme.typography.bodyMedium, color = SipCharcoal)
                            if (addr.landmark.isNotBlank()) {
                                Text("Landmark: ${addr.landmark}", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            }
                            if (!addr.isDefault) {
                                TextButton(onClick = { onSetDefault(addr) }, contentPadding = PaddingValues(0.dp)) {
                                    Text("Set as default", color = SipTeal)
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteAddress(addr.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete address", tint = SipSlateMuted)
                        }
                    }
                }
            }
        }
    }
}
