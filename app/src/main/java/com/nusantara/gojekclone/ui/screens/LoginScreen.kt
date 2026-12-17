package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

private enum class AuthTab(val label: String) {
    SIGN_IN("Masuk"),
    SIGN_UP("Daftar"),
    EMAIL_OTP("OTP Email"),
}

@Composable
fun LoginScreen(
    repository: GoJakeRepository,
    authState: AuthSessionState,
    onAuthenticated: () -> Unit,
    onOpenOfflineMode: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(AuthTab.SIGN_IN) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        // Brand emblem header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(NusantaraColors.PrimaryFilled, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = "Logo GoJake",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column {
                Text(
                    text = "GoJake",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NusantaraColors.PrimaryFilled,
                )
                Text(
                    text = "Mobilitas Harian & Perlindungan GoSafe",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = when (activeTab) {
                AuthTab.SIGN_IN -> "Selamat datang kembali"
                AuthTab.SIGN_UP -> "Buat akun GoJake baru"
                AuthTab.EMAIL_OTP -> "Masuk cepat lewat kode OTP"
            },
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pesan GoRide, GoCar, GoBareng, dan pantau rute aman dalam satu aplikasi.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!authState.isSupabaseConfigured) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.WarningBg,
                border = BorderStroke(1.dp, NusantaraColors.WarningBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Mode Sandbox Lokal Tersedia",
                        style = MaterialTheme.typography.titleMedium,
                        color = NusantaraColors.WarningText,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kunci Supabase belum diisi. Kamu dapat langsung mencoba seluruh fitur secara lokal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NusantaraColors.WarningText,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            repository.enterSandboxMode()
                            onAuthenticated()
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
                        Text(text = "Lanjutkan Mode Sandbox", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Tactile Segmented Pill Tabs
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(999.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AuthTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Tab) {
                                activeTab = tab
                                errorMessage = null
                                infoMessage = null
                            },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) NusantaraColors.Canvas else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (activeTab == AuthTab.SIGN_UP) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Nama Lengkap") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Alamat Email") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = if (activeTab == AuthTab.EMAIL_OTP && !otpSent) ImeAction.Done else ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (activeTab == AuthTab.SIGN_IN || activeTab == AuthTab.SIGN_UP) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Kata Sandi") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (showPassword) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (activeTab == AuthTab.EMAIL_OTP && otpSent) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = otpCode,
                onValueChange = { input -> otpCode = input.filter { it.isDigit() }.take(6) },
                label = { Text("Kode OTP 6 Digit") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            ErrorStateCard(
                title = "Tidak Dapat Masuk",
                message = errorMessage.orEmpty(),
            )
        }

        if (infoMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.PrimaryTint,
                border = BorderStroke(1.dp, NusantaraColors.PrimaryAccent),
            ) {
                Text(
                    text = infoMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NusantaraColors.PrimaryFilled,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            enabled = !busy,
            onClick = {
                errorMessage = null
                infoMessage = null
                if (email.trim().isEmpty()) {
                    errorMessage = "Alamat email wajib diisi."
                    return@Button
                }
                scope.launch {
                    busy = true
                    val res = when (activeTab) {
                        AuthTab.SIGN_IN -> repository.signInWithPassword(email, password)
                        AuthTab.SIGN_UP -> repository.signUpWithEmail(email, password, fullName)
                        AuthTab.EMAIL_OTP -> {
                            if (!otpSent) {
                                repository.sendEmailOtp(email).also { if (it.ok) otpSent = true }
                            } else {
                                repository.verifyEmailOtp(email, otpCode)
                            }
                        }
                    }
                    busy = false
                    if (!res.ok) {
                        errorMessage = res.error ?: "Terjadi kendala saat masuk."
                    } else if (res.message != null) {
                        infoMessage = res.message
                    } else {
                        onAuthenticated()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NusantaraColors.PrimaryFilled,
                contentColor = Color.White,
            ),
        ) {
            if (busy) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                val label = when (activeTab) {
                    AuthTab.SIGN_IN -> "Masuk ke GoJake"
                    AuthTab.SIGN_UP -> "Buat Akun Sekarang"
                    AuthTab.EMAIL_OTP -> if (otpSent) "Verifikasi Kode OTP" else "Kirim Kode OTP 6 Digit"
                }
                Text(text = label, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onOpenOfflineMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Icon(
                imageVector = Icons.Filled.SignalCellularAlt,
                contentDescription = null,
                tint = NusantaraColors.TextPrimary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(
                text = "Sinyal Lemah? Pesan via Mode Hemat & SMS",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.TextPrimary,
            )
        }
    }
}
