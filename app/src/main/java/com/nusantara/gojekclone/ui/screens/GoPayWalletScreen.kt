package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.GoPayWalletState
import com.nusantara.gojekclone.domain.model.WalletTransaction
import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import com.nusantara.gojekclone.ui.components.AnimatedRupiahText
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.GoPayPinSheet
import com.nusantara.gojekclone.ui.components.SegmentedPillBar
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

private data class PendingGoPayTransfer(
    val name: String,
    val phone: String,
    val amount: Int,
    val note: String,
)

@Composable
fun GoPayWalletScreen(
    repository: GoJakeRepository,
    wallet: GoPayWalletState,
    goPayPinEnabled: Boolean = true,
    isDefaultPin: Boolean = true,
    onBack: () -> Unit,
    onOpenQrisPay: () -> Unit,
    onBookRide: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()
    var filterTab by remember { mutableIntStateOf(0) } // 0 = Semua, 1 = Masuk, 2 = Keluar
    var showTopUpSheet by remember { mutableStateOf(false) }
    var showTransferSheet by remember { mutableStateOf(false) }
    var showChangePinSheet by remember { mutableStateOf(false) }
    var pendingTransfer by remember { mutableStateOf<PendingGoPayTransfer?>(null) }

    val visibleTx = remember(wallet.transactions, filterTab) {
        when (filterTab) {
            1 -> wallet.transactions.filter { it.amountDelta > 0 }
            2 -> wallet.transactions.filter { it.amountDelta < 0 }
            else -> wallet.transactions
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.ScreenBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            AppTopBar(title = "Dompet GoPay", onBack = onBack)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spec.maxContentWidthDp.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spec.horizontalPaddingDp.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(spec.sectionGapDp.dp),
            ) {
                // GoPay Deep Blue/Teal Hero Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NusantaraColors.TertiaryBlue, Color(0xFF00485A)),
                            ),
                        ),
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.width * 0.36f,
                            center = Offset(size.width * 0.90f, size.height * 0.14f),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.width * 0.24f,
                            center = Offset(size.width * 0.08f, size.height * 0.94f),
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "SALDO GOPAY AKTIF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = "Instan • 0% Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        AnimatedRupiahText(
                            amount = wallet.balance,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showTopUpSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 46.dp)
                                    .tactilePressScale(0.96f),
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = NusantaraColors.TertiaryBlue,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                                    Text(
                                        text = "Isi Saldo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NusantaraColors.TertiaryBlue,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showTransferSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 46.dp),
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                                    Text(
                                        text = "Transfer",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenQrisPay()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 46.dp),
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCode2,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                                    Text(
                                        text = "QRIS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Top-Up Row
                Text(text = "Isi Saldo Cepat 1-Ketuk", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GoPayWalletRules.TOP_UP_PRESETS.take(3).forEach { nominal ->
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val res = repository.topUpGoPay(nominal, "BCA Virtual Account")
                                if (res.ok) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Saldo +${Formatters.rupiah(nominal)} berhasil ditambahkan!")
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = NusantaraColors.Canvas,
                            border = BorderStroke(1.dp, NusantaraColors.Border),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(
                                    text = "+${nominal / 1000}rb",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.TertiaryInk,
                                )
                            }
                        }
                    }
                }

                // GoPay 6-Digit Security PIN Control Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.Canvas,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(NusantaraColors.InfoTint, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = NusantaraColors.TertiaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = "PIN Keamanan GoPay (6-Digit)", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = if (goPayPinEnabled) {
                                    "Aktif untuk konfirmasi Transfer & QRIS"
                                } else {
                                    "Nonaktif • transaksi diproses langsung"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextSecondary,
                            )
                        }
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showChangePinSheet = true
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = NusantaraColors.InfoTint,
                        ) {
                            Text(
                                text = "Ubah",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.TertiaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                        Switch(
                            checked = goPayPinEnabled,
                            onCheckedChange = { checked ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                repository.setGoPayPinEnabled(checked)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (checked) "PIN GoPay 6-digit diaktifkan." else "Verifikasi PIN GoPay dinonaktifkan.",
                                    )
                                }
                            },
                        )
                    }
                }

                // Filterable Mutation History
                Text(text = "Riwayat Mutasi (${visibleTx.size})", style = MaterialTheme.typography.titleMedium)
                SegmentedPillBar(
                    labels = listOf("Semua", "Masuk", "Keluar"),
                    selectedIndex = filterTab,
                    onSelect = { idx ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        filterTab = idx
                    },
                    activeColor = NusantaraColors.TertiaryInk,
                )

                if (visibleTx.isEmpty()) {
                    EmptyStateCard(
                        title = "Belum Ada Mutasi",
                        description = "Transaksi isi saldo atau pembayaran perjalanan dengan GoPay akan tercatat otomatis di sini.",
                    )
                } else {
                    visibleTx.forEach { tx ->
                        WalletTransactionCard(tx = tx)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }

    if (showTopUpSheet) {
        TopUpGoPaySheet(
            onConfirmTopUp = { amount, channel ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val res = repository.topUpGoPay(amount, channel)
                showTopUpSheet = false
                if (res.ok) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Berhasil isi saldo ${Formatters.rupiah(amount)} via $channel.")
                    }
                }
            },
            onDismiss = { showTopUpSheet = false },
        )
    }

    if (showTransferSheet) {
        TransferGoPaySheet(
            currentBalance = wallet.balance,
            onConfirmTransfer = { name, phone, amount, note ->
                val check = GoPayWalletRules.validateTransfer(wallet.balance, name.ifBlank { phone }, amount)
                if (!check.ok) {
                    check.errorMessage
                } else if (goPayPinEnabled) {
                    showTransferSheet = false
                    pendingTransfer = PendingGoPayTransfer(name, phone, amount, note)
                    null
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val res = repository.transferGoPay(name, phone, amount, note)
                    if (res.ok) {
                        showTransferSheet = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Transfer ${Formatters.rupiah(amount)} ke $name berhasil!")
                        }
                    }
                    res.errorMessage
                }
            },
            onDismiss = { showTransferSheet = false },
        )
    }

    val waitingTransfer = pendingTransfer
    if (waitingTransfer != null) {
        GoPayPinSheet(
            title = "Masukkan PIN GoPay",
            subtitle = "Konfirmasi transfer ${Formatters.rupiah(waitingTransfer.amount)} ke ${waitingTransfer.name}",
            hintText = if (isDefaultPin) "PIN bawaan: 123456 • bisa diubah di Dompet GoPay" else null,
            onPinCompleted = { enteredPin ->
                if (!repository.verifyGoPayPin(enteredPin)) {
                    "PIN GoPay salah. Silakan coba lagi."
                } else {
                    val res = repository.transferGoPay(
                        waitingTransfer.name,
                        waitingTransfer.phone,
                        waitingTransfer.amount,
                        waitingTransfer.note,
                    )
                    pendingTransfer = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (res.ok) {
                                "Transfer ${Formatters.rupiah(waitingTransfer.amount)} ke ${waitingTransfer.name} berhasil!"
                            } else {
                                res.errorMessage ?: "Transfer gagal diproses."
                            },
                        )
                    }
                    null
                }
            },
            onDismiss = { pendingTransfer = null },
        )
    }

    if (showChangePinSheet) {
        GoPayPinSheet(
            title = "Atur PIN GoPay Baru",
            subtitle = "Masukkan 6 digit angka baru untuk melindungi transaksi Transfer dan QRIS.",
            hintText = "Hindari tanggal lahir atau angka yang mudah ditebak",
            onPinCompleted = { newPin ->
                val res = repository.updateGoPayPin(newPin)
                if (!res.ok) {
                    res.errorMessage ?: "Format PIN tidak valid."
                } else {
                    showChangePinSheet = false
                    scope.launch {
                        snackbarHostState.showSnackbar("PIN GoPay 6-digit berhasil diperbarui!")
                    }
                    null
                }
            },
            onDismiss = { showChangePinSheet = false },
        )
    }
}

