package com.tnut.dangkygcn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.tnut.dangkygcn.ui.navigation.AppNavigation
import com.tnut.dangkygcn.ui.theme.DangKyGcnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContent {
            DangKyGcnTheme {
                AppNavigation()
            }
        }
    }
}
