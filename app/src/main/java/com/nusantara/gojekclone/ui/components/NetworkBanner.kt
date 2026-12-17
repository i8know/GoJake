package com.nusantara.gojekclone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalCellularConnectedNoInternet0Bar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun NetworkBanner(
    statusLabel: String,
    latencyMs: Int,
    onOpenOfflineMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(NusantaraColors.WarningBg)
            .clickable(role = Role.Button, onClick = onOpenOfflineMode)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.SignalCellularConnectedNoInternet0Bar,
            contentDescription = "Peringatan sinyal lemah",
            tint = NusantaraColors.WarningText,
        )
        Text(
            text = "Mode Sinyal Lemah ($statusLabel, ${latencyMs} ms). Ketuk untuk antrean offline & SMS 3456.",
            style = MaterialTheme.typography.labelMedium,
            color = NusantaraColors.WarningText,
        )
    }
    HorizontalDivider(thickness = 1.dp, color = NusantaraColors.WarningBorder)
}
