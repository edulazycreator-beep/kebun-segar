package com.edulazycreator.kebunsegar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.edulazycreator.kebunsegar.ui.AppTheme
import com.edulazycreator.kebunsegar.ui.KebunApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                KebunApp()
            }
        }
    }
}
