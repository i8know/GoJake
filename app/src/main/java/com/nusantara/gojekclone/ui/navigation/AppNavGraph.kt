package com.nusantara.gojekclone.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.nusantara.gojekclone.ui.screens.ActiveTripScreen
import com.nusantara.gojekclone.ui.screens.BookingScreen
import com.nusantara.gojekclone.ui.screens.HomeScreen
import com.nusantara.gojekclone.ui.screens.LiveGuardianScreen
import com.nusantara.gojekclone.ui.screens.LoginScreen
import com.nusantara.gojekclone.ui.screens.OfflineModeScreen
import com.nusantara.gojekclone.ui.screens.ProfileScreen
import com.nusantara.gojekclone.ui.theme.NusantaraColors

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val OFFLINE = "offline-mode"
    const val PROFILE = "profile"
    const val BOOKING = "booking/{service}"
    const val ACTIVE_TRIP = "trip"
    const val GUARDIAN = "guardian/{shareToken}"

    fun booking(serviceType: ServiceType) = "booking/${serviceType.name}"
    fun guardian(shareToken: String) = "guardian/$shareToken"

    fun isPublicRoute(route: String?): Boolean {
        if (route == null) return false
        return route == LOGIN || route == OFFLINE || route.startsWith("guardian/")
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val CORE_TABS = listOf(
    BottomTab(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomTab(Routes.OFFLINE, "Offline", Icons.Filled.SignalCellularAlt),
    BottomTab(Routes.PROFILE, "Profil", Icons.Filled.Person),
)

@Composable
fun AppNavGraph(
    repository: GoJakeRepository,
    incomingGuardianToken: String?,
    onConsumedGuardianToken: () -> Unit,
) {
    val navController = rememberNavController()
    val authState by repository.authState.collectAsState()
    val signalState by repository.signalState.collectAsState()
    val activeTrip by repository.activeTrip.collectAsState()
    val activeAlert by repository.activeAlert.collectAsState()
    val offlineOrders by repository.offlineOrders.collectAsState()
    val emergencyContacts by repository.emergencyContacts.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.OFFLINE, Routes.PROFILE)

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

    val startDestination = if (authState.isAuthenticated) Routes.HOME else Routes.LOGIN

    Scaffold(
        containerColor = NusantaraColors.Canvas,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    containerColor = NusantaraColors.Canvas,
                    tonalElevation = 0.dp,
                ) {
                    CORE_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    if (tab.route != Routes.OFFLINE && !authState.isAuthenticated) {
                                        navController.navigate(Routes.LOGIN)
                                    } else {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                    )
                                    if (selected) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .background(NusantaraColors.PrimaryAccent, CircleShape),
                                        )
                                    }
                                }
                            },
                            label = {
                                Text(text = tab.label, style = MaterialTheme.typography.labelMedium)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NusantaraColors.PrimaryFilled,
                                selectedTextColor = NusantaraColors.PrimaryFilled,
                                unselectedIconColor = NusantaraColors.TextSecondary,
                                unselectedTextColor = NusantaraColors.TextSecondary,
                                indicatorColor = NusantaraColors.PrimaryTint,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (showBottomBar) Modifier.statusBarsPadding() else Modifier),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
            ) {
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
                        activeAlert = activeAlert,
                        pendingOfflineCount = offlineOrders.count { it.syncState == SyncState.PEND },
                        onSelectService = { svc -> navController.navigate(Routes.booking(svc)) },
                        onOpenActiveTrip = { navController.navigate(Routes.ACTIVE_TRIP) },
                        onOpenOfflineMode = { navController.navigate(Routes.OFFLINE) },
                        onSimulateNetwork = { q -> repository.setSimulatedNetwork(q) },
                    )
                }

                composable(
                    route = Routes.BOOKING,
                    arguments = listOf(navArgument("service") { type = NavType.StringType }),
                ) { entry ->
                    val raw = entry.arguments?.getString("service")
                    val initialSvc = runCatching { ServiceType.valueOf(raw.orEmpty()) }
                        .getOrDefault(ServiceType.GORIDE)
                    BookingScreen(
                        repository = repository,
                        initialService = initialSvc,
                        signalState = signalState,
                        onBack = { navController.popBackStack() },
                        onTripStarted = {
                            navController.navigate(Routes.ACTIVE_TRIP) {
                                popUpTo(Routes.HOME)
                            }
                        },
                        onRedirectOfflineMode = { navController.navigate(Routes.OFFLINE) },
                    )
                }

                composable(Routes.ACTIVE_TRIP) {
                    ActiveTripScreen(
                        repository = repository,
                        activeTrip = activeTrip,
                        activeAlert = activeAlert,
                        onBack = { navController.popBackStack() },
                        onOpenGuardianPreview = { token -> navController.navigate(Routes.guardian(token)) },
                        onTripCompleted = {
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
                        onRequireLoginForSync = { navController.navigate(Routes.LOGIN) },
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        repository = repository,
                        authState = authState,
                        contacts = emergencyContacts,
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
