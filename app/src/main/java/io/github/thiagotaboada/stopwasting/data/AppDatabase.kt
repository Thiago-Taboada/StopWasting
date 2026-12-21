package io.github.thiagotaboada.stopwasting.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Foreground time of one app on one local day (epoch day). */
@Entity(tableName = "daily_usage", primaryKeys = ["day", "packageName"])
data class DailyUsageEntity(val day: Long, val packageName: String, val foregroundMs: Long)

/** Something the app did or saw: a blocked attempt, an unlock, an emergency use. */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val packageName: String?,
    val wallMs: Long,
    val day: Long,
)

@Dao
interface StatsDao {
    @Query("SELECT * FROM daily_usage WHERE day >= :fromDay")
    fun usageSince(fromDay: Long): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usage WHERE day >= :fromDay")
    suspend fun usageSinceOnce(fromDay: Long): List<DailyUsageEntity>

    @Upsert
    suspend fun upsertUsage(rows: List<DailyUsageEntity>)

    @Query("SELECT * FROM events WHERE day >= :fromDay")
    fun eventsSince(fromDay: Long): Flow<List<EventEntity>>

    @Insert
    suspend fun insertEvent(event: EventEntity)
}

@Database(entities = [DailyUsageEntity::class, EventEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stats(): StatsDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "stopwasting.db")
                .build()
                .also { instance = it }
        }
    }
}
