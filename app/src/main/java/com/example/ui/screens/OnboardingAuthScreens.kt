package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.DemoCatalog
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrange
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(950)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SipNavy, Color(0xFF0E202D)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_sipport_logo_1798042671856),
                contentDescription = stringResource(R.string.cd_sipport_logo),
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(26.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "SipPort",
                style = MaterialTheme.typography.displayLarge,
                color = SipWhite
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = SipWhite.copy(alpha = 0.78f)
            )
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SipTeal.copy(alpha = 0.25f)
            ) {
                Text(
                    text = "Kano, Nigeria • Pilot Marketplace",
                    style = MaterialTheme.typography.labelSmall,
                    color = SipOrange,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val badge: String,
    val imageRes: Int
)

@Composable
fun OnboardingScreen(
    onExploreAsGuest: () -> Unit,
    onSignIn: () -> Unit,
    onSetupLocation: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Your Favourite Shops,\nOne App.",
                subtitle = "Discover coffee houses, slush bars, smoothies, juices, and shawarma spots across Kano in one clean marketplace.",
                badge = "DISCOVER KANO",
                imageRes = R.drawable.img_banner_slush_smoothie_1798042673655
            ),
            OnboardingPage(
                title = "Customize Every\nSip & Wrap",
                subtitle = "Pick cup size, milk, sugar level, espresso shots, toppings, or spice level with live NGN pricing before checkout.",
                badge = "BUILT FOR TASTE",
                imageRes = R.drawable.img_banner_coffee_1798042672696
            ),
            OnboardingPage(
                title = "Scan In-Store QR &\nSkip the Queue",
                subtitle = "Already at a partner counter? Scan the table QR code, place your order, pay digitally, and track prep live.",
                badge = "IN-STORE QR ORDERING",
                imageRes = R.drawable.img_shawarma_feast_1798042672401
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_sipport_logo_1798042671856),
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "SipPort",
                    style = MaterialTheme.typography.titleMedium,
                    color = SipNavy
                )
            }
            TextButton(
                onClick = onExploreAsGuest,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text("Skip", color = SipTeal)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIdx ->
            val page = pages[pageIdx]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(page.imageRes),
                            contentDescription = page.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            modifier = Modifier
                                .padding(14.dp)
                                .align(Alignment.TopStart),
                            shape = RoundedCornerShape(999.dp),
                            color = SipNavy.copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = page.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = SipOrange,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = SipNavy
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = page.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SipSlateMuted
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(if (active) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) SipTeal else SipBorder)
                )
            }
        }

        if (pagerState.currentPage < pages.lastIndex) {
            Button(
                onClick = {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text("Next")
            }
        } else {
            Button(
                onClick = onSetupLocation,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_get_started_button")
            ) {
                Text("Set Kano Area & Start Exploring")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignIn,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SipNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Sign In or Create Account", color = SipNavy)
            }
        }
    }
}

