package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.ProjectRepository
import com.example.ui.DashboardScreen
import com.example.ui.ProjectViewModel
import com.example.ui.ProjectViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Database & Repository
    val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
    val repository = ProjectRepository(database)

    // Create ViewModel Factory
    val viewModelFactory = ProjectViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, viewModelFactory)[ProjectViewModel::class.java]

    setContent {
      MyApplicationTheme {
        DashboardScreen(viewModel = viewModel)
      }
    }
  }
}
