package cl.topingames.topinmuscle

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.topingames.topinmuscle.presentation.navigation.TopinMuscleNavHost
import cl.topingames.topinmuscle.presentation.ui.theme.TopinMuscleTheme
import cl.topingames.topinmuscle.tabata.TabataPhase
import cl.topingames.topinmuscle.tabata.TabataState
import cl.topingames.topinmuscle.tabata.TabataStateHolder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var tabata: TabataStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TopinMuscleTheme {
                val inPip by tabata.inPip.collectAsStateWithLifecycle()
                val state by tabata.state.collectAsStateWithLifecycle()
                if (inPip) PipTimer(state) else TopinMuscleNavHost()
            }
        }
    }

    /** Al salir con el Tabata corriendo, la cuenta queda en una ventana pequeña flotante. */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (tabata.state.value.running && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                enterPictureInPictureMode(
                    PictureInPictureParams.Builder().setAspectRatio(Rational(1, 1)).build()
                )
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        tabata.setInPip(isInPictureInPictureMode)
    }
}

@androidx.compose.runtime.Composable
private fun PipTimer(s: TabataState) {
    val bg = when (s.phase) {
        TabataPhase.WORK -> Color(0xFF2E7D32)
        TabataPhase.REST -> Color(0xFF1565C0)
        TabataPhase.READY -> Color(0xFFEF6C00)
        TabataPhase.IDLE -> Color(0xFF263238)
    }
    val label = when (s.phase) {
        TabataPhase.WORK -> "TRABAJA"
        TabataPhase.REST -> "DESCANSA"
        TabataPhase.READY -> "PREPÁRATE"
        TabataPhase.IDLE -> "Tabata"
    }
    Box(Modifier.fillMaxSize().background(bg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(4.dp)) {
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("${s.remaining}", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Black)
            if (s.totalSets > 0) {
                Text(
                    "${(s.setIndex + 1).coerceAtMost(s.totalSets)}/${s.totalSets}",
                    color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center,
                )
            }
        }
    }
}