@Composable
private fun WalletTransactionCard(tx: WalletTransaction) {
    val isCredit = tx.amountDelta >= 0
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.Canvas,
        border = BorderStroke(1.dp, NusantaraColors.Border),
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
                        if (isCredit) NusantaraColors.PrimaryTint else NusantaraColors.SurfaceCard,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                    contentDescription = null,
                    tint = if (isCredit) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tx.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Formatters.tripDate(tx.createdAtEpochMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = NusantaraColors.TextSecondary,
                )
            }
            Text(
                text = if (isCredit) "+${Formatters.rupiah(tx.amountDelta)}" else "-${Formatters.rupiah(-tx.amountDelta)}",
                style = MaterialTheme.typography.titleMedium,
                color = if (isCredit) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopUpGoPaySheet(
    onConfirmTopUp: (Int, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var selectedNominal by remember { mutableIntStateOf(100_000) }
    var selectedChannel by remember { mutableStateOf(GoPayWalletRules.TOP_UP_CHANNELS.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Isi Saldo GoPay", style = MaterialTheme.typography.headlineSmall)
            Text(text = "Pilih nominal dan metode sumber dana instan.", style = MaterialTheme.typography.bodySmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoPayWalletRules.TOP_UP_PRESETS.forEach { nominal ->
                    val active = selectedNominal == nominal
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedNominal = nominal
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) NusantaraColors.InfoTint else NusantaraColors.SurfaceCard,
                        border = BorderStroke(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.Border,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = "${nominal / 1000}rb",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.TextPrimary,
                            )
                        }
                    }
                }
            }

            GoPayWalletRules.TOP_UP_CHANNELS.forEach { channel ->
                val active = selectedChannel == channel
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedChannel = channel
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) NusantaraColors.InfoTint.copy(alpha = 0.55f) else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = NusantaraColors.TertiaryInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = channel,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Metode terpilih",
                                tint = NusantaraColors.TertiaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onConfirmTopUp(selectedNominal, selectedChannel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NusantaraColors.TertiaryBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "Konfirmasi Isi Saldo • ${Formatters.rupiah(selectedNominal)}",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransferGoPaySheet(
    currentBalance: Int,
    onConfirmTransfer: (name: String, phone: String, amount: Int, note: String) -> String?,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var recipientName by remember { mutableStateOf(GoPayWalletRules.QUICK_CONTACTS.first().name) }
    var recipientPhone by remember { mutableStateOf(GoPayWalletRules.QUICK_CONTACTS.first().phone) }
    var selectedNominal by remember { mutableIntStateOf(25_000) }
    var note by remember { mutableStateOf("Patungan GoBareng") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Transfer & Patungan GoPay", style = MaterialTheme.typography.headlineSmall)
                Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.InfoTint) {
                    Text(
                        text = Formatters.rupiah(currentBalance),
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TertiaryInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(text = "Kontak Cepat", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoPayWalletRules.QUICK_CONTACTS.forEach { contact ->
                    val active = recipientPhone == contact.phone
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            recipientName = contact.name
                            recipientPhone = contact.phone
                            note = contact.tag
                            errorMsg = null
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) NusantaraColors.InfoTint else NusantaraColors.SurfaceCard,
                        border = BorderStroke(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.Border,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = contact.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = contact.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = recipientName,
                onValueChange = {
                    recipientName = it
                    errorMsg = null
                },
                label = { Text("Nama / Nomor Tujuan GoPay") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoPayWalletRules.TRANSFER_PRESETS.forEach { nominal ->
                    val active = selectedNominal == nominal
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedNominal = nominal
                            errorMsg = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.SurfaceCard,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.Border,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = "${nominal / 1000}rb",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else NusantaraColors.TextPrimary,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 40) note = it },
                label = { Text("Catatan (Opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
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
                onClick = {
                    errorMsg = onConfirmTransfer(recipientName, recipientPhone, selectedNominal, note)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NusantaraColors.TertiaryBlue,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = "Kirim ${Formatters.rupiah(selectedNominal)} Sekarang",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
