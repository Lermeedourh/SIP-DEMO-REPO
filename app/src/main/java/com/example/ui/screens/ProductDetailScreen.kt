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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Product
import com.example.domain.model.SelectedCustomization
import com.example.ui.components.RatingPill
import com.example.ui.components.resolveSipPortDrawable
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun ProductDetailScreen(
    product: Product,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (quantity: Int, selections: List<SelectedCustomization>, specialInstructions: String) -> Unit
) {
    // Initialize defaults directly from product customization data (never hardcoded to coffee)
    val selectedOptionIds = remember(product.id) {
        mutableStateMapOf<String, Set<String>>().apply {
            product.customizationGroups.forEach { group ->
                val defaults = group.options.filter { it.isDefault }.map { it.id }.toSet()
                if (defaults.isNotEmpty()) {
                    put(group.id, defaults)
                } else if (group.isRequired && group.options.isNotEmpty()) {
                    put(group.id, setOf(group.options.first().id))
                } else {
                    put(group.id, emptySet())
                }
            }
        }
    }
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var notes by remember(product.id) { mutableStateOf("") }
    var justAdded by remember { mutableStateOf(false) }

    val activeSelections = product.customizationGroups.flatMap { group ->
        val picked = selectedOptionIds[group.id].orEmpty()
        group.options.filter { it.id in picked }.map { opt ->
            SelectedCustomization(
                groupId = group.id,
                groupName = group.name,
                optionId = opt.id,
                optionLabel = opt.label,
                priceDeltaKobo = opt.priceDeltaKobo
            )
        }
    }
    val unitPriceKobo = product.basePriceKobo + activeSelections.sumOf { it.priceDeltaKobo }
    val totalPriceKobo = unitPriceKobo * quantity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Image(
                        painter = painterResource(resolveSipPortDrawable(product.imageKey)),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(shape = CircleShape, color = SipWhite.copy(alpha = 0.92f)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SipNavy)
                            }
                        }
                        Surface(shape = CircleShape, color = SipWhite.copy(alpha = 0.92f)) {
                            IconButton(onClick = onToggleFavorite) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (isFavorite) SipError else SipNavy
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = product.merchantName,
                        style = MaterialTheme.typography.labelLarge,
                        color = SipTeal
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SipNavy
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = MoneyFormatter.formatKobo(product.basePriceKobo),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SipCharcoal
                        )
                        RatingPill(product.rating)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = SipSlateMuted, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${product.prepMinutes} min", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SipSlateMuted
                    )
                }
            }

            // Dynamic data-driven customization groups
            items(product.customizationGroups, key = { it.id }) { group ->
                val isSingle = group.maxSelections == 1
                val chosenSet = selectedOptionIds[group.id].orEmpty()

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = SipWhite,
                    border = BorderStroke(1.dp, SipBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(group.name, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (group.isRequired) SipTealContainer else SipCream
                            ) {
                                Text(
                                    text = if (group.isRequired) "Required" else "Optional (up to ${group.maxSelections})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (group.isRequired) SipTeal else SipSlateMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        group.options.forEach { option ->
                            val isSelected = option.id in chosenSet
                            val onToggle: () -> Unit = {
                                if (isSingle) {
                                    selectedOptionIds[group.id] = if (isSelected && !group.isRequired) emptySet() else setOf(option.id)
                                } else {
                                    val mutable = chosenSet.toMutableSet()
                                    if (isSelected) mutable.remove(option.id)
                                    else if (mutable.size < group.maxSelections) mutable.add(option.id)
                                    selectedOptionIds[group.id] = mutable
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onToggle)
                                    .padding(vertical = 4.dp)
                                    .testTag("opt_${option.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSingle) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = onToggle,
                                        colors = RadioButtonDefaults.colors(selectedColor = SipTeal)
                                    )
                                } else {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { onToggle() },
                                        colors = CheckboxDefaults.colors(checkedColor = SipTeal)
                                    )
                                }
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SipCharcoal,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (option.priceDeltaKobo > 0) "+${MoneyFormatter.formatKobo(option.priceDeltaKobo)}" else "Included",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (option.priceDeltaKobo > 0) SipNavy else SipSlateMuted,
                                    fontWeight = if (option.priceDeltaKobo > 0) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Special instructions
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("Special Instructions", style = MaterialTheme.typography.titleSmall, color = SipNavy)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 160) notes = it },
                        placeholder = { Text("e.g., extra ice, allergy note, cut in half...") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SipWhite,
                            unfocusedContainerColor = SipWhite,
                            focusedBorderColor = SipTeal,
                            unfocusedBorderColor = SipBorder
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("product_notes_input")
                    )
                }
            }
        }

        // Sticky Add-to-Cart Bar
        Surface(color = SipWhite, shadowElevation = 10.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SipCream,
                    border = BorderStroke(1.dp, SipBorder)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.testTag("qty_minus_button")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = SipNavy)
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SipNavy,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { if (quantity < 20) quantity++ },
                            modifier = Modifier.testTag("qty_plus_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = SipNavy)
                        }
                    }
                }
                Button(
                    onClick = {
                        onAddToCart(quantity, activeSelections, notes)
                        justAdded = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("add_to_cart_button")
                ) {
                    if (justAdded) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = if (justAdded) "Added • ${MoneyFormatter.formatKobo(totalPriceKobo)}"
                        else "Add to Cart • ${MoneyFormatter.formatKobo(totalPriceKobo)}",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
