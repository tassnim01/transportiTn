package tn.transportitn.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import tn.transportitn.app.data.repositories.FavoritesSyncManager
import tn.transportitn.app.data.repositories.StationsProvider
import javax.inject.Inject

@HiltAndroidApp
class TransportiApplication : Application() {

    @Inject lateinit var stationsProvider: StationsProvider
    @Inject lateinit var favoritesSyncManager: FavoritesSyncManager
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch { stationsProvider.refreshIfStale() }
        favoritesSyncManager.start(appScope)
    }
}
