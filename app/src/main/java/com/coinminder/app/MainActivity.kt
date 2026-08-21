package com.coinminder.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                TreasureMapBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                )
                Text(
                    text = "CoinMinder",
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF5C3A14),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
