package com.municipal.msmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.municipal.msmp.navigation.MsmpNavHost
import com.municipal.msmp.presentation.theme.MsmpTheme

/**
 * Single-activity host for the MSMP Jetpack Compose navigation graph.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as MsmpApplication).appContainer

        setContent {
            MsmpTheme {
                MsmpNavHost(appContainer = appContainer)
            }
        }
    }
}
