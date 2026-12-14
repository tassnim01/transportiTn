package tn.transportitn.app.common

object Constants {
    const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
    const val PREF_ONBOARDING_COMPLETED = "onboarding_completed"
    const val SPLASH_DURATION_MILLIS = 1500L
    const val MAP_MIN_ZOOM = 5.0
    const val MAP_MAX_ZOOM = 18.0
    const val MAP_INITIAL_ZOOM = 5.5
    const val USER_LOCATION_ZOOM = 14.0
    const val TUNISIA_CENTER_LATITUDE = 34.0
    const val TUNISIA_CENTER_LONGITUDE = 9.5
    const val TUNIS_LATITUDE = 36.8065
    const val TUNIS_LONGITUDE = 10.1815
    const val PARAM_TRANSPORT_TYPE = "type"
    const val PARAM_FROM_NAME = "from"
    const val PARAM_TO_NAME = "to"
    const val RESERVATION_MAX_PASSENGERS = 6
    const val MILLIS_PER_DAY = 86_400_000L
    const val PARAM_LATITUDE = "lat"
    const val PARAM_LONGITUDE = "lon"
    const val CITY_FOCUS_ZOOM = 12.0
    const val SOUSSE_LATITUDE = 35.8256
    const val SOUSSE_LONGITUDE = 10.6369
    const val SFAX_LATITUDE = 34.7406
    const val SFAX_LONGITUDE = 10.7603
    const val PREFS_SETTINGS = "transporti_settings"
    const val PREF_LANGUAGE = "language"

    // --- Comptes locaux ---
    const val PREFS_SESSION = "transporti_session"
    const val PREF_CURRENT_EMAIL = "current_email"
    const val PASSWORD_MIN_LENGTH = 8
    const val NAME_MIN_LENGTH = 2
    const val PBKDF2_ITERATIONS = 120_000

    // --- Source distante (Overpass / OpenStreetMap) ---
    const val OVERPASS_BASE_URL = "https://overpass.private.coffee/api/"
    const val OVERPASS_TIMEOUT_SECONDS = 90L
    const val STATIONS_CACHE_FILE = "stations_cache.json"
    const val STATIONS_CACHE_MAX_AGE_MILLIS = 7L * 24 * 60 * 60 * 1000

    // Seuils : un résultat distant plus petit est jugé incomplet et ignoré
    const val MIN_REMOTE_BUS = 1500
    const val MIN_REMOTE_TRAIN = 70
    const val MIN_REMOTE_METRO = 60

    // Le métro léger n'existe qu'à Tunis : on écarte tout point hors de cette zone
    const val TUNIS_METRO_MIN_LAT = 36.6
    const val TUNIS_METRO_MAX_LAT = 37.1
    const val TUNIS_METRO_MIN_LON = 9.95
    const val TUNIS_METRO_MAX_LON = 10.45

    const val OVERPASS_QUERY = """
[out:json][timeout:80];
area["ISO3166-1"="TN"][admin_level=2]->.tn;
(
  node(area.tn)["highway"="bus_stop"];
  node(area.tn)["railway"~"^(station|halt|tram_stop)${'$'}"];
);
out tags;
"""

}
