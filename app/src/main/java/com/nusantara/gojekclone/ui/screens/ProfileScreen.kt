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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    repository: GoJakeRepository,
    authState: AuthSessionState,
    contacts: List<EmergencyContact>,
    onOpenOfflineMode: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Keluarga") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(text = "Profil & Keamanan GoSafe", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = authState.fullName ?: "Pengguna GoJake",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = authState.email ?: "Mode Sandbox Lokal",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (authState.isSandboxMode) NusantaraColors.WarningBg else NusantaraColors.PrimaryTint,
                ) {
                    Text(
                        text = if (authState.isSandboxMode) "Mode Sandbox Lokal" else "Sesi Supabase Aktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (authState.isSandboxMode) NusantaraColors.WarningText else NusantaraColors.PrimaryFilled,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Kontak Darurat (${contacts.size}/${SafetyAndOfflineRules.MAX_EMERGENCY_CONTACTS})",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = "FR-13", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.TextSecondary)
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (contacts.isEmpty()) {
            EmptyStateCard(
                title = "Belum Ada Kontak Darurat",
                description = "Tambahkan minimal 1 kontak keluarga atau teman terpercaya (maksimal 3) untuk menerima tautan Live Guardian.",
            )
        } else {
            contacts.forEach { contact ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = contact.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${contact.phone} (${contact.relation})",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        IconButton(
                            onClick = { scope.launch { repository.deleteEmergencyContact(contact.contactId) } },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Hapus kontak ${contact.name}",
                                tint = NusantaraColors.AlertRedFilled,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Tambah Kontak Darurat", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kontak") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor Telepon (+62...)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Hubungan") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ErrorStateCard(
                        title = "Tidak Dapat Menambahkan Kontak",
                        message = errorMessage.orEmpty(),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    enabled = contacts.size < SafetyAndOfflineRules.MAX_EMERGENCY_CONTACTS,
                    onClick = {
                        scope.launch {
                            val res = repository.addEmergencyContact(name, phone, relation)
                            if (res.ok) {
                                name = ""
                                phone = ""
                                errorMessage = null
                            } else {
                                errorMessage = res.errorMessage
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Simpan Kontak Darurat", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onOpenOfflineMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Text(
                text = "Buka Mode Sinyal Lemah & SMS 3456",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.TextPrimary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    repository.signOut()
                    onSignedOut()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.5.dp, NusantaraColors.AlertRedFilled),
        ) {
            Text(
                text = "Keluar dari Akun",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.AlertRedFilled,
            )
        }
    }
}
