package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.AppThemeMode
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.NetworkQuality
import com.nusantara.gojekclone.domain.model.SavedPlacesState
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.UserProfilePrefs
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.PlacePickerSheet
import com.nusantara.gojekclone.ui.components.SegmentedPillBar
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    repository: GoJakeRepository,
    authState: AuthSessionState,
    signalState: SignalSnapshot,
    contacts: List<EmergencyContact>,
    savedPlaces: SavedPlacesState,
    userProfilePrefs: UserProfilePrefs = UserProfilePrefs(),
    favoriteDriverIds: Set<String> = emptySet(),
    nightSafetyMode: Boolean = false,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    completedTripsCount: Int,
    supportTicketCount: Int,
    ecoVoucherCount: Int = 0,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onToggleNightSafetyMode: (Boolean) -> Unit = {},
    onOpenPromoHub: () -> Unit = {},
    onOpenActivity: () -> Unit,
    onOpenHelpCenter: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onSimulateNetwork: (NetworkQuality?) -> Unit,
    onOpenOfflineMode: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Keluarga") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showNetworkSimulator by remember { mutableStateOf(false) }
    var editingPlaceSlot by remember { mutableStateOf<String?>(null) } // "home" | "office"
    var showEditProfileSheet by remember { mutableStateOf(false) }

    val displayName = userProfilePrefs.displayName.ifBlank { authState.fullName ?: "Pengguna GoJake" }
    val initials = displayName.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase().ifEmpty { "GJ" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg),
        contentAlignment = Alignment.TopCenter,
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = spec.maxContentWidthDp.dp)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spec.horizontalPaddingDp.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(spec.sectionGapDp.dp),
    ) {
        Text(text = "Profil & Keamanan", style = MaterialTheme.typography.headlineMedium)

        // User Profile Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(NusantaraColors.PrimaryFilled, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = initials, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = displayName, style = MaterialTheme.typography.titleMedium)
                    Text(text = authState.email ?: "Mode Sandbox Lokal", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = userProfilePrefs.phoneNumber,
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (authState.isSandboxMode) NusantaraColors.WarningBg else NusantaraColors.PrimaryTint,
                    ) {
                        Text(
                            text = if (authState.isSandboxMode) "Mode Sandbox Lokal" else "Akun Terverifikasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (authState.isSandboxMode) NusantaraColors.WarningText else NusantaraColors.PrimaryFilled,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showEditProfileSheet = true
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.PrimaryTint,
                ) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.PrimaryInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // App Appearance Theme Selector (Sistem / Terang / Gelap)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(NusantaraColors.PrimaryTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = NusantaraColors.PrimaryInk,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Tampilan Tema Nusantara", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Sesuaikan palet warna terang atau gelap Forest Obsidian",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                val themeModes = AppThemeMode.entries
                SegmentedPillBar(
                    labels = themeModes.map { it.label },
                    selectedIndex = themeModes.indexOf(themeMode).coerceAtLeast(0),
                    onSelect = { idx ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val chosen = themeModes[idx]
                        onSelectThemeMode(chosen)
                        scope.launch {
                            snackbarHostState.showSnackbar("Tema tampilan diubah ke ${chosen.label}.")
                        }
                    },
                )
            }
        }

        // Saved Personal Places Card (Rumah & Kantor)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Alamat Tersimpan (Pintasan Beranda)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(NusantaraColors.PrimaryTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = NusantaraColors.PrimaryInk, modifier = Modifier.size(19.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Rumah", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = savedPlaces.homeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            editingPlaceSlot = "home"
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = NusantaraColors.PrimaryTint,
                    ) {
                        Text(
                            text = "Ubah",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.PrimaryInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                HorizontalDivider(color = NusantaraColors.Border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(NusantaraColors.InfoTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = NusantaraColors.TertiaryInk, modifier = Modifier.size(19.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Kantor", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = savedPlaces.officeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            editingPlaceSlot = "office"
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = NusantaraColors.InfoTint,
                    ) {
                        Text(
                            text = "Ubah",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.TertiaryInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Favorite Drivers List Card
        val favoriteDrivers = remember(favoriteDriverIds) {
            repository.driverCatalog.filter { it.driverId in favoriteDriverIds }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Mitra Favorit Saya (${favoriteDrivers.size})", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Prioritas Pemesanan", style = MaterialTheme.typography.labelSmall, color = NusantaraColors.PrimaryInk)
                }
                if (favoriteDrivers.isEmpty()) {
                    Text(
                        text = "Belum ada mitra favorit. Ketuk kartu profil mitra saat perjalanan aktif untuk menyimpan ke daftar favorit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NusantaraColors.TextSecondary,
                    )
                } else {
                    favoriteDrivers.forEach { fav ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(NusantaraColors.PrimaryTint, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = fav.initials, style = MaterialTheme.typography.labelLarge, color = NusantaraColors.PrimaryInk)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = fav.name, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "${fav.vehicleModel} • ${fav.vehiclePlate} • ★ ${String.format("%.2f", fav.rating)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    repository.toggleFavoriteDriver(fav.driverId)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("${fav.name} dihapus dari Mitra Favorit.")
                                    }
                                },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Hapus ${fav.name} dari favorit",
                                    tint = NusantaraColors.AlertInk,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // GoSafe Night Safety Mode & Mandatory 4-Digit PIN Toggle
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (nightSafetyMode) NusantaraColors.SurfaceDark else NusantaraColors.Canvas,
            border = BorderStroke(
                width = 1.dp,
                color = if (nightSafetyMode) NusantaraColors.SurfaceDark else NusantaraColors.Border,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (nightSafetyMode) Color.White.copy(alpha = 0.16f) else NusantaraColors.PrimaryTint,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightsStay,
                        contentDescription = null,
                        tint = if (nightSafetyMode) Color.White else NusantaraColors.PrimaryFilled,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mode Perjalanan Malam & PIN Wajib",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (nightSafetyMode) Color.White else NusantaraColors.TextPrimary,
                    )
                    Text(
                        text = if (nightSafetyMode) {
                            "Aktif: kartu PIN 4-digit kontras gelap & pemantauan prioritas GoSafe menyala."
                        } else {
                            "Aktifkan perlindungan ekstra dan pengingat verifikasi PIN saat berkendara malam."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (nightSafetyMode) Color.White.copy(alpha = 0.84f) else NusantaraColors.TextSecondary,
                    )
                }
                Switch(
                    checked = nightSafetyMode,
                    onCheckedChange = { checked ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleNightSafetyMode(checked)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (checked) "Mode Perjalanan Malam & PIN GoSafe diaktifkan." else "Mode Perjalanan Malam dinonaktifkan.",
                            )
                        }
                    },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Kontak Darurat GoSafe (${contacts.size}/${SafetyAndOfflineRules.MAX_EMERGENCY_CONTACTS})",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = "Prioritas Live Guardian", style = MaterialTheme.typography.labelSmall, color = NusantaraColors.PrimaryInk)
        }

        if (contacts.isEmpty()) {
            EmptyStateCard(
                title = "Belum Ada Kontak Darurat",
                description = "Tambahkan hingga 3 kontak keluarga atau teman terpercaya agar mereka menerima tautan Live Guardian saat darurat.",
            )
        } else {
            contacts.forEach { contact ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.Canvas,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(NusantaraColors.PrimaryTint, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = contact.name.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = contact.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "${contact.phone} • ${contact.relation}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    repository.deleteEmergencyContact(contact.contactId)
                                    snackbarHostState.showSnackbar("Kontak ${contact.name} dihapus.")
                                }
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Hapus kontak ${contact.name}",
                                tint = NusantaraColors.AlertInk,
                            )
                        }
                    }
                }
            }
        }

        if (contacts.size < SafetyAndOfflineRules.MAX_EMERGENCY_CONTACTS) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Tambah Kontak Darurat", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Kontak") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor Telepon (+62...)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = relation,
                        onValueChange = { relation = it },
                        label = { Text("Hubungan (mis. Ibu, Kakak)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (errorMessage != null) {
                        ErrorStateCard(
                            title = "Tidak Dapat Menyimpan",
                            message = errorMessage.orEmpty(),
                        )
                    }

                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val savedName = name.trim()
                            scope.launch {
                                val res = repository.addEmergencyContact(name, phone, relation)
                                if (res.ok) {
                                    name = ""
                                    phone = ""
                                    errorMessage = null
                                    snackbarHostState.showSnackbar("Kontak darurat $savedName tersimpan.")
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
        }

        // Promo & Voucher Hub Shortcut Row
        Surface(
            onClick = onOpenPromoHub,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = NusantaraColors.PrimaryInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ecoVoucherCount > 0) "Promo & Voucher Saya ($ecoVoucherCount GoGreen)" else "Promo & Voucher Saya",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(text = "Salin kode promo perjalanan dan voucher Eco-Points aktif", style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka Promo dan Voucher Saya",
                    tint = NusantaraColors.TextSecondary,
                )
            }
        }

        // Trip History & Receipt Shortcut Row
        Surface(
            onClick = onOpenActivity,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = NusantaraColors.PrimaryInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Riwayat Perjalanan ($completedTripsCount)", style = MaterialTheme.typography.labelLarge)
                    Text(text = "Lihat struk pembayaran & pesan ulang rute 1-ketuk", style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka Riwayat Perjalanan",
                    tint = NusantaraColors.TextSecondary,
                )
            }
        }

        // Low-Signal Mode Shortcut Row
        Surface(
            onClick = onOpenOfflineMode,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = NusantaraColors.SecondaryInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Mode Sinyal Lemah & SMS 3456", style = MaterialTheme.typography.labelLarge)
                    Text(text = "Antrean pesanan hemat data saat koneksi terbatas", style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka Mode Sinyal Lemah",
                    tint = NusantaraColors.TextSecondary,
                )
            }
        }

        // Help Center & Issue Reporting Shortcut Row
        Surface(
            onClick = onOpenHelpCenter,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = NusantaraColors.PrimaryInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (supportTicketCount > 0) "Bantuan GoJake ($supportTicketCount tiket)" else "Bantuan GoJake & Laporan Kendala",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(text = "FAQ perjalanan, barang tertinggal, dan kontak Satgas 1193", style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka Pusat Bantuan GoJake",
                    tint = NusantaraColors.TextSecondary,
                )
            }
        }

        // Replay Onboarding Guide Shortcut Row
        Surface(
            onClick = onReplayOnboarding,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = NusantaraColors.TertiaryInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Lihat Panduan Fitur GoJake", style = MaterialTheme.typography.labelLarge)
                    Text(text = "Putar ulang pengenalan 3 fitur unggulan (GoSafe, GoBareng, GoGreen)", style = MaterialTheme.typography.bodySmall)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka panduan fitur GoJake",
                    tint = NusantaraColors.TextSecondary,
                )
            }
        }

        // Collapsible Network Simulator (hidden by default so consumer UI stays clean)
        Surface(
            onClick = { showNetworkSimulator = !showNetworkSimulator },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Simulasi Kondisi Jaringan (${signalState.quality.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TextSecondary,
                    )
                    Icon(
                        imageVector = if (showNetworkSimulator) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Buka simulasi jaringan",
                        tint = NusantaraColors.TextSecondary,
                    )
                }
                AnimatedVisibility(
                    visible = showNetworkSimulator,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NetworkQuality.entries.forEach { q ->
                                val selected = signalState.quality == q
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSimulateNetwork(q)
                                        scope.launch { snackbarHostState.showSnackbar("Simulasi jaringan: ${q.label}") }
                                    },
                                    label = {
                                        Text(
                                            text = when (q) {
                                                NetworkQuality.FAST_4G -> "4G"
                                                NetworkQuality.SLOW_2G -> "2G"
                                                NetworkQuality.OFFLINE -> "Offline"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 44.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NusantaraColors.PrimaryTint,
                                        containerColor = NusantaraColors.Canvas,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                scope.launch {
                    repository.signOut()
                    onSignedOut()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.5.dp, NusantaraColors.AlertRedFilled),
        ) {
            Text(
                text = "Keluar dari Akun",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.AlertInk,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
    }

    val activeSlot = editingPlaceSlot
    if (activeSlot != null) {
        val isHome = activeSlot == "home"
        PlacePickerSheet(
            title = if (isHome) "Atur Alamat Rumah" else "Atur Alamat Kantor",
            placeholder = if (isHome) "Cari area rumah atau ketik alamat..." else "Cari gedung kantor atau kawasan...",
            referenceCoords = JakartaPlaces.DEFAULT_ORIGIN.coords,
            onSelectPlace = { chosen ->
                if (isHome) repository.updateSavedHome(chosen.name) else repository.updateSavedOffice(chosen.name)
                editingPlaceSlot = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isHome) "Alamat Rumah diperbarui ke ${chosen.name}." else "Alamat Kantor diperbarui ke ${chosen.name}.",
                    )
                }
            },
            onDismiss = { editingPlaceSlot = null },
        )
    }

    if (showEditProfileSheet) {
        EditProfileBottomSheet(
            initialName = displayName,
            initialPhone = userProfilePrefs.phoneNumber,
            onSave = { nextName, nextPhone ->
                val res = repository.updateUserProfile(nextName, nextPhone)
                if (res.ok) {
                    showEditProfileSheet = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Profil diperbarui ke $nextName.")
                    }
                }
                res.errorMessage
            },
            onDismiss = { showEditProfileSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileBottomSheet(
    initialName: String,
    initialPhone: String,
    onSave: (String, String) -> String?,
    onDismiss: () -> Unit,
) {
    var nameInput by remember { mutableStateOf(initialName) }
    var phoneInput by remember { mutableStateOf(initialPhone) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Edit Profil Pengguna", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Nama tampilan digunakan di sapaan Beranda dan identitas pesanan mitra.",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it.take(40)
                    errorMsg = null
                },
                label = { Text("Nama Tampilan") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = phoneInput,
                onValueChange = {
                    phoneInput = it.take(20)
                    errorMsg = null
                },
                label = { Text("Nomor Ponsel (+62...)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = NusantaraColors.AlertInk,
                )
            }
            Button(
                onClick = { errorMsg = onSave(nameInput, phoneInput) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NusantaraColors.PrimaryFilled,
                    contentColor = Color.White,
                ),
            ) {
                Text(text = "Simpan Perubahan", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
