package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CompletedLearnSectionEntity::class,
        ExerciseProgressEntity::class,
        VocabMasteryEntity::class,
        MockExamResultEntity::class,
        ArenaScoreEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DeutschDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: DeutschDatabase? = null

        fun getInstance(context: Context): DeutschDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeutschDatabase::class.java,
                    "deutsch_a1_progress.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
