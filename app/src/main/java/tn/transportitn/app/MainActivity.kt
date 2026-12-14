package tn.transportitn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import tn.transportitn.app.ui.SELECTED_STATION_KEY
import tn.transportitn.app.ui.Screen
import tn.transportitn.app.ui.BottomBarItem
import tn.transportitn.app.ui.bottomBarItems
import androidx.compose.material.icons.Icons
import tn.transportitn.app.ui.map.ui_elements.MapScreen
import tn.transportitn.app.ui.station_list.state_holder.StationListViewModel
import tn.transportitn.app.ui.station_list.ui_elements.StationListScreen
import tn.transportitn.app.ui.theme.TransportiTNTheme
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import tn.transportitn.app.common.LocaleHelper
import tn.transportitn.app.ui.favorites.ui_elements.FavoritesScreen
import tn.transportitn.app.ui.settings.state_holder.AccountViewModel
import tn.transportitn.app.ui.settings.state_holder.SettingsViewModel
import tn.transportitn.app.ui.settings.ui_elements.SettingsScreen
import tn.transportitn.app.ui.onboarding.state_holder.OnboardingViewModel
import tn.transportitn.app.ui.onboarding.ui_elements.OnboardingScreen
import tn.transportitn.app.ui.splash.state_holder.SplashViewModel
import tn.transportitn.app.ui.splash.ui_elements.SplashScreen
import tn.transportitn.app.ui.journey.ui_elements.JourneyScreen
import tn.transportitn.app.ui.reservation.ui_elements.ReservationFormScreen
import tn.transportitn.app.ui.reservation.ui_elements.ReservationsScreen
import tn.transportitn.app.ui.ticket.state_holder.TicketsViewModel
import tn.transportitn.app.ui.ticket.ui_elements.TicketGeneratedScreen
import tn.transportitn.app.ui.ticket.ui_elements.TicketsScreen
import tn.transportitn.app.ui.ticket.ui_elements.TicketDetailsScreen
import tn.transportitn.app.ui.ticket_scanner.state_holder.ResponsibleViewModel
import tn.transportitn.app.ui.ticket_scanner.ui_elements.ResponsibleHomeScreen
import tn.transportitn.app.ui.ticket_scanner.ui_elements.QrScannerScreen
import tn.transportitn.app.ui.ticket_scanner.ui_elements.ScanResultScreen
import tn.transportitn.app.domain.models.NewTicket
import tn.transportitn.app.domain.models.TicketResult
import tn.transportitn.app.domain.models.Ticket
import tn.transportitn.app.domain.models.TransportType
import tn.transportitn.app.domain.models.PaymentStatus
import tn.transportitn.app.domain.models.TicketStatus
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import tn.transportitn.app.ui.home.ui_elements.HomeScreen
import tn.transportitn.app.ui.TransportiBottomBar
import tn.transportitn.app.ui.auth.ui_elements.LoginScreen
import tn.transportitn.app.ui.auth.ui_elements.RegisterScreen
import tn.transportitn.app.common.Constants

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TransportiTNTheme {
                TransportiApp()
            }
        }
    }
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }
}

