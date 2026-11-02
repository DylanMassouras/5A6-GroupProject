package com.example.duofinder

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.duofinder.data.RequestProvider
import com.example.duofinder.navigation.Screen

// Keeps requests and navigation alive during Android screen rotation.
/**
 * Retains requests and navigation through Android configuration changes.
 * This is in-memory state, not permanent storage across process death or Web refresh.
 */
class AppViewModel : ViewModel() {
    val requestProvider = RequestProvider()
    val backStack = mutableStateListOf<Screen>(Screen.Home)
}
