package com.nusantara.gojekclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.window.Dialog
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun RouteDeviationDialog(
    isStopAnomaly: Boolean,
    deviationKm: Double,
    remainingSeconds: Int,
    onConfirmSafe: () -> Unit,
    onTriggerSos: () -> Unit,
) {
    Dialog(onDismissRequest = onConfirmSafe) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = NusantaraColors.Canvas,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(NusantaraColors.AlertRedContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Peringatan anomali perjalanan",
                            tint = NusantaraColors.AlertInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = if (isStopAnomaly) "Berhenti Tanpa Rencana Terdeteksi" else "Deviasi Rute Terdeteksi",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NusantaraColors.AlertInk,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isStopAnomaly) {
                        "Kendaraan terdeteksi berhenti lebih dari 5 menit di luar titik tujuan. Apakah kamu aman?"
                    } else {
                        "Posisi kendaraan menyimpang ${String.format("%.2f", deviationKm)} km dari koridor rencana (batas 1,0 km). Apakah kamu aman?"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NusantaraColors.TextPrimary,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NusantaraColors.AlertRedContainer,
                ) {
                    Text(
                        text = "GoSafe SOS otomatis aktif dalam $remainingSeconds detik jika tidak ada konfirmasi.",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.OnAlertRedContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onTriggerSos,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.AlertRedFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Aktifkan GoSafe SOS Sekarang", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onConfirmSafe,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                ) {
                    Text(
                        text = "Saya Aman, Lanjutkan Perjalanan",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.PrimaryInk,
                    )
                }
            }
        }
    }
}
