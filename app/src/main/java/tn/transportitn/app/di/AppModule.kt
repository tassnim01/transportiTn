package tn.transportitn.app.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import tn.transportitn.app.common.Constants
import tn.transportitn.app.data.data_sources.local.FavoriteStationDao
import tn.transportitn.app.data.data_sources.local.MIGRATION_1_2
import tn.transportitn.app.data.data_sources.local.MIGRATION_2_3
import tn.transportitn.app.data.data_sources.local.SettingsLocalDataSource
import tn.transportitn.app.data.data_sources.local.StationsCacheLocalDataSource
import tn.transportitn.app.data.data_sources.local.TicketLocalDataSource
import tn.transportitn.app.data.data_sources.local.TransportLocalDb
import tn.transportitn.app.data.data_sources.local.TransportLocalDataSource
import tn.transportitn.app.data.data_sources.remote.FavoritesRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.ReservationsRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.TicketsRemoteDataSource
import tn.transportitn.app.data.data_sources.remote.FirebaseAuthDataSource
import tn.transportitn.app.data.data_sources.remote.OverpassApi
import tn.transportitn.app.data.data_sources.remote.TransportRemoteDataSource
import tn.transportitn.app.data.repositories.AuthRepository
import tn.transportitn.app.data.repositories.FavoritesRepository
import tn.transportitn.app.data.repositories.FavoritesRepositoryImpl
import tn.transportitn.app.data.repositories.FavoritesSyncManager
import tn.transportitn.app.data.repositories.FirebaseAuthRepositoryImpl
import tn.transportitn.app.data.repositories.ReservationRepository
import tn.transportitn.app.data.repositories.ReservationRepositoryImpl
import tn.transportitn.app.data.repositories.TicketRepository
import tn.transportitn.app.data.repositories.TicketRepositoryImpl
import tn.transportitn.app.data.repositories.SettingsRepository
import tn.transportitn.app.data.repositories.SettingsRepositoryImpl
import tn.transportitn.app.data.repositories.StationsProvider
import tn.transportitn.app.data.repositories.TransportRepository
import tn.transportitn.app.data.repositories.TransportRepositoryImpl
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTransportLocalDataSource(
        @ApplicationContext context: Context
    ): TransportLocalDataSource = TransportLocalDataSource(context)

    @Provides
    @Singleton
    fun provideTransportRepository(
        localDataSource: TransportLocalDataSource,
        stationsProvider: StationsProvider
    ): TransportRepository = TransportRepositoryImpl(localDataSource, stationsProvider)

    @Provides
    @Singleton
    fun provideSettingsLocalDataSource(
        @ApplicationContext context: Context
    ): SettingsLocalDataSource = SettingsLocalDataSource(context)

    @Provides
    @Singleton
    fun provideSettingsRepository(
        localDataSource: SettingsLocalDataSource
    ): SettingsRepository = SettingsRepositoryImpl(localDataSource)

    @Provides
    @Singleton
    fun provideLocalDb(@ApplicationContext context: Context): TransportLocalDb =
        Room.databaseBuilder(context, TransportLocalDb::class.java, "transporti.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    @Singleton
    fun provideFavoriteStationDao(db: TransportLocalDb): FavoriteStationDao = db.favoriteStationDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuthDataSource(auth: FirebaseAuth): FirebaseAuthDataSource =
        FirebaseAuthDataSource(auth)

    @Provides
    @Singleton
    fun provideFavoritesRemoteDataSource(firestore: FirebaseFirestore): FavoritesRemoteDataSource =
        FavoritesRemoteDataSource(firestore)

    @Provides
    @Singleton
    fun provideFavoritesRepository(
        dao: FavoriteStationDao,
        remote: FavoritesRemoteDataSource,
        auth: FirebaseAuthDataSource
    ): FavoritesRepository = FavoritesRepositoryImpl(dao, remote, auth)

    @Provides
    @Singleton
    fun provideReservationsRemoteDataSource(firestore: FirebaseFirestore): ReservationsRemoteDataSource =
        ReservationsRemoteDataSource(firestore)

    @Provides
    @Singleton
    fun provideReservationRepository(
        remote: ReservationsRemoteDataSource,
        auth: FirebaseAuthDataSource
    ): ReservationRepository = ReservationRepositoryImpl(remote, auth)

    @Provides
    @Singleton
    fun provideTicketLocalDataSource(
        @ApplicationContext context: Context
    ): TicketLocalDataSource = TicketLocalDataSource(context)

    @Provides
    @Singleton
    fun provideTicketsRemoteDataSource(firestore: FirebaseFirestore): TicketsRemoteDataSource =
        TicketsRemoteDataSource(firestore)

    @Provides
    @Singleton
    fun provideTicketRepository(
        remote: TicketsRemoteDataSource,
        auth: FirebaseAuthDataSource,
        localSource: TicketLocalDataSource
    ): TicketRepository = TicketRepositoryImpl(remote, auth, localSource)

    @Provides
    @Singleton
    fun provideFavoritesSyncManager(
        auth: FirebaseAuthDataSource,
        remote: FavoritesRemoteDataSource,
        dao: FavoriteStationDao
    ): FavoritesSyncManager = FavoritesSyncManager(auth, remote, dao)

    @Provides
    @Singleton
    fun provideAuthRepository(source: FirebaseAuthDataSource): AuthRepository =
        FirebaseAuthRepositoryImpl(source)

    @Provides
    @Singleton
    fun provideOverpassApi(): OverpassApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(Constants.OVERPASS_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.OVERPASS_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(Constants.OVERPASS_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OverpassApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTransportRemoteDataSource(api: OverpassApi): TransportRemoteDataSource =
        TransportRemoteDataSource(api)

    @Provides
    @Singleton
    fun provideStationsCache(@ApplicationContext context: Context): StationsCacheLocalDataSource =
        StationsCacheLocalDataSource(context)

    @Provides
    @Singleton
    fun provideStationsProvider(
        remote: TransportRemoteDataSource,
        cache: StationsCacheLocalDataSource
    ): StationsProvider = StationsProvider(remote, cache)

}
