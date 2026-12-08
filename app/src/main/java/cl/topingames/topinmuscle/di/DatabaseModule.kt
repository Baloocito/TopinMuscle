package cl.topingames.topinmuscle.di

import android.content.Context
import androidx.room.Room
import cl.topingames.topinmuscle.data.db.TopinMuscleDatabase
import cl.topingames.topinmuscle.data.db.dao.RoutineDao
import cl.topingames.topinmuscle.data.db.dao.WorkoutSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideRoutineDao(db: TopinMuscleDatabase): RoutineDao = db.routineDao()

    @Provides
    fun provideWorkoutSessionDao(db: TopinMuscleDatabase): WorkoutSessionDao = db.workoutSessionDao()
}
