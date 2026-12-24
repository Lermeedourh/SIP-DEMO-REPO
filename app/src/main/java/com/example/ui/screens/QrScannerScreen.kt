package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.repository.DemoCatalog
import com.example.domain.model.QrScanResult
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipErrorContainer
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrange
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun QrScannerScreen(
    lastQrResult: QrScanResult?,
    onBack: () -> Unit,
    onScanCode: (String) -> Unit,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var manualCode by remember { mutableStateOf("") }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        onClearError()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        SubScreenHeader("In-Store QR Ordering", "Scan table or counter station", onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SipNavy),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    runCatching {
                                        val provider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        provider.unbindAll()
                                        provider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview
                                        )
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        // Viewfinder overlay
                        Box(
                            modifier = Modifier
                                .size(148.dp)
                                .border(2.5.dp, SipOrange, RoundedCornerShape(18.dp))
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = SipNavy.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = "Live Camera Preview • Select demo QR below to test stations",
                                style = MaterialTheme.typography.labelSmall,
                                color = SipWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = SipOrange, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Camera preview optional",
                                style = MaterialTheme.typography.titleSmall,
                                color = SipWhite
                            )
                            Text(
                                text = "Enable camera to scan in-store codes or tap any demo station below.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SipWhite.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                                modifier = Modifier.testTag("enable_camera_button")
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Enable Camera")
                            }
                        }
                    }
                }
            }

            if (lastQrResult != null && !lastQrResult.isValid) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SipErrorContainer,
                        border = BorderStroke(1.dp, SipError)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = SipError)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Unable to open station", style = MaterialTheme.typography.titleSmall, color = SipError)
                                Text(lastQrResult.errorMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = SipNavy)
                            }
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(14.dp), color = SipWhite, border = BorderStroke(1.dp, SipBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enter Station Code Manually", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = manualCode,
                                onValueChange = { manualCode = it },
                                placeholder = { Text("SP:jay-sip:tarauni:Counter 1") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SipTeal, unfocusedBorderColor = SipBorder),
                                modifier = Modifier.weight(1f).testTag("qr_manual_input")
                            )
                            OutlinedButton(
                                onClick = { if (manualCode.isNotBlank()) onScanCode(manualCode) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SipTeal),
                                modifier = Modifier.height(52.dp).testTag("qr_manual_submit")
                            ) {
                                Text("Open", color = SipTeal)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Demo In-Store Stations", style = MaterialTheme.typography.titleMedium, color = SipNavy)
                    DemoNoticeChip("Tap to simulate scan")
                }
            }

            items(DemoCatalog.demoQrStations, key = { it.first }) { (code, title, subtitle) ->
                val isInvalid = code.startsWith("INVALID")
                val isClosed = code.contains("fresh-blend")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onScanCode(code) }
                        .testTag("qr_demo_${code.take(10)}"),
                    shape = RoundedCornerShape(14.dp),
                    color = SipWhite,
                    border = BorderStroke(1.dp, if (isInvalid) SipError.copy(alpha = 0.4f) else SipBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isInvalid -> SipErrorContainer
                                isClosed -> Color(0xFFFCEBD6)
                                else -> SipTealContainer
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    tint = when {
                                        isInvalid -> SipError
                                        isClosed -> SipNavy
                                        else -> SipTeal
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                            Text(code, style = MaterialTheme.typography.labelSmall, color = SipTeal, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
