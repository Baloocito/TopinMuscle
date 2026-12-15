package cl.topingames.topinmuscle.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import cl.topingames.topinmuscle.domain.model.UserProfile
import cl.topingames.topinmuscle.domain.model.WorkoutGoal
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.profileDataStore by preferencesDataStore(name = "profile")

@Singleton
class ProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val WEIGHT = floatPreferencesKey("weight_kg")
        val HEIGHT = intPreferencesKey("height_cm")
        val GOAL = stringPreferencesKey("goal")
        val TABATA = booleanPreferencesKey("tabata_enabled")
    }

    val profile: Flow<UserProfile> = context.profileDataStore.data.map { p ->
        UserProfile(
            name = p[Keys.NAME] ?: "",
            weightKg = p[Keys.WEIGHT],
            heightCm = p[Keys.HEIGHT],
            goal = p[Keys.GOAL]
                ?.let { runCatching { WorkoutGoal.valueOf(it) }.getOrNull() }
                ?: WorkoutGoal.HYPERTROPHY,
        )
    }

    val tabataEnabled: Flow<Boolean> = context.profileDataStore.data.map { it[Keys.TABATA] ?: false }

    suspend fun setTabataEnabled(enabled: Boolean) {
        context.profileDataStore.edit { it[Keys.TABATA] = enabled }
    }

    suspend fun save(profile: UserProfile) {
        context.profileDataStore.edit { p ->
            p[Keys.NAME] = profile.name
            p[Keys.GOAL] = profile.goal.name
            if (profile.weightKg != null) p[Keys.WEIGHT] = profile.weightKg else p.remove(Keys.WEIGHT)
            if (profile.heightCm != null) p[Keys.HEIGHT] = profile.heightCm else p.remove(Keys.HEIGHT)
        }
    }
}
