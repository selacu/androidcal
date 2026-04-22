package com.example.schedulemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.schedulemanager.ui.navigation.ScheduleNavHost
import com.example.schedulemanager.ui.theme.ScheduleManagerTheme
import com.example.schedulemanager.ui.viewmodel.ScheduleViewModel

class MainActivity : ComponentActivity() {
    
    private val viewModel: ScheduleViewModel by viewModels {
        (application as ScheduleApp).viewModelFactory
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            ScheduleManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    ScheduleNavHost(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
