package com.ttstream.plus.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.ttstream.plus.core.designsystem.TTStreamTheme
import com.ttstream.plus.core.navigation.TTStreamNavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState(initial = true)

            TTStreamTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()

                // AppShell: sol menü + içerik
                AppShell(navController = navController) {
                    TTStreamNavGraph(navController = navController)
                }
            }
        }
    }
}