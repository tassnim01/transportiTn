package tn.transportitn.app.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import tn.transportitn.app.data.data_sources.local.dto.FavoriteStationEntity
import tn.transportitn.app.data.data_sources.local.dto.UserEntity

@Database(
    entities = [FavoriteStationEntity::class, UserEntity::class],
    version = 3,
    exportSchema = false
)
abstract class TransportLocalDb : RoomDatabase() {
    abstract fun favoriteStationDao(): FavoriteStationDao
    abstract fun userDao(): UserDao
}

/** Version 1 → 2 : ajout de la table des comptes, sans toucher aux favoris existants. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `users` (" +
                "`email` TEXT NOT NULL, " +
                "`displayName` TEXT NOT NULL, " +
                "`passwordHash` TEXT NOT NULL, " +
                "`salt` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`email`))"
        )
    }
}

/** Version 2 → 3 : ajout de la colonne role aux comptes utilisateurs. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'CLIENT'")
    }
}
