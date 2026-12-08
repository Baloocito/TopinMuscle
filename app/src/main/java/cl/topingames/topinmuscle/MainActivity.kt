package cl.topingames.topinmuscle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import cl.topingames.topinmuscle.presentation.navigation.TopinMuscleNavHost
import cl.topingames.topinmuscle.presentation.ui.theme.TopinMuscleTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TopinMuscleTheme {
                TopinMuscleNavHost()
            }
        }
    }
}
