package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun GoBarengMatchScreen(
    repository: GoJakeRepository,
    onBack: () -> Unit,
    onMatchConfirmed: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))

    var origin by remember { mutableStateOf("Stasiun MRT Fatmawati") }
    var destination by remember { mutableStateOf("SCBD Tower 2, Jakarta Selatan") }
    var maxSeats by remember { mutableIntStateOf(3) }
    var isEvPool by remember { mutableStateOf(true) }
    var detourMin by remember { mutableIntStateOf(6) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    val regularFare = 56_000
    val requestedDiscount = if (maxSeats == 3) 40 else 32
    val quote = MobilityFeatureRules.calculateCarpoolQuote(
        regularFare = regularFare,
        requestedDiscountPct = requestedDiscount,
        estimatedDetourMin = detourMin,
        currentSeatsFilled = 1,
        maxSeats = maxSeats,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Beranda",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "GoBareng Carpool (FR-14)", style = MaterialTheme.typography.headlineSmall)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.InfoTint,
                border = BorderStroke(1.dp, NusantaraColors.TertiaryBlue),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = "Layanan berbagi tumpangan GoBareng",
                        tint = NusantaraColors.TertiaryBlue,
                    )
                    Column {
                        Text(
                            text = "Hemat 30% sampai 40% di Koridor Searah",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.TertiaryBlue,
                        )
                        Text(
                            text = "Identitas rekan penumpang disamarkan (nama depan + inisial) dan tambahan waktu maksimal 10 menit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Titik Jemput Koridor") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Tujuan Utama") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(text = "Kapasitas Pool & Tambahan Waktu", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2 to "2 Kursi (32%)", 3 to "3 Kursi (40%)").forEach { (seats, label) ->
                    val selected = maxSeats == seats
                    FilterChip(
                        selected = selected,
                        onClick = { maxSeats = seats },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.TertiaryBlue else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.InfoTint,
                            containerColor = NusantaraColors.SurfaceCard,
                        ),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(4, 6, 12).forEach { minOption ->
                    val selected = detourMin == minOption
                    FilterChip(
                        selected = selected,
                        onClick = { detourMin = minOption },
                        label = {
                            Text(
                                text = "Detour +$minOption mnt",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.TertiaryBlue else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.InfoTint,
                            containerColor = NusantaraColors.SurfaceCard,
                        ),
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.EcoTint,
                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prioritaskan Pool Armada Listrik (EV)",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.SecondaryTeal,
                        )
                        Text(
                            text = "Mendapat kredit emisi EV (120 g CO2/km) + Eco-Points lebih besar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                    Switch(checked = isEvPool, onCheckedChange = { isEvPool = it })
                }
            }

            if (quote.eligible) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Tarif Split GoBareng", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NusantaraColors.InfoTint,
                            ) {
                                Text(
                                    text = "Hemat ${quote.discountPct}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NusantaraColors.TertiaryBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = "Rp ${currency.format(quote.splitFare)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NusantaraColors.PrimaryFilled,
                        )
                        Text(
                            text = "Tarif reguler Rp ${currency.format(regularFare)} | Hemat Rp ${currency.format(quote.savingsAmount)} | Tambahan waktu +${quote.estimatedDetourMin} mnt",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rekan searah (disamarkan): ${MobilityFeatureRules.maskCoRiderName("Rina Wijaya")}" +
                                if (maxSeats >= 3) ", ${MobilityFeatureRules.maskCoRiderName("Andi Pratama")}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            } else {
                ErrorStateCard(
                    title = "Koridor Melebihi Batas Detour",
                    message = quote.reason.orEmpty(),
                )
            }

            if (errorMessage != null) {
                ErrorStateCard(
                    title = "Gagal Konfirmasi GoBareng",
                    message = errorMessage.orEmpty(),
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Button(
                    enabled = quote.eligible && !submitting,
                    onClick = {
                        if (origin.trim().isEmpty() || destination.trim().isEmpty()) {
                            errorMessage = "Titik jemput dan tujuan wajib diisi."
                            return@Button
                        }
                        errorMessage = null
                        scope.launch {
                            submitting = true
                            val res = repository.confirmGoBarengMatch(
                                origin = origin,
                                destination = destination,
                                regularFare = regularFare,
                                requestedDiscountPct = requestedDiscount,
                                estimatedDetourMin = detourMin,
                                maxSeats = maxSeats,
                                isEvPool = isEvPool,
                            )
                            submitting = false
                            if (res.isSuccess) {
                                onMatchConfirmed()
                            } else {
                                errorMessage = res.exceptionOrNull()?.message ?: "Gagal mencocokkan pool."
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.TertiaryBlue,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = if (quote.eligible) {
                            "Konfirmasi Pool GoBareng (Rp ${currency.format(quote.splitFare)})"
                        } else {
                            "Pilih Detour <= 10 Menit untuk Lanjut"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
