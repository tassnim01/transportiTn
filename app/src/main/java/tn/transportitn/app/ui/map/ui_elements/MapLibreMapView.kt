package tn.transportitn.app.ui.map.ui_elements

import android.annotation.SuppressLint
import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import tn.transportitn.app.common.Constants
import tn.transportitn.app.domain.models.Station
import tn.transportitn.app.domain.models.TransportType
import kotlin.math.max
import tn.transportitn.app.ui.theme.color
private const val STATION_FOCUS_ZOOM = 15.0


/**
 * Identifiants de la source et de la couche des stations.
 */
internal object StationLayer {
    const val SOURCE_ID = "stations-source"
    const val LAYER_ID = "stations-layer"
    const val PROPERTY_ID = "id"
    const val PROPERTY_TYPE = "type"

}

/**
 * Pilote la carte depuis l'extérieur du composable (boutons de zoom, localisation, stations).
 * La carte réelle n'est disponible qu'une fois le MapView prêt : avant, les actions sont ignorées,
 * sauf [setStations] qui mémorise la liste et l'applique dès que le style est chargé.
 */
@Stable
class MapViewState {
    private var map: MapLibreMap? = null
    private var isLocationActivated = false

    private var stations: List<Station> = emptyList()
    private var stationsSource: GeoJsonSource? = null
    private var bottomOverlayPx = 0
    private var baseLogoBottomMargin = 0
    private var baseAttributionBottomMargin = 0

    internal fun attach(map: MapLibreMap) {
        this.map = map
        baseLogoBottomMargin = map.uiSettings.logoMarginBottom
        baseAttributionBottomMargin = map.uiSettings.attributionMarginBottom
        applyBottomOverlay()
    }

    internal fun detach() {
        map = null
        stationsSource = null
        isLocationActivated = false
        styleLoaded = false
    }

    /** Anime la caméra vers une station, sans dézoomer si on est déjà plus près. */
    private var styleLoaded = false
    private var pendingFocus: FocusTarget? = null

    private data class FocusTarget(
        val latitude: Double,
        val longitude: Double,
        val minZoom: Double
    )

    /**
     * Anime la caméra vers un point, sans dézoomer si on est déjà plus près que [minZoom].
     * Si la carte n'est pas encore prête, la demande est appliquée dès que le style est chargé.
     */
    fun focusOn(latitude: Double, longitude: Double, minZoom: Double = STATION_FOCUS_ZOOM) {
        val target = FocusTarget(latitude, longitude, minZoom)
        if (map == null || !styleLoaded) {
            pendingFocus = target
            return
        }
        animateTo(target)
    }

    private fun animateTo(target: FocusTarget) {
        val map = map ?: return
        val zoom = max(map.cameraPosition.zoom, target.minZoom)
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(target.latitude, target.longitude), zoom)
        )
    }
    fun setBottomOverlay(px: Int) {
        bottomOverlayPx = px
        applyBottomOverlay()
    }

    private fun applyBottomOverlay() {
        val ui = map?.uiSettings ?: return
        ui.setLogoMargins(
            ui.logoMarginLeft, ui.logoMarginTop, ui.logoMarginRight,
            baseLogoBottomMargin + bottomOverlayPx
        )
        ui.setAttributionMargins(
            ui.attributionMarginLeft, ui.attributionMarginTop, ui.attributionMarginRight,
            baseAttributionBottomMargin + bottomOverlayPx
        )
    }

    /** Appelé quand le style de la carte est chargé : crée la source et la couche des stations. */
    internal fun onStyleLoaded(style: Style) {
        if (map == null) return
        val source = GeoJsonSource(StationLayer.SOURCE_ID, stations.toFeatureCollection())
        style.addSource(source)
        style.addLayer(buildStationsLayer())
        stationsSource = source
        styleLoaded = true
        pendingFocus?.let { target ->
            animateTo(target)
            pendingFocus = null
        }
    }

    /** Met à jour les stations affichées (immédiatement si le style est prêt, sinon plus tard). */
    fun setStations(newStations: List<Station>) {
        stations = newStations
        stationsSource?.setGeoJson(newStations.toFeatureCollection())
    }

    fun zoomIn() {
        map?.animateCamera(CameraUpdateFactory.zoomIn())
    }

    fun zoomOut() {
        map?.animateCamera(CameraUpdateFactory.zoomOut())
    }

    /**
     * Affiche la position de l'utilisateur (point bleu) et centre la caméra dessus.
     * À appeler UNIQUEMENT une fois la permission de localisation accordée
     * (la vérification est faite dans MapScreen, après le clic sur le bouton).
     */
    @SuppressLint("MissingPermission")
    fun showUserLocation(context: Context) {
        val map = map ?: return
        val style = map.style ?: return
        val locationComponent = map.locationComponent

        if (!isLocationActivated) {
            locationComponent.activateLocationComponent(
                LocationComponentActivationOptions
                    .builder(context.applicationContext, style)
                    .useDefaultLocationEngine(true)
                    .build()
            )
            isLocationActivated = true
        }

        locationComponent.isLocationComponentEnabled = true
        locationComponent.renderMode = RenderMode.NORMAL
        locationComponent.setCameraMode(
            CameraMode.TRACKING,
            750L,
            Constants.USER_LOCATION_ZOOM,
            null,
            null,
            null
        )
    }
}

