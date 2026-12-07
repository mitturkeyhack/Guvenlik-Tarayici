package com.erkamyazilim.guvenliktarayici

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.erkamyazilim.guvenliktarayici.ui.GuvenlikTarayiciRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuvenlikTarayiciRoot(application as GuvenlikTarayiciApp)
        }
    }
}
