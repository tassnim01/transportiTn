package tn.transportitn.app.ui

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import tn.transportitn.app.R
import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.TransportType

sealed class Screen(val route: String, val entryRoute: String = route) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Journey : Screen("journey")
    data object Home : Screen("home")
    data object TransportSelection : Screen("transport_selection")

    /** Carte, avec filtre de type et centrage facultatifs : map?type=BUS&lat=…&lon=… */
    data object Map : Screen(
        route = "map?${Constants.PARAM_TRANSPORT_TYPE}={${Constants.PARAM_TRANSPORT_TYPE}}" +
                "&${Constants.PARAM_LATITUDE}={${Constants.PARAM_LATITUDE}}" +
                "&${Constants.PARAM_LONGITUDE}={${Constants.PARAM_LONGITUDE}}",
        entryRoute = "map"
    ) {
        fun createRoute(
            type: TransportType? = null,
            latitude: Double? = null,
            longitude: Double? = null
        ): String {
            val params = buildList {
                type?.let { add("${Constants.PARAM_TRANSPORT_TYPE}=${it.name}") }
                if (latitude != null && longitude != null) {
                    add("${Constants.PARAM_LATITUDE}=$latitude")
                    add("${Constants.PARAM_LONGITUDE}=$longitude")
                }
            }
            return if (params.isEmpty()) "map" else "map?" + params.joinToString("&")
        }
    }

    data object StationSearch : Screen("station_search")
    data object Favorites : Screen("favorites")
    data object Profile : Screen("profile")
    data object Login : Screen("login")
    data object Register : Screen("register")

    data object Reservation : Screen("reservation?type={type}&from={from}&to={to}") {
        fun createRoute(type: TransportType, from: String, to: String): String =
            "reservation?type=${type.name}&from=${Uri.encode(from)}&to=${Uri.encode(to)}"
    }
    data object Reservations : Screen("reservations")

    data object TicketGenerated : Screen("ticket_generated/{ticketId}") {
        fun createRoute(ticketId: String): String = "ticket_generated/$ticketId"
    }
    data object MyTickets : Screen("my_tickets")
    data object TicketDetails : Screen("ticket_details/{ticketId}") {
        fun createRoute(ticketId: String): String = "ticket_details/$ticketId"
    }
    data object ResponsibleHome : Screen("responsible_home")
    data object QrScanner : Screen("qr_scanner")
    data object ScanResult : Screen("scan_result/{token}") {
        fun createRoute(token: String): String = "scan_result/$token"
    }

}

/** Un onglet de la barre du bas. */
data class BottomBarItem(
    val screen: Screen,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

val bottomBarItems = listOf(
    BottomBarItem(Screen.Home, R.string.nav_home, Icons.Default.Home),
    BottomBarItem(Screen.MyTickets, R.string.tickets_title, Icons.Default.ConfirmationNumber),
    BottomBarItem(Screen.Favorites, R.string.nav_favorites, Icons.Default.Favorite),
    BottomBarItem(Screen.Profile, R.string.nav_profile, Icons.Default.Person)
)

/** Clé du résultat renvoyé par l'écran de recherche à la carte : l'identifiant de la station choisie. */
const val SELECTED_STATION_KEY = "selected_station_id"
