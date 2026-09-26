package io.droidnest.android_mvi.feature.notes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity

/** Owned by the notes feature so no other module depends on its tables. */
@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class NotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val NAME = "notes.db"
    }
}
