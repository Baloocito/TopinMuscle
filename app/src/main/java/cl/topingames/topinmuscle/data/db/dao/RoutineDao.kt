package cl.topingames.topinmuscle.data.db.dao

import androidx.room.*
import cl.topingames.topinmuscle.data.db.entities.RoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines ORDER BY lastUsedAt DESC, createdAt DESC")
    fun getAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: String): RoutineEntity?

    @Query("SELECT * FROM routines WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getCustomRoutines(): Flow<List<RoutineEntity>>

    @Upsert
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Upsert
    suspend fun upsertRoutines(routines: List<RoutineEntity>)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    @Query("UPDATE routines SET lastUsedAt = :timestamp, usageCount = usageCount + 1 WHERE id = :id")
    suspend fun markAsUsed(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM routines")
    suspend fun getCount(): Int
}
