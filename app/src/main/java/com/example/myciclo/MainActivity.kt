package com.example.myciclo

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.myciclo.navigation.AppNavigation
import com.example.myciclo.ui.theme.MyCicloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Privacidad visual: bloquea capturas de pantalla y oculta la app en recientes
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        setContent {
            MyCicloTheme {
                MyCicloApp()
            }
        }
    }
}

@Composable
fun MyCicloApp() {
    val navController = rememberNavController()
    AppNavigation(navController)
}