@Composable
private fun TransportiApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val accountViewModel: AccountViewModel = hiltViewModel()
    val user by accountViewModel.user.collectAsStateWithLifecycle()
    val isResponsible = user?.isResponsible == true

    LaunchedEffect(isResponsible, currentRoute) {
        if (isResponsible && currentRoute == Screen.Home.route) {
            navController.navigate(Screen.ResponsibleHome.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
        }
    }

    val currentBottomBarItems = remember(isResponsible) {
        if (isResponsible) {
            listOf(
                BottomBarItem(Screen.ResponsibleHome, R.string.responsible_space_title, Icons.Default.QrCodeScanner),
                BottomBarItem(Screen.Profile, R.string.nav_profile, Icons.Default.Person)
            )
        } else {
            bottomBarItems
        }
    }

    val showBottomBar = currentBottomBarItems.any { it.screen.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // Chaque écran gère lui-même la barre d'état (la carte dessine derrière)
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                TransportiBottomBar(
                    items = currentBottomBarItems,
                    isSelected = { item -> currentRoute == item.screen.route },
                    onItemClick = { item -> navController.navigateToTab(item.screen) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                val viewModel: SplashViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                SplashScreen(
                    state = state,
                    onFinished = { onboardingCompleted ->
                        val next = if (onboardingCompleted) {
                            Screen.Home.route
                        } else {
                            Screen.Onboarding.route
                        }
                        navController.navigate(next) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Onboarding.route) {
                val viewModel: OnboardingViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                OnboardingScreen(
                    state = state,
                    onFinishClick = viewModel::onFinish,
                    onFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onSearchClick = { navController.navigate(Screen.StationSearch.route) },
                    onTransportClick = { type ->
                        navController.navigate(Screen.Map.createRoute(type = type))
                    },
                    onSeeAllTransportClick = { navController.navigate(Screen.Map.route) },
                    onCityClick = { city ->
                        navController.navigate(Screen.Map.createRoute(latitude = city.latitude, longitude = city.longitude))
                    },
                    onOpenMapClick = { navController.navigate(Screen.Map.route) },
                    onJourneyClick = { navController.navigateToTab(Screen.Journey) }
                )
            }

            composable(Screen.Map.route) { entry ->
                // Station choisie dans la recherche, renvoyée à la carte
                val selectedId by entry.savedStateHandle
                    .getStateFlow<String?>(SELECTED_STATION_KEY, null)
                    .collectAsStateWithLifecycle()

                val latArg = entry.arguments?.getString(Constants.PARAM_LATITUDE)?.toDoubleOrNull()
                val lonArg = entry.arguments?.getString(Constants.PARAM_LONGITUDE)?.toDoubleOrNull()

                MapScreen(
                    onBackClick = { navController.popBackStack() },
                    selectedStationId = selectedId,
                    onSelectedStationHandled = {
                        entry.savedStateHandle[SELECTED_STATION_KEY] = null
                    },
                    onSearchClick = { navController.navigate(Screen.StationSearch.route) },
                    focusLatitude = latArg,
                    focusLongitude = lonArg
                )
            }

            composable(Screen.StationSearch.route) {
                val viewModel: StationListViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                StationListScreen(
                    uiState = state,
                    onQueryChange = viewModel::onQueryChange,
                    onStationClick = { station ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(SELECTED_STATION_KEY, station.id)
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onStationClick = { station ->
                        navController.navigateToTab(Screen.Map)
                        navController.currentBackStackEntry
                            ?.savedStateHandle?.set(SELECTED_STATION_KEY, station.id)
                    },
                    onOpenMapClick = { navController.navigateToTab(Screen.Map) }
                )
            }

            composable(Screen.Profile.route) {
                val viewModel: SettingsViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val activity = LocalContext.current.findActivity()

                // Après un changement de langue, on recrée l'écran pour recharger les textes
                LaunchedEffect(state.recreateRequired) {
                    if (state.recreateRequired) {
                        viewModel.onRecreateHandled()
                        activity?.recreate()
                    }
                }

                SettingsScreen(
                    state = state,
                    onLanguageSelected = viewModel::onLanguageSelected,
                    onLoginClick = { navController.navigate(Screen.Login.route) },
                    onRegisterClick = { navController.navigate(Screen.Register.route) },
                    onResponsibleClick = { navController.navigate(Screen.ResponsibleHome.route) }
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onBack = { navController.popBackStack() },
                    onLoggedIn = { navController.popBackStack() },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onRegistered = { navController.popBackStack() },
                    onLoginClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Screen.Reservation.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType; defaultValue = "TRAIN" },
                    navArgument("from") { type = NavType.StringType; defaultValue = "" },
                    navArgument("to") { type = NavType.StringType; defaultValue = "" }
                )
            ) {
                ReservationFormScreen(
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.navigate(Screen.Reservations.route) {
                            popUpTo(Screen.Reservation.route) { inclusive = true }
                        }
                    },
                    onLoginClick = { navController.navigate(Screen.Login.route) }
                )
            }
            composable(Screen.Reservations.route) {
                ReservationsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.TicketGenerated.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId").orEmpty()
                val viewModel: TicketsViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val ticket = state.tickets.firstOrNull { it.ticketId == ticketId } ?: Ticket(
                    ticketId = ticketId,
                    ownerUid = "guest_user",
                    ownerName = "Client Démo",
                    transportType = TransportType.TRAIN,
                    departureStationId = "dep_1",
                    departureStationName = "Tunis",
                    arrivalStationId = "arr_1",
                    arrivalStationName = "Sousse",
                    createdAt = System.currentTimeMillis(),
                    travelDate = System.currentTimeMillis(),
                    travelTime = "08:00",
                    fare = "2.5 DT",
                    paymentStatus = PaymentStatus.PENDING,
                    ticketStatus = TicketStatus.VALID,
                    verificationToken = "TTKT-" + ticketId.take(8).uppercase(),
                    isDemo = true
                )

                TicketGeneratedScreen(
                    ticket = ticket,
                    onViewTicket = {
                        navController.navigate(Screen.MyTickets.route) {
                            popUpTo(Screen.TicketGenerated.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.MyTickets.route) {
                TicketsScreen(
                    onBack = { navController.popBackStack() },
                    onTicketClick = { ticketId ->
                        navController.navigate(Screen.TicketDetails.createRoute(ticketId))
                    },
                    onBuyTicketClick = {
                        navController.navigateToTab(Screen.Journey)
                    }
                )
            }
            composable(
                route = Screen.TicketDetails.route,
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId").orEmpty()
                val viewModel: TicketsViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val ticket = state.tickets.firstOrNull { it.ticketId == ticketId }

                TicketDetailsScreen(
                    ticket = ticket,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ResponsibleHome.route) {
                ResponsibleHomeScreen(
                    onScanClick = { navController.navigate(Screen.QrScanner.route) },
                    onViewAllTicketsClick = { navController.navigate(Screen.MyTickets.route) }
                )
            }
            composable(Screen.QrScanner.route) {
                QrScannerScreen(
                    onTokenScanned = { token ->
                        navController.navigate(Screen.ScanResult.createRoute(token))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.ScanResult.route,
                arguments = listOf(navArgument("token") { type = NavType.StringType })
            ) { backStackEntry ->
                val token = backStackEntry.arguments?.getString("token").orEmpty()
                val viewModel: ResponsibleViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(token) {
                    viewModel.verifyToken(token)
                }

                ScanResultScreen(
                    ticket = state.scannedTicket,
                    error = state.error,
                    paymentConfirmed = state.paymentConfirmed,
                    boardingValidated = state.boardingValidated,
                    onConfirmPayment = viewModel::confirmPayment,
                    onScanAnother = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Journey.route) {
                val ticketsViewModel: TicketsViewModel = hiltViewModel()
                val coroutineScope = rememberCoroutineScope()
                JourneyScreen(
                    onBack = { navController.popBackStack() },
                    onShowOnMap = { station ->
                        navController.navigateToTab(Screen.Map)
                        navController.currentBackStackEntry
                            ?.savedStateHandle?.set(SELECTED_STATION_KEY, station.id)
                    },
                    onReserve = { type, from, to ->
                        navController.navigate(Screen.Reservation.createRoute(type, from, to))
                    },
                    onGetTicket = { type, departureId, departureName, arrivalId, arrivalName ->
                        coroutineScope.launch {
                            val result = ticketsViewModel.createTicket(
                                NewTicket(
                                    transportType = type,
                                    departureStationId = departureId,
                                    departureStationName = departureName,
                                    arrivalStationId = arrivalId,
                                    arrivalStationName = arrivalName,
                                    travelDate = System.currentTimeMillis(),
                                    travelTime = null,
                                    fare = null
                                )
                            )
                            if (result is TicketResult.Success) {
                                navController.navigate(Screen.TicketGenerated.createRoute(result.ticket.ticketId))
                            }
                        }
                    }
                )
            }
        }
    }
}

private fun NavController.navigateToTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Home.route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}
