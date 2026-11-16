package com.example.duofinder

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import com.example.duofinder.data.RequestProvider
import com.example.duofinder.di.AppModule
import com.example.duofinder.navigation.AppRoute

// Keeps requests and navigation alive during Android screen rotation.
/**
 * Retains requests and navigation through Android configuration changes.
 * This is in-memory state, not permanent storage across process death or Web refresh.
 */
class AppViewModel(initialRoute: AppRoute = AppRoute.GameBrowserScreen) : ViewModel() {
    val requestProvider = RequestProvider(
        sessions = AppModule.sessionRepository,
        profiles = AppModule.profileRepository,
        members = AppModule.sessionMemberRepository
    )
    val backStack = mutableStateListOf<NavKey>(initialRoute)
}
