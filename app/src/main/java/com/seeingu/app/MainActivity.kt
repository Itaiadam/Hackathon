package com.seeingu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.seeingu.app.ui.AppViewModel
import com.seeingu.app.ui.AppViewModelFactory
import com.seeingu.app.ui.navigation.AppNavigation
import com.seeingu.app.ui.theme.Bg
import com.seeingu.app.ui.theme.SeeingUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = (application as SeeingUApp).prefs
        setContent {
            SeeingUTheme {
                val vm: AppViewModel = viewModel(factory = AppViewModelFactory(prefs, applicationContext))
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    AppNavigation(vm)
                }
            }
        }
    }
}
