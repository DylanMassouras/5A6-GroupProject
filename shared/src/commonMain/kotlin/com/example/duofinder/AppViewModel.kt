package com.example.duofinder

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.example.duofinder.data.RequestProvider
import com.example.duofinder.di.AppModule
import com.example.duofinder.navigation.AppRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Keeps requests and navigation alive during Android screen rotation.
/**
 * Retains requests and navigation through Android configuration changes.
 * This is in-memory state, not permanent storage across process death or Web refresh.
 */
class AppViewModel(initialRoute: AppRoute = AppRoute.GameBrowserScreen) : ViewModel() {
    val requestProvider = RequestProvider(AppModule.sessionRepository, AppModule.profileRepository)
    val backStack = mutableStateListOf<NavKey>(initialRoute)
}
    val requestProvider = RequestProvider(
        sessions = AppModule.sessionRepository,
        profiles = AppModule.profileRepository,
        members = AppModule.sessionMemberRepository
    )
    val backStack = mutableStateListOf<NavKey>(initialRoute)

    init {
        viewModelScope.launch {
            AppModule.authRepository.currentUser.collectLatest { user ->
                requestProvider.clear()

                if (user != null) {
                    requestProvider.refresh()

                    while (currentCoroutineContext().isActive) {
                        try {
                            AppModule.sessionRealtime.listen(user.id) {
                                requestProvider.refresh()
                            }
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            delay(5_000)
                        }
                    }
                }
            }
        }
    }
}
