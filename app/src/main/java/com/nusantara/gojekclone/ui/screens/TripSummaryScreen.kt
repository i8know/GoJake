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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.CompletedTripSummary
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TripSummaryScreen(
    summary: CompletedTripSummary?,
    onOpenGoGreen: () -> Unit,
    onBackHome: () -> Unit,
) {
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = "Ringkasan Perjalanan & Jejak Karbon", style = MaterialTheme.typography.headlineMedium)

        if (summary == null) {
            EmptyStateCard(
                title = "Belum Ada Ringkasan Perjalanan",
                description = "Selesaikan satu perjalanan untuk melihat struk dan perhitungan penghematan karbon GoGreen.",
                actionLabel = "Kembali ke Beranda",
                onAction = onBackHome,
            )
            return
        }

        val trip = summary.trip
        val earnedEco = summary.pointsEarned > 0

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (earnedEco) NusantaraColors.SecondaryTeal else NusantaraColors.SurfaceDark,
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Filled.Eco,
                        contentDescription = "Penghematan karbon GoGreen",
                        tint = Color.White,
                    )
                    Text(
                        text = if (earnedEco) "Kontribusi GoGreen Tercatat" else "Perjalanan Reguler Selesai",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }

                if (earnedEco) {
                    Text(
                        text = "+${summary.pointsEarned} Eco-Points",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "Kamu menghemat ${summary.co2SavedGram} gram CO2 (${String.format("%.2f", summary.co2SavedGram / 1000.0)} kg) menggunakan armada ${trip.vehiclePower.name}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                } else {
                    Text(
                        text = "0 gram CO2 dihemat",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        text = "Armada ${VehiclePower.ICE.name} tidak menambah Eco-Points. Pilih GoGreen EV atau GoBareng pada perjalanan berikutnya untuk mulai mengumpulkan poin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Detail Struk Perjalanan", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Layanan", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${trip.serviceType.label} (${trip.vehiclePower.name})", style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Mitra", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${trip.driver.name} (${trip.driver.vehiclePlate})", style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Jarak", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${String.format("%.1f", trip.distanceKm)} km", style = MaterialTheme.typography.labelLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Total Tarif", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Rp ${currency.format(trip.finalFare)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NusantaraColors.PrimaryFilled,
                    )
                }
                Text(
                    text = "Rute: ${trip.originLabel} ke ${trip.destinationLabel}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onOpenGoGreen,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NusantaraColors.SecondaryTeal,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Buka Dasbor GoGreen & Tukar Eco-Points", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.5.dp, NusantaraColors.Border),
        ) {
            Text(
                text = "Kembali ke Beranda",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.TextPrimary,
            )
        }
    }
}
