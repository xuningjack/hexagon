package com.example.android_hexagon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.android_hexagon.ui.HexagonScreen
import com.example.android_hexagon.ui.theme.HexagonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HexagonTheme {
                HexagonScreen()
            }
        }
    }
}
