package cl.topingames.topinmuscle.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.topingames.topinmuscle.data.db.TopinMuscleDatabase
import cl.topingames.topinmuscle.data.db.dao.RoutineDao
import cl.topingames.topinmuscle.data.db.dao.WorkoutSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// El catálogo de ejercicios cambió de ids: las rutinas guardadas antes ya no son válidas.
// El historial de entrenos se conserva.
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DELETE FROM routines")
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TopinMuscleDatabase =
        Room.databaseBuilder(
            context,
            TopinMuscleDatabase::class.java,
            TopinMuscleDatabase.DATABASE_NAME,
        )
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideRoutineDao(db: TopinMuscleDatabase): RoutineDao = db.routineDao()

    @Provides
    fun provideWorkoutSessionDao(db: TopinMuscleDatabase): WorkoutSessionDao = db.workoutSessionDao()
}
