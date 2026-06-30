package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ClipViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Instantiate our ClipAI AndroidViewModel
    val viewModel = ViewModelProvider(this)[ClipViewModel::class.java]

    setContent {
      MyApplicationTheme(darkTheme = viewModel.isDarkTheme) {
        GameScreenRouter(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}

@Composable
fun GameScreenRouter(
  viewModel: ClipViewModel,
  modifier: Modifier = Modifier
) {
  when (viewModel.currentScreen) {
    "login" -> AuthScreen(viewModel = viewModel, modifier = modifier)
    "dashboard" -> DashboardScreen(viewModel = viewModel, modifier = modifier)
    "upload" -> UploadScreen(viewModel = viewModel, modifier = modifier)
    "editor" -> EditorScreen(viewModel = viewModel, modifier = modifier)
    "subscription" -> SubscriptionScreen(viewModel = viewModel, modifier = modifier)
    "admin" -> AdminScreen(viewModel = viewModel, modifier = modifier)
    else -> AuthScreen(viewModel = viewModel, modifier = modifier)
  }
}
