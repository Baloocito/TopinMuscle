package cl.topingames.topinmuscle.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cl.topingames.topinmuscle.data.db.dao.RoutineDao
import cl.topingames.topinmuscle.data.db.dao.WorkoutSessionDao
import cl.topingames.topinmuscle.data.db.entities.RoutineEntity
import cl.topingames.topinmuscle.data.db.entities.WorkoutSessionEntity

@Database(
    entities = [
        RoutineEntity::class,
        WorkoutSessionEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class TopinMuscleDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun workoutSessionDao(): WorkoutSessionDao

    companion object {
        const val DATABASE_NAME = "topinmuscle.db"
    }
}
