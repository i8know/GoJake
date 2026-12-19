package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    val icon: ImageVector,
    val topColor: Color,
    val bottomColor: Color,
    val pillBg: Color,
    val pillFg: Color,
)

private val ONBOARDING_SLIDES = listOf(
    OnboardingSlide(
        badge = "PERLINDUNGAN GOSAFE 24/7",
        title = "Perjalanan Aman Setiap Saat",
        description = "Deteksi deviasi rute otomatis, tombol SOS 1-ketuk ke Satgas 1193, audio terenkripsi AES-256, dan pantauan keluarga via Live Guardian.",
        highlights = listOf("SOS 1-Ketuk", "Audio AES-256", "Live Guardian"),
        icon = Icons.Filled.Shield,
        topColor = NusantaraColors.PrimaryFilled,
        bottomColor = NusantaraColors.PrimaryDeep,
        pillBg = NusantaraColors.PrimaryTint,
        pillFg = NusantaraColors.PrimaryFilled,
    ),
    OnboardingSlide(
        badge = "GOBARENG & GOCOMMUTE",
        title = "Hemat 40% & Bebas Tarif Surge",
        description = "Berbagi rute searah dengan jaminan deviasi maksimal 10 menit di GoBareng, atau kunci tarif tetap harian ke kantor lewat paket GoCommute.",
        highlights = listOf("Hemat hingga 40%", "Tarif Anti-Surge", "Driver Favorit"),
        icon = Icons.Filled.Groups,
        topColor = NusantaraColors.TertiaryBlue,
        bottomColor = Color(0xFF00485A),
        pillBg = NusantaraColors.InfoTint,
        pillFg = NusantaraColors.TertiaryBlue,
    ),
    OnboardingSlide(
        badge = "GOGREEN EV & MODE HEMAT",
        title = "Raih Eco-Points, Tetap Jalan Saat Offline",
        description = "Kurangi emisi CO2 dengan armada listrik GoGreen EV dan tukar voucher hadiah. Tetap bisa memesan via Mode Hemat & SMS 3456 saat sinyal lemah.",
        highlights = listOf("Armada Listrik EV", "Voucher Hadiah", "SMS 3456"),
        icon = Icons.Filled.Eco,
        topColor = NusantaraColors.SecondaryTeal,
        bottomColor = NusantaraColors.SecondaryTealDeep,
        pillBg = NusantaraColors.EcoTint,
        pillFg = NusantaraColors.SecondaryTeal,
    ),
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { ONBOARDING_SLIDES.size })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val currentSlide = ONBOARDING_SLIDES[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == ONBOARDING_SLIDES.lastIndex

    val ctaColor by animateColorAsState(
        targetValue = currentSlide.topColor,
        animationSpec = tween(260),
        label = "onboardingCtaColor",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.Canvas)
            .navigationBarsPadding(),
    ) {
        // Upper Curved Hero Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIdx ->
            val slide = ONBOARDING_SLIDES[pageIdx]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Curved Nusantara Gradient Artwork Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f)
                        .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                        .background(Brush.verticalGradient(listOf(slide.topColor, slide.bottomColor))),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.width * 0.48f,
                            center = Offset(size.width * 0.88f, size.height * 0.16f),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.width * 0.34f,
                            center = Offset(size.width * 0.12f, size.height * 0.88f),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.07f),
                            radius = size.minDimension * 0.36f,
                            center = Offset(size.width * 0.5f, size.height * 0.54f),
                        )
                    }

                    // Top Brand + Skip bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "GoJake",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        if (!isLastPage) {
                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onFinished()
                                },
                            ) {
                                Text(
                                    text = "Lewati",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    // Centered Medallion Emblem
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .background(Color.White.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                modifier = Modifier.size(96.dp),
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 8.dp,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = slide.title,
                                        tint = slide.topColor,
                                        modifier = Modifier.size(48.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Lower Typography & Feature Pills
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f)
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = slide.pillBg,
                    ) {
                        Text(
                            text = slide.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = slide.pillFg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = NusantaraColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        slide.highlights.forEach { chip ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NusantaraColors.SurfaceCard,
                                border = BorderStroke(1.dp, NusantaraColors.Border),
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Indicator Dots + Primary Action CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ONBOARDING_SLIDES.indices.forEach { idx ->
                    val selected = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        animationSpec = tween(220),
                        label = "dotWidth$idx",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) ctaColor else NusantaraColors.DragHandle),
                    )
                }
            }

            Button(
                onClick = {
                    if (isLastPage) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onFinished()
                    } else {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ctaColor,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = if (isLastPage) "Mulai Pakai GoJake" else "Lanjut",
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
