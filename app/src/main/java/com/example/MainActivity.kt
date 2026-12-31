package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.toArgb
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusFitTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CampusFitViewModel by viewModels {
        CampusFitViewModel.Factory(
            repository = SharedPreferencesCampusFitRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                CampusBackground.toArgb(),
                CampusBackground.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
    }
}
