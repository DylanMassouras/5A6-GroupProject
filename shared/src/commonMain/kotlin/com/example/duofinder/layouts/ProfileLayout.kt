package com.example.duofinder.layouts

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.example.duofinder.AppScreen


/**
 *
 * Creating this as to not interfere with the current layout
 *
 */
@Composable
fun ProfileLayout(topBarContent: @Composable () -> Unit, bottomBarContent: @Composable () -> Unit,
                  content: @Composable () -> Unit){
    Scaffold(
        topBar = { topBarContent() },
        bottomBar = { bottomBarContent() }
    ){content()}
}