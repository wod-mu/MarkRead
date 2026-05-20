package com.kirami.markread.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.kirami.markread.ui.navigation.NavGraph

@Composable
fun MarkReadApp() {
    val navController: NavHostController = rememberNavController()
    NavGraph(navController = navController)
}