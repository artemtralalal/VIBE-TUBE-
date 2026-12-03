package com.vibetube.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vibetube.app.ui.AppRoot
import com.vibetube.app.ui.AppViewModel
import com.vibetube.app.ui.theme.VibeTubeTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark by vm.darkTheme.collectAsState()
            VibeTubeTheme(darkTheme = dark) {
                AppRoot(vm)
            }
        }
    }
}
