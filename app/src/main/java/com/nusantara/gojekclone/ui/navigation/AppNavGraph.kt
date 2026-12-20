package com.nusantara.gojekclone.ui.navigation

import android.content.Context
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Commute
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SyncState
import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.NotificationRules
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.screens.ActiveTripScreen
import com.nusantara.gojekclone.ui.screens.ActivityScreen
import com.nusantara.gojekclone.ui.screens.BookingScreen
import com.nusantara.gojekclone.ui.screens.CommuteConfigureScreen
import com.nusantara.gojekclone.ui.screens.CommuteScreen
import com.nusantara.gojekclone.ui.screens.DriverChatScreen
import com.nusantara.gojekclone.ui.screens.GoBarengMatchScreen
import com.nusantara.gojekclone.ui.screens.GoBarengTrackingScreen
import com.nusantara.gojekclone.ui.screens.GoGreenScreen
import com.nusantara.gojekclone.ui.screens.GoPayWalletScreen
import com.nusantara.gojekclone.ui.screens.HelpCenterScreen
import com.nusantara.gojekclone.ui.screens.HomeScreen
import com.nusantara.gojekclone.ui.screens.LiveGuardianScreen
import com.nusantara.gojekclone.ui.screens.LoginScreen
import com.nusantara.gojekclone.ui.screens.NotificationsScreen
import com.nusantara.gojekclone.ui.screens.OfflineModeScreen
import com.nusantara.gojekclone.ui.screens.OnboardingScreen
import com.nusantara.gojekclone.ui.screens.ProfileScreen
import com.nusantara.gojekclone.ui.screens.PromoHubScreen
import com.nusantara.gojekclone.ui.screens.QrisPayScreen
import com.nusantara.gojekclone.ui.screens.TripSummaryScreen
import com.nusantara.gojekclone.ui.theme.NusantaraColors

