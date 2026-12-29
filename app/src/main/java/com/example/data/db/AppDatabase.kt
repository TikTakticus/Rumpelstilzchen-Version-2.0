package com.example.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.data.model.SavedTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTargetDao {
    @Query("SELECT * FROM saved_targets ORDER BY addedTimestamp DESC")
    fun getAllTargets(): Flow<List<SavedTargetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: SavedTargetEntity)

    @Delete
    suspend fun deleteTarget(target: SavedTargetEntity)

    @Query("DELETE FROM saved_targets WHERE name = :name")
    suspend fun deleteByName(name: String)
}

@Database(entities = [SavedTargetEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedTargetDao(): SavedTargetDao
}
