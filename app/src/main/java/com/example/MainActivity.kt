package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.IcourseDatabase
import com.example.data.repository.IcourseRepository
import com.example.ui.IcourseApp
import com.example.ui.IcourseViewModel
import com.example.ui.theme.IcourseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = IcourseDatabase.getInstance(applicationContext)
        val repository = IcourseRepository(database)

        setContent {
            IcourseTheme {
                val icourseViewModel: IcourseViewModel = viewModel(
                    factory = IcourseViewModel.Factory(repository)
                )
                IcourseApp(viewModel = icourseViewModel)
            }
        }
    }
}
