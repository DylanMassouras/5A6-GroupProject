package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.AppViewModel
import com.example.duofinder.data.AccountServices
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.di.AppModule
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.ExternalUriHandler
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.navigation.RouterDeepLinkResolver
import com.example.duofinder.ui.screens.*
import com.example.duofinder.viewmodels.AccountViewModel

/**
 * Hosts the navigation stack, presence and notification listeners. The same destinations drive
 * the wide sidebar and compact bottom bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(
    initialRoute: AppRoute = AppRoute.GameBrowserScreen,
    appModel: AppViewModel = viewModel { AppViewModel(initialRoute) },
    navigationIdentifiers: List<NavigationIdentifier>
) {
    val accountModel = viewModel { AccountViewModel(AccountServices.repository, AppModule.blockRepository) }
    val account by accountModel.state.collectAsState()
    com.example.duofinder.notifications.AnnounceNewNotifications(account.userId)
    com.example.duofinder.notifications.AnnounceNewChatMessages(account.userId)
    LaunchedEffect(account.userId) {
        val userId = account.userId ?: return@LaunchedEffect
        while (true) {
            try {
                AppModule.sessionRealtime.listenForFriendships(userId) { accountModel.refreshFriends() }
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (_: Exception) {
                kotlinx.coroutines.delay(5_000)
            }
        }
    }

    val backStack = appModel.backStack
    val deepLinkResolver = remember { RouterDeepLinkResolver() }
    DisposableEffect(backStack) {
        ExternalUriHandler.listener = { uri ->
            deepLinkResolver.resolve(uri)?.let { routes ->
                backStack.clear()
                backStack.addAll(routes)
            }
        }
        onDispose { ExternalUriHandler.listener = null }
    }
    val requestProvider = appModel.requestProvider
    val currentRoute = backStack.lastOrNull() as? AppRoute ?: initialRoute

    var presence by remember { mutableStateOf(emptyMap<String, com.example.duofinder.data.presence.PresenceInfo>()) }
    val activity by rememberUpdatedState(activityFor(currentRoute))
    LaunchedEffect(account.userId) {
        val userId = account.userId
        if (userId == null) {
            presence = emptyMap()
            return@LaunchedEffect
        }
        val own = kotlinx.coroutines.flow.combine(
            com.example.duofinder.data.presence.PresenceSettings.appearOffline,
            snapshotFlow { activity }
        ) { hidden, current ->
            if (hidden) null else com.example.duofinder.data.presence.OwnPresence(current)
        }
        try {
            AppModule.presenceRepository.observe(userId, own).collect { presence = it }
        } catch (exception: kotlinx.coroutines.CancellationException) {
            throw exception
        } catch (_: Exception) {
            presence = emptyMap()
        }
    }

    val friendNames = account.profile?.friends.orEmpty().mapNotNull { friend ->
        val id = friend.id ?: return@mapNotNull null
        id to friend.userName
    }.toMap()
    val systemNotifier = com.example.duofinder.notifications.rememberSystemNotifier()
    val currentSystemNotifier by rememberUpdatedState(systemNotifier)
    LaunchedEffect(account.userId, presence, friendNames) {
        if (account.userId == null) {
            com.example.duofinder.notifications.FriendOnlineNotifications.reset()
            return@LaunchedEffect
        }
        com.example.duofinder.notifications.FriendOnlineNotifications.update(presence, friendNames)
            .forEach { currentSystemNotifier.notify("Friend online", "${it.name} is online.") }
    }

    fun openAccount(register: Boolean = false) {
        accountModel.clearFeedback()
        if (backStack.lastOrNull() == AppRoute.Login || backStack.lastOrNull() == AppRoute.Register) {
            backStack.removeLastOrNull()
        }
        backStack.add(if (register) AppRoute.Register else AppRoute.Login)
    }
    fun goBack() { if (backStack.size > 1) backStack.removeLastOrNull() }

    LaunchedEffect(account.userId) {
        if (account.userId != null && (currentRoute == AppRoute.Login || currentRoute == AppRoute.Register)) {
            val previous = backStack.getOrNull(backStack.lastIndex - 1)
            if (previous == AppRoute.PlayerSearchScreen || previous == AppRoute.CreateSession ||
                previous is AppRoute.RequestDetails || previous == AppRoute.GameBrowserScreen) {
                backStack.removeLastOrNull()
            } else {
                backStack.clear()
                backStack.add(AppRoute.UserCenterScreen())
            }
        }
    }
    var gameFilter by rememberSaveable { mutableStateOf<String?>(null) }
    fun navigate(item: NavigationIdentifier) {
        gameFilter = null
        if (backStack.lastOrNull() != item.destination || backStack.size > 1) {
            accountModel.clearFeedback()
            backStack.clear()
            backStack.add(item.destination)
        }
    }
    DuoScaffold(
        currentRoute = currentRoute,
        appModel = appModel,
        account = account,
        navigationIdentifiers = navigationIdentifiers,
        navigate = ::navigate,
        goBack = ::goBack,
        openAccount = { openAccount() },
        logout = accountModel::logout
    ) { padding ->
        CompositionLocalProvider(
            LocalRequestProvider provides requestProvider,
            com.example.duofinder.ui.components.LocalPresence provides
                presence.filterKeys { id -> id in friendNames }
        ) {
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                    account.error?.let { Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error) }
                    account.message?.let { Text(it, Modifier.padding(12.dp)) }
                }
                DuoNavHost(
                    appModel = appModel,
                    account = account,
                    accountModel = accountModel,
                    gameFilter = gameFilter,
                    onGameFilterChange = { gameFilter = it },
                    openAccount = ::openAccount,
                    goBack = ::goBack,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