@Composable
fun rememberMapViewState(): MapViewState = remember { MapViewState() }

/**
 * Carte MapLibre (style OpenFreeMap) intégrée à Compose via AndroidView.
 *
 * Cycle de vie : le MapView reçoit onCreate, onStart, onResume, onPause, onStop et onDestroy
 * depuis le cycle de vie de l'écran, ainsi que onLowMemory. Si le composable quitte la
 * composition avant la fin de l'activité, le MapView est arrêté et détruit proprement.
 */
@Composable
fun MapLibreMapView(
    state: MapViewState,
    modifier: Modifier = Modifier,
    stations: List<Station> = emptyList(),
    onStationClick: (String) -> Unit = {},
    onMapLoadError: () -> Unit = {},
    interactive: Boolean = true,

) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnMapLoadError by rememberUpdatedState(onMapLoadError)
    val currentOnStationClick by rememberUpdatedState(onStationClick)

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }

    DisposableEffect(mapView, lifecycle, state) {
        val binder = MapLifecycleBinder(mapView)
        lifecycle.addObserver(binder)

        mapView.addOnDidFailLoadingMapListener(object : MapView.OnDidFailLoadingMapListener {
            override fun onDidFailLoadingMap(errorMessage: String) {
                currentOnMapLoadError()
            }
        })

        mapView.getMapAsync { map ->
            state.attach(map)
            configureMap(map, state) { stationId -> currentOnStationClick(stationId) }
            if (!interactive) {
                map.uiSettings.setAllGesturesEnabled(false)
            }
        }

        onDispose {
            lifecycle.removeObserver(binder)
            binder.release()
            state.detach()
        }
    }

    DisposableEffect(context, mapView) {
        val callbacks = object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            override fun onLowMemory() {
                mapView.onLowMemory()
            }
        }
        context.registerComponentCallbacks(callbacks)
        onDispose { context.unregisterComponentCallbacks(callbacks) }
    }

    // Envoie les stations à la carte à chaque changement de liste
    LaunchedEffect(stations, state) {
        state.setStations(stations)
    }

    AndroidView(factory = { mapView }, modifier = modifier)

}