@Composable
fun LocationSetupScreen(
    selectedArea: String,
    onSelectArea: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    var permissionState by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionState = if (granted) {
            "Approximate location enabled. Select your Kano zone below."
        } else {
            "No problem — pick your Kano area manually anytime. Browsing never requires GPS."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader("Delivery Area", "Kano pilot zones", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SipNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SipOrange, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Where should we deliver?",
                        style = MaterialTheme.typography.titleLarge,
                        color = SipWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Location permission is optional. Choose any Kano neighborhood to see nearby shops and fees.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SipWhite.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SipOrange)
                    ) {
                        Text("Use Approximate Location", color = SipOrange)
                    }
                    if (permissionState != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = permissionState.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = SipWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Kano Neighborhoods", style = MaterialTheme.typography.titleMedium, color = SipNavy)
            Spacer(Modifier.height(10.dp))
            DemoCatalog.kanoAreas.forEach { area ->
                val active = area == selectedArea
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onSelectArea(area) }
                        .testTag("area_option_${area.take(6)}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) SipTealContainer else SipWhite,
                    border = BorderStroke(1.dp, if (active) SipTeal else SipBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = if (active) SipTeal else SipSlateMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = area,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SipNavy,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (active) {
                            Text("Selected", style = MaterialTheme.typography.labelSmall, color = SipTeal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Surface(color = SipWhite, shadowElevation = 6.dp) {
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("location_continue_button")
            ) {
                Text("Explore SipPort Kano")
            }
        }
    }
}

enum class AuthMode { LOGIN, REGISTER, OTP, FORGOT }

@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onLogin: (String, String) -> Boolean,
    onRegister: (String, String, String, String, String) -> Boolean,
    onVerifyOtp: (String) -> Boolean,
    onGuestContinue: () -> Unit
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("0803 451 2098") }
    var email by remember { mutableStateOf("amina.yusuf@sipport.demo") }
    var password by remember { mutableStateOf("sipport2026") }
    var confirmPassword by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("123456") }
    var passwordVisible by remember { mutableStateOf(false) }
    var forgotSent by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SipTeal,
        unfocusedBorderColor = SipBorder,
        focusedContainerColor = SipWhite,
        unfocusedContainerColor = SipWhite,
        focusedLabelColor = SipTeal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader(
            title = when (mode) {
                AuthMode.LOGIN -> "Sign In"
                AuthMode.REGISTER -> "Create Account"
                AuthMode.OTP -> "Verify Phone"
                AuthMode.FORGOT -> "Reset Password"
            },
            subtitle = "Demo auth ready for DRF / FastAPI JWT",
            onBack = {
                if (mode == AuthMode.LOGIN) onBack() else mode = AuthMode.LOGIN
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            DemoNoticeChip("Demo Account Mode • No backend required")
            Spacer(Modifier.height(16.dp))

            when (mode) {
                AuthMode.LOGIN -> {
                    Text("Welcome back", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                    Spacer(Modifier.height(4.dp))
                    Text("Sign in to place orders, track deliveries, and earn Kano loyalty points.", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Phone (+234) or Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("login_identifier_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                    )
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { mode = AuthMode.FORGOT; forgotSent = false }) {
                            Text("Forgot password?", color = SipTeal)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onLogin(email, password) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_button")
                    ) {
                        Text("Sign In")
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { mode = AuthMode.REGISTER },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SipNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Create New Account", color = SipNavy)
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = onGuestContinue,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Continue browsing as guest", color = SipSlateMuted)
                    }
                }

                AuthMode.REGISTER -> {
                    Text("Join SipPort", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                    Spacer(Modifier.height(4.dp))
                    Text("Use a Nigerian phone number (+234 or 080/090/070).", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = fullName, onValueChange = { fullName = it },
                        label = { Text("Full Name") }, singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it },
                        label = { Text("Nigerian Phone Number") },
                        placeholder = { Text("0803 123 4567") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmPassword, onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            if (onRegister(fullName, phone, email, password, confirmPassword)) {
                                mode = AuthMode.OTP
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reg_submit_button")
                    ) {
                        Text("Continue to Verification")
                    }
                }

                AuthMode.OTP -> {
                    Text("Verify your phone", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                    Spacer(Modifier.height(6.dp))
                    Text("We simulated sending a 6-digit code to $phone. Use demo code 123456.", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = otpCode, onValueChange = { if (it.length <= 6) otpCode = it },
                        label = { Text("6-Digit Verification Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("otp_input")
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = { onVerifyOtp(otpCode) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("otp_verify_button")
                    ) {
                        Text("Verify & Continue")
                    }
                }

                AuthMode.FORGOT -> {
                    Text("Password recovery", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                    Spacer(Modifier.height(6.dp))
                    Text("Enter your phone number or email to receive a reset link once the backend is connected.", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Phone or Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp), colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { forgotSent = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Send Reset Instructions")
                    }
                    if (forgotSent) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Demo reset instruction logged for $email. Return to Sign In to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SipTeal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoFeaturePill(Icons.Filled.Storefront, "4 Demo Shops", Modifier.weight(1f))
                InfoFeaturePill(Icons.Filled.QrCodeScanner, "QR Ordering", Modifier.weight(1f))
                InfoFeaturePill(Icons.Filled.Speed, "Live Tracking", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfoFeaturePill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SipWhite,
        border = BorderStroke(1.dp, SipBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = SipTeal, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = SipCharcoal, maxLines = 1)
        }
    }
}
