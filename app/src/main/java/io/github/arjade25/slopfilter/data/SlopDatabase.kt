package io.github.arjade25.slopfilter.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BlockedCreator::class, KeywordRule::class], version = 1, exportSchema = true)
abstract class SlopDatabase : RoomDatabase() {
    abstract fun rulesDao(): RulesDao

    companion object {
        fun create(context: Context): SlopDatabase =
            Room.databaseBuilder(context, SlopDatabase::class.java, "slopfilter.db").build()
    }
}
