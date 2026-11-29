package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "campus_snapshot")
data class CampusSnapshotEntity(
    @PrimaryKey val id: Int = 1,
    val stateJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface CampusSnapshotDao {
    @Query("SELECT * FROM campus_snapshot WHERE id = 1")
    fun observeSnapshot(): Flow<CampusSnapshotEntity?>

    @Query("SELECT * FROM campus_snapshot WHERE id = 1")
    suspend fun getSnapshotOnce(): CampusSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnapshot(snapshot: CampusSnapshotEntity)

    @Query("DELETE FROM campus_snapshot")
    suspend fun clearAll()
}

@Database(entities = [CampusSnapshotEntity::class], version = 1, exportSchema = false)
abstract class CampusDatabase : RoomDatabase() {
    abstract fun snapshotDao(): CampusSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: CampusDatabase? = null

        fun getInstance(context: Context): CampusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampusDatabase::class.java,
                    "campus_pulse_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