object Routes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val COMMUTE = "commute"
    const val COMMUTE_CONFIGURE = "commute-configure"
    const val GOGREEN = "gogreen"
    const val PROFILE = "profile"
    const val BOOKING = "booking/{service}?dest={dest}&promo={promo}"
    const val ACTIVE_TRIP = "trip"
    const val DRIVER_CHAT = "driver-chat"
    const val ACTIVITY = "activity"
    const val NOTIFICATIONS = "notifications"
    const val GOPAY = "gopay"
    const val QRIS_PAY = "qris-pay"
    const val PROMO_HUB = "promo-hub"
    const val HELP = "help-center"
    const val TRIP_SUMMARY = "trip-summary"
    const val GOBARENG = "gobareng"
    const val GOBARENG_TRACKING = "gobareng-tracking"
    const val GUARDIAN = "guardian/{shareToken}"
    const val OFFLINE = "offline-mode"

    fun booking(serviceType: ServiceType, destination: String? = null, promoCode: String? = null): String {
        val safeToken = JakartaPlaces.encodeRouteParam(destination)
        val safePromo = promoCode?.trim()?.takeIf { it.isNotEmpty() }
        val queryParts = buildList {
            if (safeToken != null) add("dest=$safeToken")
            if (safePromo != null) add("promo=$safePromo")
        }
        return if (queryParts.isEmpty()) {
            "booking/${serviceType.name}"
        } else {
            "booking/${serviceType.name}?${queryParts.joinToString("&")}"
        }
    }
    fun guardian(shareToken: String) = "guardian/$shareToken"

    fun isPublicRoute(route: String?): Boolean {
        if (route == null) return false
        return route == ONBOARDING || route == LOGIN || route == OFFLINE || route.startsWith("guardian/")
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

// Fixed 4-slot Nusantara bottom bar (DESIGN.md): Beranda, GoCommute, GoGreen, Profil
private val MAIN_TABS = listOf(
    BottomTab(Routes.HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(Routes.COMMUTE, "GoCommute", Icons.Filled.Commute, Icons.Outlined.Commute),
    BottomTab(Routes.GOGREEN, "GoGreen", Icons.Filled.Eco, Icons.Outlined.Eco),
    BottomTab(Routes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun AppNavGraph(
    repository: GoJakeRepository,
    incomingGuardianToken: String?,
    onConsumedGuardianToken: () -> Unit,
    onDarkHeroHeaderChanged: (Boolean) -> Unit = {},
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val onboardingPrefs = remember { context.getSharedPreferences("gojake_ui_prefs", Context.MODE_PRIVATE) }
    val hasSeenOnboarding = remember { onboardingPrefs.getBoolean("onboarding_completed", false) }
    val authState by repository.authState.collectAsState()
    val signalState by repository.signalState.collectAsState()
    val activeTrip by repository.activeTrip.collectAsState()
    val tripHistory by repository.tripHistory.collectAsState()
    val activeAlert by repository.activeAlert.collectAsState()
    val activeCarpool by repository.activeCarpoolBooking.collectAsState()
    val commuteSub by repository.commuteSubscription.collectAsState()
    val ecoWallet by repository.ecoWallet.collectAsState()
    val ecoTrips by repository.ecoTripRecords.collectAsState()
    val ecoRedemptions by repository.ecoRedemptions.collectAsState()
    val lastSummary by repository.lastCompletedSummary.collectAsState()
    val offlineOrders by repository.offlineOrders.collectAsState()
    val emergencyContacts by repository.emergencyContacts.collectAsState()
    val chatByTrip by repository.chatByTrip.collectAsState()
    val driverTypingTripId by repository.driverTypingTripId.collectAsState()
    val notifications by repository.notifications.collectAsState()
    val savedPlaces by repository.savedPlaces.collectAsState()
    val goPayWallet by repository.goPayWallet.collectAsState()
    val goPayPin by repository.goPayPin.collectAsState()
    val goPayPinEnabled by repository.goPayPinEnabled.collectAsState()
    val isDefaultGoPayPin = goPayPin == GoPayWalletRules.DEFAULT_GOPAY_PIN
    val supportTickets by repository.supportTickets.collectAsState()
    val nightSafetyMode by repository.nightSafetyMode.collectAsState()
    val tripExtrasById by repository.tripExtrasById.collectAsState()
    val claimedEcoMissions by repository.claimedEcoMissions.collectAsState()
    val recentPlaceLabels by repository.recentPlaceLabels.collectAsState()
    val userProfilePrefs by repository.userProfilePrefs.collectAsState()
    val favoriteDriverIds by repository.favoriteDriverIds.collectAsState()
    val themeMode by repository.themeMode.collectAsState()
    val unreadNotificationsCount = NotificationRules.unreadCount(notifications)
    val activeTripMessages = activeTrip?.let { chatByTrip[it.tripId].orEmpty() }.orEmpty()
    val unreadChatCount = activeTripMessages.count { it.fromDriver && !it.isRead }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainNav = currentRoute in setOf(Routes.HOME, Routes.COMMUTE, Routes.GOGREEN, Routes.PROFILE)
    val responsive = rememberResponsiveSpec()
    val showBottomBar = showMainNav && !responsive.useNavigationRail
    val showNavRail = showMainNav && responsive.useNavigationRail

    LaunchedEffect(currentRoute) {
        onDarkHeroHeaderChanged(currentRoute in setOf(Routes.HOME, Routes.LOGIN, Routes.ONBOARDING))
    }

    LaunchedEffect(incomingGuardianToken) {
        val token = incomingGuardianToken?.trim().orEmpty()
        if (token.isNotEmpty()) {
            navController.navigate(Routes.guardian(token))
            onConsumedGuardianToken()
        }
    }

    LaunchedEffect(authState.isAuthenticated, currentRoute) {
        if (!authState.isAuthenticated && currentRoute != null && !Routes.isPublicRoute(currentRoute)) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination = when {
        !hasSeenOnboarding -> Routes.ONBOARDING
        authState.isAuthenticated -> Routes.HOME
        else -> Routes.LOGIN
    }

    Scaffold(
        containerColor = NusantaraColors.ScreenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column(modifier = Modifier.background(NusantaraColors.Canvas)) {
                    HorizontalDivider(thickness = 1.dp, color = NusantaraColors.Border)
                    NavigationBar(
                        modifier = Modifier.navigationBarsPadding(),
                        containerColor = NusantaraColors.Canvas,
                        tonalElevation = 0.dp,
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.12f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "tabIconScale_${tab.route}",
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.scale(iconScale),
                                    )
                                },
                                label = {
                                    Text(text = tab.label, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NusantaraColors.PrimaryInk,
                                    selectedTextColor = NusantaraColors.PrimaryInk,
                                    unselectedIconColor = NusantaraColors.TextSecondary,
                                    unselectedTextColor = NusantaraColors.TextSecondary,
                                    indicatorColor = NusantaraColors.PrimaryTint,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val mainTabRoutes = setOf(Routes.HOME, Routes.COMMUTE, Routes.GOGREEN, Routes.PROFILE)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (showNavRail) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    containerColor = NusantaraColors.Canvas,
                ) {
                    Spacer(modifier = Modifier.weight(0.4f))
                    MAIN_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                            label = "railIconScale_${tab.route}",
                        )
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.scale(iconScale),
                                )
                            },
                            label = {
                                Text(text = tab.label, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NusantaraColors.PrimaryInk,
                                selectedTextColor = NusantaraColors.PrimaryInk,
                                unselectedIconColor = NusantaraColors.TextSecondary,
                                unselectedTextColor = NusantaraColors.TextSecondary,
                                indicatorColor = NusantaraColors.PrimaryTint,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                VerticalDivider(thickness = 1.dp, color = NusantaraColors.Border)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = {
                    val isTabSwitch = initialState.destination.route in mainTabRoutes &&
                        targetState.destination.route in mainTabRoutes
                    if (isTabSwitch) {
                        fadeIn(tween(180, easing = FastOutSlowInEasing))
                    } else {
                        fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 8 }
                    }
                },
                exitTransition = {
                    val isTabSwitch = initialState.destination.route in mainTabRoutes &&
                        targetState.destination.route in mainTabRoutes
                    if (isTabSwitch) {
                        fadeOut(tween(150, easing = FastOutSlowInEasing))
                    } else {
                        fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                            slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 16 }
                    }
                },
                popEnterTransition = {
                    fadeIn(tween(210, easing = FastOutSlowInEasing)) +
                        scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.985f)
                },
                popExitTransition = {
                    fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 8 }
                },
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            onboardingPrefs.edit().putBoolean("onboarding_completed", true).apply()
                            val nextRoute = if (authState.isAuthenticated) Routes.HOME else Routes.LOGIN
                            navController.navigate(nextRoute) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                    )
                }

                composable(Routes.LOGIN) {
                    LoginScreen(
                        repository = repository,
                        authState = authState,
                        onAuthenticated = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onOpenOfflineMode = { navController.navigate(Routes.OFFLINE) },
                    )
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        authState = authState,
                        signalState = signalState,
                        activeTrip = activeTrip,
                        activeTripScheduleLabel = activeTrip?.let { tripExtrasById[it.tripId]?.scheduledLabel },
                        activeAlert = activeAlert,
                        activeCarpool = activeCarpool,
                        lastCompletedTrip = tripHistory.firstOrNull(),
                        ecoWallet = ecoWallet,
                        goPayBalance = goPayWallet.balance,
                        savedPlaces = savedPlaces,
                        recentPlaceLabels = recentPlaceLabels,
                        nightSafetyMode = nightSafetyMode,
                        emergencyContactCount = emergencyContacts.size,
                        goPayPinEnabled = goPayPinEnabled,
                        unreadNotificationsCount = unreadNotificationsCount,
                        pendingOfflineCount = offlineOrders.count { it.syncState == SyncState.PEND },
                        completedTripsCount = tripHistory.size,
                        onSelectService = { svc, dest ->
                            if (!dest.isNullOrBlank()) repository.recordRecentPlace(dest)
                            navController.navigate(Routes.booking(svc, dest))
                        },
                        onApplyPromo = { voucher ->
                            val targetService = if (voucher.evOnly) ServiceType.GOGREEN_EV else ServiceType.GOCAR
                            navController.navigate(Routes.booking(targetService, promoCode = voucher.code))
                        },
                        onOpenPromoHub = { navController.navigate(Routes.PROMO_HUB) },
                        onEnableNightSafetyMode = { repository.setNightSafetyMode(true) },
                        onOpenGoBareng = { navController.navigate(Routes.GOBARENG) },
                        onOpenGoBarengTracking = { navController.navigate(Routes.GOBARENG_TRACKING) },
                        onOpenActiveTrip = { navController.navigate(Routes.ACTIVE_TRIP) },
                        onOpenActivity = { navController.navigate(Routes.ACTIVITY) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenGoPay = { navController.navigate(Routes.GOPAY) },
                        onOpenQrisPay = { navController.navigate(Routes.QRIS_PAY) },
                        onOpenCommute = {
                            navController.navigate(Routes.COMMUTE) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenGoGreen = {
                            navController.navigate(Routes.GOGREEN) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenProfile = {
                            navController.navigate(Routes.PROFILE) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenOfflineMode = { navController.navigate(Routes.OFFLINE) },
                    )
                }

                composable(Routes.COMMUTE) {
                    CommuteScreen(
                        repository = repository,
                        subscription = commuteSub,
                        onConfigureRoute = { navController.navigate(Routes.COMMUTE_CONFIGURE) },
                        onTripDispatched = { navController.navigate(Routes.ACTIVE_TRIP) },
                    )
                }

                composable(Routes.COMMUTE_CONFIGURE) {
                    CommuteConfigureScreen(
                        repository = repository,
                        subscription = commuteSub,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Routes.GOGREEN) {
                    GoGreenScreen(
                        repository = repository,
                        wallet = ecoWallet,
                        ecoTrips = ecoTrips,
                        redemptions = ecoRedemptions,
                        claimedMissions = claimedEcoMissions,
                    )
                }

                composable(
                    route = Routes.BOOKING,
                    arguments = listOf(
                        navArgument("service") { type = NavType.StringType },
                        navArgument("dest") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("promo") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                ) { entry ->
                    val raw = entry.arguments?.getString("service")
                    val initialSvc = runCatching { ServiceType.valueOf(raw.orEmpty()) }
                        .getOrDefault(ServiceType.GORIDE)
                    val initialDest = JakartaPlaces.decodeRouteParam(entry.arguments?.getString("dest"))
                    val initialPromo = entry.arguments?.getString("promo")
                    BookingScreen(
                        repository = repository,
                        initialService = initialSvc,
                        initialDestination = initialDest,
                        initialPromoCode = initialPromo,
                        goPayBalance = goPayWallet.balance,
                        recentPlaceLabels = recentPlaceLabels,
                        favoriteDriverIds = favoriteDriverIds,
                        signalState = signalState,
                        onBack = { navController.popBackStack() },
                        onTripStarted = {
                            navController.navigate(Routes.ACTIVE_TRIP) {
                                popUpTo(Routes.HOME)
                            }
                        },
                        onOpenGoBareng = { navController.navigate(Routes.GOBARENG) },
                        onOpenGoPay = { navController.navigate(Routes.GOPAY) },
                        onRedirectOfflineMode = { navController.navigate(Routes.OFFLINE) },
                    )
                }

                composable(Routes.GOBARENG) {
                    GoBarengMatchScreen(
                        repository = repository,
                        onBack = { navController.popBackStack() },
                        onMatchConfirmed = {
                            navController.navigate(Routes.GOBARENG_TRACKING) {
                                popUpTo(Routes.HOME)
                            }
                        },
                    )
                }

                composable(Routes.GOBARENG_TRACKING) {
                    GoBarengTrackingScreen(
                        repository = repository,
                        booking = activeCarpool,
                        activeTrip = activeTrip,
                        tripExtras = activeCarpool?.let { tripExtrasById[it.tripId] },
                        favoriteDriverIds = favoriteDriverIds,
                        nightSafetyMode = nightSafetyMode,
                        unreadChatCount = unreadChatCount,
                        onBack = { navController.popBackStack() },
                        onOpenDriverChat = { navController.navigate(Routes.DRIVER_CHAT) },
                        onOpenGoSafePanel = { navController.navigate(Routes.ACTIVE_TRIP) },
                        onTripCompleted = {
                            navController.navigate(Routes.TRIP_SUMMARY) {
                                popUpTo(Routes.HOME)
                            }
                        },
                    )
                }

                composable(Routes.ACTIVE_TRIP) {
                    ActiveTripScreen(
                        repository = repository,
                        activeTrip = activeTrip,
                        activeAlert = activeAlert,
                        tripExtras = activeTrip?.let { tripExtrasById[it.tripId] },
                        favoriteDriverIds = favoriteDriverIds,
                        nightSafetyMode = nightSafetyMode,
                        emergencyContactCount = emergencyContacts.size,
                        unreadChatCount = unreadChatCount,
                        onBack = { navController.popBackStack() },
                        onOpenDriverChat = { navController.navigate(Routes.DRIVER_CHAT) },
                        onOpenGuardianPreview = { token -> navController.navigate(Routes.guardian(token)) },
                        onTripCompleted = {
                            navController.navigate(Routes.TRIP_SUMMARY) {
                                popUpTo(Routes.HOME)
                            }
                        },
                    )
                }

                composable(Routes.DRIVER_CHAT) {
                    DriverChatScreen(
                        repository = repository,
                        activeTrip = activeTrip,
                        messages = activeTripMessages,
                        isDriverTyping = activeTrip != null && driverTypingTripId == activeTrip?.tripId,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Routes.ACTIVITY) {
                    ActivityScreen(
                        trips = tripHistory,
                        onBack = { navController.popBackStack() },
                        onRebook = { svc, dest -> navController.navigate(Routes.booking(svc, dest)) },
                        onOpenGoBareng = { navController.navigate(Routes.GOBARENG) },
                        onOpenHelpCenter = { navController.navigate(Routes.HELP) },
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        items = notifications,
                        onBack = { navController.popBackStack() },
                        onMarkRead = { id -> repository.markNotificationRead(id) },
                        onMarkAllRead = { repository.markAllNotificationsRead() },
                        onNavigateRoute = { target ->
                            when (target) {
                                Routes.GOGREEN, Routes.PROFILE, Routes.COMMUTE, Routes.HOME -> {
                                    navController.navigate(target) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                else -> navController.navigate(target)
                            }
                        },
                    )
                }

                composable(Routes.GOPAY) {
                    GoPayWalletScreen(
                        repository = repository,
                        wallet = goPayWallet,
                        goPayPinEnabled = goPayPinEnabled,
                        isDefaultPin = isDefaultGoPayPin,
                        onBack = { navController.popBackStack() },
                        onOpenQrisPay = { navController.navigate(Routes.QRIS_PAY) },
                        onBookRide = { navController.navigate(Routes.booking(ServiceType.GORIDE)) },
                    )
                }

                composable(Routes.QRIS_PAY) {
                    QrisPayScreen(
                        repository = repository,
                        wallet = goPayWallet,
                        goPayPinEnabled = goPayPinEnabled,
                        isDefaultPin = isDefaultGoPayPin,
                        onBack = { navController.popBackStack() },
                        onOpenGoPayTopUp = { navController.navigate(Routes.GOPAY) },
                    )
                }

                composable(Routes.PROMO_HUB) {
                    PromoHubScreen(
                        ecoRedemptions = ecoRedemptions,
                        onBack = { navController.popBackStack() },
                        onUsePromo = { voucher ->
                            val targetService = if (voucher.evOnly) ServiceType.GOGREEN_EV else ServiceType.GOCAR
                            navController.navigate(Routes.booking(targetService, promoCode = voucher.code))
                        },
                        onOpenGoGreen = {
                            navController.navigate(Routes.GOGREEN) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(Routes.HELP) {
                    HelpCenterScreen(
                        repository = repository,
                        tickets = supportTickets,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Routes.TRIP_SUMMARY) {
                    TripSummaryScreen(
                        repository = repository,
                        summary = lastSummary,
                        commuteSub = commuteSub,
                        goPayBalance = goPayWallet.balance,
                        tripExtras = lastSummary?.let { tripExtrasById[it.trip.tripId] },
                        onOpenGoPay = { navController.navigate(Routes.GOPAY) },
                        onOpenGoGreen = {
                            navController.navigate(Routes.GOGREEN) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onBackHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        },
                    )
                }

                composable(
                    route = Routes.GUARDIAN,
                    arguments = listOf(navArgument("shareToken") { type = NavType.StringType }),
                ) { entry ->
                    val token = entry.arguments?.getString("shareToken").orEmpty()
                    LiveGuardianScreen(
                        repository = repository,
                        shareToken = token,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(if (authState.isAuthenticated) Routes.HOME else Routes.LOGIN)
                            }
                        },
                    )
                }

                composable(Routes.OFFLINE) {
                    OfflineModeScreen(
                        repository = repository,
                        signalState = signalState,
                        queueItems = offlineOrders,
                        onBack = { navController.popBackStack() },
                        onRequireLoginForSync = { navController.navigate(Routes.LOGIN) },
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        repository = repository,
                        authState = authState,
                        signalState = signalState,
                        contacts = emergencyContacts,
                        savedPlaces = savedPlaces,
                        userProfilePrefs = userProfilePrefs,
                        favoriteDriverIds = favoriteDriverIds,
                        nightSafetyMode = nightSafetyMode,
                        themeMode = themeMode,
                        completedTripsCount = tripHistory.size,
                        supportTicketCount = supportTickets.size,
                        ecoVoucherCount = ecoRedemptions.size,
                        onSelectThemeMode = { mode -> repository.setThemeMode(mode) },
                        onToggleNightSafetyMode = { enabled -> repository.setNightSafetyMode(enabled) },
                        onOpenPromoHub = { navController.navigate(Routes.PROMO_HUB) },
                        onOpenActivity = { navController.navigate(Routes.ACTIVITY) },
                        onOpenHelpCenter = { navController.navigate(Routes.HELP) },
                        onReplayOnboarding = { navController.navigate(Routes.ONBOARDING) },
                        onSimulateNetwork = { q -> repository.setSimulatedNetwork(q) },
                        onOpenOfflineMode = { navController.navigate(Routes.OFFLINE) },
                        onSignedOut = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                    )
                }
            }
            }
        }
    }
}
