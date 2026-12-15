package cl.topingames.topinmuscle.tabata

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import cl.topingames.topinmuscle.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Servicio en primer plano: mantiene viva la app mientras corre el Tabata
 * y muestra la cuenta regresiva en una notificación (también con el teléfono bloqueado).
 */
@AndroidEntryPoint
class TabataService : Service() {

    @Inject lateinit var holder: TabataStateHolder

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var started = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            holder.stopRequests.tryEmit(Unit)
            return START_NOT_STICKY
        }
        if (!started) {
            started = true
            createChannel()
            ServiceCompat.startForeground(
                this, NOTIF_ID, build(holder.state.value),
                if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0,
            )
            scope.launch {
                holder.state.collect { s ->
                    if (!s.running) {
                        ServiceCompat.stopForeground(this@TabataService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    } else {
                        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, build(s))
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Temporizador Tabata", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Cuenta regresiva del entrenamiento"
                setSound(null, null)
            }
        )
    }

    private fun build(s: TabataState): Notification {
        val title = when (s.phase) {
            TabataPhase.READY -> "¡Prepárate! · ${s.remaining} s"
            TabataPhase.WORK -> "¡TRABAJA! · ${s.remaining} s"
            TabataPhase.REST -> "DESCANSA · ${s.remaining} s"
            TabataPhase.IDLE -> "Tabata"
        }
        val body = buildString {
            append(s.exerciseName)
            if (s.totalSets > 0) append(" · serie ${(s.setIndex + 1).coerceAtMost(s.totalSets)}/${s.totalSets}")
            if (s.phase == TabataPhase.REST && s.setIndex >= s.totalSets && s.nextName != null) append(" · sigue: ${s.nextName}")
        }
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, TabataService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, "Detener", stop)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "tabata"
        private const val NOTIF_ID = 4201
        const val ACTION_STOP = "cl.topingames.topinmuscle.TABATA_STOP"

        fun start(context: Context) {
            androidx.core.content.ContextCompat.startForegroundService(context, Intent(context, TabataService::class.java))
        }
    }
}
