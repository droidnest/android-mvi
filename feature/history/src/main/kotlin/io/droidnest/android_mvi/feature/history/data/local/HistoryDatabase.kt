package io.droidnest.android_mvi.feature.history.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity

/** Owned by the history feature so no other module depends on its tables. */
@Database(
    entities = [ViewedProductEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        const val NAME = "history.db"
    }
}
