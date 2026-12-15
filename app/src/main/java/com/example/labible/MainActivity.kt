package com.example.labible

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labible.ui.AppNavigation
import com.example.labible.ui.theme.LaBibleTheme
import com.example.labible.viewmodel.BibleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: BibleViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            LaBibleTheme(darkTheme = settings.darkTheme) {
                AppNavigation(vm)
            }
        }
    }
}
