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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Text(
            text = "GoJake Android",
            style = MaterialTheme.typography.headlineLarge,
            color = NusantaraColors.PrimaryFilled,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Masuk untuk memesan perjalanan, memantau rute GoSafe, dan menyinkronkan antrean offline.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(16.dp))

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
                        text = "Kunci SUPABASE_URL dan SUPABASE_PUBLISHABLE_KEY belum diisi di local.properties. Kamu tetap bisa menguji seluruh alur aplikasi secara lokal.",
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
                        Text(text = "Masuk dengan Mode Sandbox Lokal", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AuthTab.entries.forEach { tab ->
                val selected = activeTab == tab
                FilterChip(
                    selected = selected,
                    onClick = {
                        activeTab = tab
                        errorMessage = null
                        infoMessage = null
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NusantaraColors.PrimaryTint,
                        containerColor = NusantaraColors.SurfaceCard,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = NusantaraColors.Border,
                        selectedBorderColor = NusantaraColors.PrimaryAccent,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == AuthTab.SIGN_UP) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Nama Lengkap") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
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
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            ErrorStateCard(
                title = "Gagal Memproses Autentikasi",
                message = errorMessage.orEmpty(),
            )
        }

        if (infoMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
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

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            enabled = !busy,
            onClick = {
                errorMessage = null
                infoMessage = null
                if (email.trim().isEmpty()) {
                    errorMessage = "Email wajib diisi."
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
                        errorMessage = res.error ?: "Terjadi kesalahan autentikasi."
                    } else if (res.message != null) {
                        infoMessage = res.message
                    } else {
                        onAuthenticated()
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
            if (busy) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.height(20.dp),
                )
            } else {
                val label = when (activeTab) {
                    AuthTab.SIGN_IN -> "Masuk ke Akun"
                    AuthTab.SIGN_UP -> "Buat Akun Baru"
                    AuthTab.EMAIL_OTP -> if (otpSent) "Verifikasi Kode OTP" else "Kirim Kode OTP 6 Digit"
                }
                Text(text = label, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onOpenOfflineMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.5.dp, NusantaraColors.Border),
        ) {
            Text(
                text = "Buka Mode Sinyal Lemah & SMS 3456 (Tanpa Login)",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.TextPrimary,
            )
        }
    }
}
