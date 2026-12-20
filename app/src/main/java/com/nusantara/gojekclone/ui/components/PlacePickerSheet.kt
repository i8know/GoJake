package com.nusantara.gojekclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.rules.JakartaPlace
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacePickerSheet(
    title: String,
    placeholder: String,
    referenceCoords: LatLng,
    recentPlaceLabels: List<String> = emptyList(),
    onSelectPlace: (JakartaPlace) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    val results = remember(query, selectedCategory) {
        JakartaPlaces.search(query, selectedCategory)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = NusantaraColors.PrimaryInk,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus kata pencarian",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NusantaraColors.PrimaryFilled,
                    unfocusedBorderColor = NusantaraColors.Border,
                    focusedContainerColor = NusantaraColors.SurfaceCard,
                    unfocusedContainerColor = NusantaraColors.SurfaceCard,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                JakartaPlaces.CATEGORIES.forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCategory = cat
                        },
                        label = {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.PrimaryInk else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 40.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.PrimaryTint,
                            containerColor = NusantaraColors.SurfaceCard,
                        ),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val trimmed = query.trim()
                if (trimmed.isEmpty() && selectedCategory == "Semua" && recentPlaceLabels.isNotEmpty()) {
                    item(key = "recent-places-header") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Terakhir Dicari",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.TextPrimary,
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                recentPlaceLabels.forEach { recentLabel ->
                                    val resolved = JakartaPlaces.resolveOrDefault(recentLabel, JakartaPlaces.DEFAULT_DESTINATION)
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectPlace(resolved)
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = NusantaraColors.PrimaryTint.copy(alpha = 0.72f),
                                    ) {
                                        Text(
                                            text = recentLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NusantaraColors.PrimaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (trimmed.length >= 3 && results.none { it.name.equals(trimmed, ignoreCase = true) }) {
                    item(key = "custom-place") {
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPlace(
                                    JakartaPlace(
                                        id = "custom-${trimmed.hashCode()}",
                                        name = trimmed,
                                        area = "Alamat khusus Jakarta",
                                        category = "Transit",
                                        coords = JakartaPlaces.DEFAULT_DESTINATION.coords,
                                    ),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NusantaraColors.PrimaryTint.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, NusantaraColors.PrimaryAccent),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = NusantaraColors.PrimaryInk)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Gunakan \"$trimmed\"",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.PrimaryInk,
                                    )
                                    Text(
                                        text = "Gunakan teks alamat khusus ini",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                items(results, key = { it.id }) { place ->
                    val approxKm = JakartaPlaces.estimateRoadDistanceKm(referenceCoords, place.coords)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPlace(place)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(NusantaraColors.SurfaceCard, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(place.category),
                                        contentDescription = null,
                                        tint = NusantaraColors.PrimaryInk,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = place.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = place.area,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NusantaraColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = NusantaraColors.SurfaceCard,
                                ) {
                                    Text(
                                        text = "${String.format("%.1f", approxKm)} km",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = NusantaraColors.Border.copy(alpha = 0.7f))
                    }
                }

                item(key = "bottom-pad") {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

private fun categoryIcon(category: String): ImageVector = when (category) {
    "Transit" -> Icons.Filled.Train
    "Perkantoran" -> Icons.Filled.Apartment
    "Belanja" -> Icons.Filled.ShoppingBag
    "Wisata" -> Icons.Filled.Park
    "Bandara" -> Icons.Filled.Flight
    else -> Icons.Filled.LocationOn
}