/** Réglages de base : position initiale sur l'ensemble de la Tunisie, limites de zoom, gestes, style Liberty. */
private fun configureMap(map: MapLibreMap, state: MapViewState, onStationClick: (String) -> Unit) {
    map.setMinZoomPreference(Constants.MAP_MIN_ZOOM)
    map.setMaxZoomPreference(Constants.MAP_MAX_ZOOM)

    map.uiSettings.isCompassEnabled = false
    map.uiSettings.isRotateGesturesEnabled = false
    map.uiSettings.isTiltGesturesEnabled = false
    // L'attribution OpenFreeMap / OpenStreetMap doit rester visible
    map.uiSettings.isAttributionEnabled = true
    map.uiSettings.isLogoEnabled = true

    map.moveCamera(
        CameraUpdateFactory.newCameraPosition(
            CameraPosition.Builder()
                .target(LatLng(Constants.TUNISIA_CENTER_LATITUDE, Constants.TUNISIA_CENTER_LONGITUDE))
                .zoom(Constants.MAP_INITIAL_ZOOM)
                .build()
        )
    )

    map.setStyle(Constants.MAP_STYLE_URL) { style ->
        state.onStyleLoaded(style)
    }

    map.addOnMapClickListener { point ->
        // Zone de tolérance autour du doigt, car les points sont petits à faible zoom
        val screen = map.projection.toScreenLocation(point)
        val touchArea = RectF(screen.x - 24f, screen.y - 24f, screen.x + 24f, screen.y + 24f)
        val nearest = map.queryRenderedFeatures(touchArea, StationLayer.LAYER_ID)
            .minByOrNull { feature ->
                val p = feature.geometry() as? Point
                if (p == null) Double.MAX_VALUE
                else LatLng(p.latitude(), p.longitude()).distanceTo(point)
            }
        val stationId = nearest?.getStringProperty(StationLayer.PROPERTY_ID)
        if (!stationId.isNullOrEmpty()) {
            onStationClick(stationId)
            true
        } else {
            false
        }
    }
}

/** Convertit les stations en points GeoJSON, avec leurs propriétés lues au clic. */
private fun List<Station>.toFeatureCollection(): FeatureCollection {
    val features = map { station ->
        Feature.fromGeometry(Point.fromLngLat(station.longitude, station.latitude)).apply {
            addStringProperty(StationLayer.PROPERTY_ID, station.id)
            addStringProperty(StationLayer.PROPERTY_TYPE, station.type.name)
            addStringProperty("name", station.name)
            addStringProperty("line", station.line ?: "")
        }
    }
    return FeatureCollection.fromFeatures(features)
}

/**
 * Couche de points : la couleur dépend de la propriété "type" (BUS, TRAIN, METRO)
 * et le rayon grandit avec le zoom.
 */
private fun buildStationsLayer(): CircleLayer {
    val layer = CircleLayer(StationLayer.LAYER_ID, StationLayer.SOURCE_ID)
    layer.setProperties(
        PropertyFactory.circleRadius(
            Expression.interpolate(
                Expression.linear(),
                Expression.zoom(),
                Expression.stop(5, 1.5f),
                Expression.stop(11, 4f),
                Expression.stop(15, 8f)
            )
        ),
        PropertyFactory.circleColor(
            Expression.match(
                Expression.get(StationLayer.PROPERTY_TYPE),
                Expression.literal(TransportType.BUS.name),
                Expression.color(TransportType.BUS.color.toArgb()),
                Expression.literal(TransportType.TRAIN.name),
                Expression.color(TransportType.TRAIN.color.toArgb()),
                Expression.literal(TransportType.METRO.name),
                Expression.color(TransportType.METRO.color.toArgb()),
                Expression.color(Color.Gray.toArgb())
            )
        ),
        PropertyFactory.circleStrokeColor(Color.White.toArgb()),
        PropertyFactory.circleStrokeWidth(1f)
    )
    return layer
}

/**
 * Relie le cycle de vie Android au MapView et mémorise l'état pour éviter
 * tout double appel (par exemple onDestroy appelé deux fois).
 */
private class MapLifecycleBinder(private val mapView: MapView) : LifecycleEventObserver {
    private var isStarted = false
    private var isResumed = false
    private var isDestroyed = false

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
            Lifecycle.Event.ON_START -> {
                mapView.onStart()
                isStarted = true
            }
            Lifecycle.Event.ON_RESUME -> {
                mapView.onResume()
                isResumed = true
            }
            Lifecycle.Event.ON_PAUSE -> {
                mapView.onPause()
                isResumed = false
            }
            Lifecycle.Event.ON_STOP -> {
                mapView.onStop()
                isStarted = false
            }
            Lifecycle.Event.ON_DESTROY -> destroy()
            else -> Unit
        }
    }

    /** Appelé quand le composable quitte la composition alors que l'activité vit encore. */
    fun release() {
        if (isResumed) {
            mapView.onPause()
            isResumed = false
        }
        if (isStarted) {
            mapView.onStop()
            isStarted = false
        }
        destroy()
    }

    private fun destroy() {
        if (!isDestroyed) {
            isDestroyed = true
            mapView.onDestroy()
        }
    }
}
