package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CharacterSheet
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry

@Database(
    entities = [
        CharacterSheet::class,
        HomebrewEntry::class,
        Campaign::class,
        CampaignMessage::class,
        Encounter::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DndConverters::class)
abstract class LoreforgeDatabase : RoomDatabase() {
    abstract fun loreforgeDao(): LoreforgeDao

    companion object {
        @Volatile
        private var INSTANCE: LoreforgeDatabase? = null

        fun getInstance(context: Context): LoreforgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LoreforgeDatabase::class.java,
                    "loreforge_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
