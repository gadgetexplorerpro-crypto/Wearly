package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.WardrobeCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ClothingItem::class,
        Outfit::class,
        OutfitItem::class,
        OutfitSchedule::class,
        WearHistory::class,
        WishlistItem::class,
        Collection::class,
        CollectionItem::class,
        Trip::class,
        PackingItem::class,
        UserProfile::class,
        Reminder::class,
        AppPreferences::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WearlyDatabase : RoomDatabase() {

    abstract fun wearlyDao(): WearlyDao

    companion object {
        @Volatile
        private var INSTANCE: WearlyDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Forward-compatible migration hook for future schema updates
            }
        }

        fun getInstance(context: Context): WearlyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WearlyDatabase::class.java,
                    "wearly_offline_wardrobe.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { seedDefaultsOnce(it) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                ensureCoreRowsExist(instance)
                instance
            }
        }

        private suspend fun seedDefaultsOnce(db: WearlyDatabase) {
            val dao = db.wearlyDao()
            if (dao.getUserProfileOnce() == null) {
                dao.upsertUserProfile(UserProfile())
            }
            if (dao.getAppPreferencesOnce() == null) {
                dao.upsertAppPreferences(AppPreferences())
            }
            if (dao.getAllCollectionsOnce().isEmpty()) {
                WardrobeCatalog.defaultCollections.forEach { (name, desc, season) ->
                    dao.insertCollection(
                        Collection(
                            name = name,
                            description = desc,
                            seasonTag = season
                        )
                    )
                }
            }
        }

        private fun ensureCoreRowsExist(db: WearlyDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = db.wearlyDao()
                if (dao.getUserProfileOnce() == null) {
                    dao.upsertUserProfile(UserProfile())
                }
                if (dao.getAppPreferencesOnce() == null) {
                    dao.upsertAppPreferences(AppPreferences())
                }
            }
        }
    }
}
