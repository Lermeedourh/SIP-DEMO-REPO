package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.DemoCatalog
import com.example.ui.components.CartConflictDialog
import com.example.ui.navigation.SipPortAppShell
import com.example.ui.navigation.SipPortRoutes
import com.example.ui.state.SipPortEvent
import com.example.ui.state.SipPortViewModel
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite
import com.example.ui.theme.SipPortTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SipPortTheme {
                val navController = rememberNavController()
                val viewModel: SipPortViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                var showLocationSheet by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is SipPortEvent.ShowMessage -> {
                                snackbarHostState.showSnackbar(event.message)
                            }
                            is SipPortEvent.NavigateToPayment -> {
                                navController.navigate(SipPortRoutes.payment(event.orderId))
                            }
                            is SipPortEvent.NavigateToMerchant -> {
                                navController.navigate(SipPortRoutes.merchant(event.merchantId)) {
                                    if (event.fromQr) popUpTo(SipPortRoutes.QR_SCANNER) { inclusive = true }
                                }
                            }
                            SipPortEvent.NavigateBackAfterAuth -> {
                                navController.popBackStack()
                            }
                        }
                    }
                }

                SipPortAppShell(
                    navController = navController,
                    uiState = uiState,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onOpenLocationPicker = { showLocationSheet = true }
                )

                // Single-merchant cart conflict confirmation dialog
                uiState.pendingCartConflict?.let { conflict ->
                    CartConflictDialog(
                        conflict = conflict,
                        onReplace = viewModel::resolveCartConflictReplace,
                        onDismiss = viewModel::dismissCartConflict
                    )
                }

                // Kano neighborhood picker modal bottom sheet
                if (showLocationSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showLocationSheet = false },
                        containerColor = SipWhite
                    ) {
                        LocationPickerSheetContent(
                            selectedArea = uiState.selectedAreaLabel,
                            onSelectArea = { area ->
                                viewModel.selectArea(area)
                                showLocationSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationPickerSheetContent(
    selectedArea: String,
    onSelectArea: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Select Kano Area", style = MaterialTheme.typography.titleLarge, color = SipNavy)
        Spacer(Modifier.height(4.dp))
        Text("Delivery fees and nearby shops adjust to your neighborhood.", style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
        Spacer(Modifier.height(14.dp))
        DemoCatalog.kanoAreas.forEach { area ->
            val active = area == selectedArea
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectArea(area) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = if (active) SipTeal else SipSlateMuted
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = area,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) SipTeal else SipNavy,
                    modifier = Modifier.weight(1f)
                )
                if (active) {
                    androidx.compose.material3.Surface(
                        color = SipTealContainer,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = SipTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
