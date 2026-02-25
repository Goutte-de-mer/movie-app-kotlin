package com.hb.watchlist.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hb.watchlist.data.db.dao.FilmDao
import com.hb.watchlist.data.db.dao.ListeDao
import com.hb.watchlist.data.db.dao.ListeFilmDao
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.data.db.entities.ListeEntity
import com.hb.watchlist.data.db.entities.ListeFilmEntity

/**
 * Base de données SQLite via Room.
 * Singleton pour une seule instance sur toute l'app (évite les conflits de connexion).
 */
@Database(
    entities = [
        FilmEntity::class,
        ListeEntity::class,
        ListeFilmEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun filmDao(): FilmDao
    abstract fun listeDao(): ListeDao
    abstract fun listeFilmDao(): ListeFilmDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE films ADD COLUMN dateModification INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE films ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("UPDATE films SET dateModification = dateAjout WHERE dateModification = 0")
                db.execSQL("ALTER TABLE listes ADD COLUMN dateModification INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE listes ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("UPDATE listes SET dateModification = dateCreation WHERE dateModification = 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "watchlist.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
