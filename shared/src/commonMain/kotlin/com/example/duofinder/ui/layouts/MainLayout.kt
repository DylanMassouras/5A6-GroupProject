package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.duofinder.ui.components.DuoPanel
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.duofinder.ui.components.Brand
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.ui.components.DuoSidebar
import com.example.duofinder.models.GroupRequest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.duofinder.viewmodels.AccountViewModel
import com.example.duofinder.AppViewModel
import com.example.duofinder.data.AccountServices
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.ExternalUriHandler
import com.example.duofinder.navigation.RouterDeepLinkResolver
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.ui.screens.*
import com.example.duofinder.ui.components.JoinRequestSection
import com.example.duofinder.ui.components.HostRequestsSection
import com.example.duofinder.viewmodels.JoinRequestViewModel
import com.example.duofinder.di.AppModule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(
    initialRoute: AppRoute = AppRoute.GameBrowserScreen,
    appModel: AppViewModel = viewModel { AppViewModel(initialRoute) },
    navigationIdentifiers: List<NavigationIdentifier>
) {
    val accountModel = viewModel { AccountViewModel(AccountServices.repository, AppModule.blockRepository) }
    val account by accountModel.state.collectAsState()
    val joinModel = viewModel(key = "join-requests-${account.userId}") {
        JoinRequestViewModel(AppModule.joinRequestRepository, AppModule.profileRepository)
    }
    val joinState by joinModel.state.collectAsState()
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

    val friendNames = account.profile?.friends?.mapNotNull { friend -> friend.id?.let { it to friend.userName } }?.toMap().orEmpty()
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
            backStack.clear()
            backStack.add(AppRoute.UserCenterScreen())
        }
    }
    var gameFilter by rememberSaveable { mutableStateOf<String?>(null) }
    fun openSession(request: GroupRequest) {
        val member = account.userId != null && account.userId in request.memberIds
        if (request.hostId == account.userId || member) backStack.add(AppRoute.Lobby(request.id))
        else backStack.add(AppRoute.RequestDetails(request.id))
    }
    fun navigate(item: NavigationIdentifier) {
        gameFilter = null
        if (currentRoute != item.destination || backStack.size > 1) {
            accountModel.clearFeedback()
            backStack.clear()
            backStack.add(item.destination)
        }
    }
    val active = when (currentRoute) {
        is AppRoute.UserCenterScreen -> when (currentRoute.initialTab) {
            1 -> "Friends"
            2 -> "Groups"
            else -> "Profile"
        }
        is AppRoute.RequestDetails, is AppRoute.Lobby, AppRoute.PlayerSearchScreen -> "Find"
        AppRoute.GameBrowserScreen -> "Browse"
        else -> ""
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 900.dp && maxHeight >= 540.dp
        Row {
            if (wide) DuoSidebar(navigationIdentifiers, active, account.profile?.username, ::navigate)
            Scaffold(
                modifier = Modifier.weight(1f),
                topBar = {
                    TopAppBar(
                        title = {
                            if (!wide && currentRoute == AppRoute.GameBrowserScreen) Brand()
                            else Text(currentRoute.screenTitle, maxLines = 1)
                        },
                        navigationIcon = {
                            if (backStack.size > 1) IconButton(onClick = ::goBack) { DuoIcon("Back", "Back") }
                        },
                        actions = {
                            if (account.userId != null) {
                                IconButton(onClick = { if (currentRoute != AppRoute.ChatsScreen) backStack.add(AppRoute.ChatsScreen) }) {
                                    DuoIcon("Chats", "Chats")
                                }
                                IconButton(onClick = { if (currentRoute != AppRoute.Notifications) backStack.add(AppRoute.Notifications) }) {
                                    DuoIcon("Notifications", "Notifications")
                                }
                                if (currentRoute is AppRoute.UserCenterScreen) {
                                    TextButton(onClick = accountModel::logout, enabled = !account.busy) { Text("Log out") }
                                }
                            } else if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                                TextButton(onClick = { openAccount() }, enabled = !account.initializing) { Text("Log in") }
                            }
                            if (currentRoute == AppRoute.GameBrowserScreen || currentRoute == AppRoute.PlayerSearchScreen) {
                                Button(
                                    onClick = { if (account.userId == null) openAccount() else backStack.add(AppRoute.CreateSession) },
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = com.example.duofinder.ui.theme.Violet,
                                        contentColor = androidx.compose.ui.graphics.Color.White)
                                ) {
                                    DuoIcon("Create session", if (wide) null else "Create session")
                                    if (wide) Text(" Create session")
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!wide) NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        navigationIdentifiers.forEach { item ->
                            NavigationBarItem(
                                selected = active == item.label,
                                onClick = { navigate(item) },
                                icon = { DuoIcon(item.label) },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }
            ) { padding ->
                CompositionLocalProvider(
                    LocalRequestProvider provides requestProvider,
                    com.example.duofinder.ui.components.LocalPresence provides
                        presence.filterKeys { id -> account.profile?.friends?.any { it.id == id } == true }
                ) {
                    Column(Modifier.fillMaxSize().padding(padding)) {
                        if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                            account.error?.let { Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error) }
                            account.message?.let { Text(it, Modifier.padding(12.dp)) }
                        }
                        NavDisplay(
                            modifier = Modifier.weight(1f), backStack = backStack, onBack = ::goBack,
                            entryProvider = entryProvider {
                                entry<AppRoute.DiscordGame> { route -> DiscordGameScreen(route.sendResult) }
                                entry<AppRoute.TournamentGame> { route -> TournamentGameScreen(route.sendResult) }
                                entry<AppRoute.GameBrowserScreen> {
                                    GameBrowserScreen(
                                        signedIn = account.userId != null,
                                        onLogin = { openAccount() },
                                        onFind = { game ->
                                            gameFilter = game
                                            backStack.add(AppRoute.PlayerSearchScreen)
                                        },
                                        onOpenRequest = ::openSession
                                    )
                                }
                                entry<AppRoute.PlayerSearchScreen> {
                                    FindPlayersScreen(
                                        currentUserId = account.userId,
                                        initialGame = gameFilter,
                                        onLogin = { openAccount() },
                                        onOpenRequest = ::openSession
                                    )
                                }
                                entry<AppRoute.ChatsScreen> {
                                    if (account.userId == null) Text("Log in to see your chats.", Modifier.padding(16.dp))
                                    else ChatsScreen(account.userId, friends = account.profile?.friends.orEmpty()) { group ->
                                        backStack.add(AppRoute.GroupChat(group.id, group.name))
                                    }
                                }
                                entry<AppRoute.FindOthers> {
                                    FindOthersScreen(
                                        account.userId,
                                        onFriendsChanged = accountModel::retryFriends,
                                        onOpenProfile = { backStack.add(AppRoute.UserProfile(it.id, it.username)) }
                                    )
                                }
                                entry<AppRoute.UserProfile> { route ->
                                    OtherProfileScreen(
                                        route.userId,
                                        currentUserId = account.userId,
                                        onFriendsChanged = accountModel::retryFriends,
                                        onOpenProfile = { user ->
                                        user.id?.let { backStack.add(AppRoute.UserProfile(it, user.userName)) }
                                    })
                                }
                                entry<AppRoute.Notifications> {
                                    NotificationsScreen(
                                        account.userId,
                                        onFriendsChanged = accountModel::retryFriends,
                                        onOpenSession = { backStack.add(AppRoute.RequestDetails(it)) }
                                    )
                                }
                                entry<AppRoute.CreateSession> {
                                    if (account.userId == null) Text("Log in to create a session.", Modifier.padding(16.dp))
                                    else SessionCreationScreen { created ->
                                        backStack.removeLastOrNull()
                                        backStack.add(AppRoute.Lobby(created.id))
                                    }
                                }
                                entry<AppRoute.Lobby> { route ->
                                    val request = requestProvider.findRequest(route.requestId)
                                    val userId = account.userId
                                    val inLobby = request != null && userId != null &&
                                        (userId == request.hostId || userId in request.memberIds)
                                    if (request == null || !inLobby) {
                                        Text(
                                            if (request == null) "This lobby has been closed." else "You are no longer in this lobby.",
                                            Modifier.padding(16.dp)
                                        )
                                    } else LobbyScreen(
                                        request = request,
                                        currentUserId = account.userId,
                                        onOpenProfile = { id, name -> backStack.add(AppRoute.UserProfile(id, name)) },
                                        onOpenChat = { groupId, name -> backStack.add(AppRoute.GroupChat(groupId, name)) },
                                        onLeft = { backStack.removeLastOrNull() },
                                        friends = account.profile?.friends.orEmpty()
                                    )
                                }
                                entry<AppRoute.RequestDetails> { route ->
                                    val request = requestProvider.findRequest(route.requestId)
                                    val viewer = account.userId
                                    val isMember = request != null && viewer != null && viewer in request.memberIds
                                    LaunchedEffect(isMember) {
                                        if (isMember && backStack.lastOrNull() == route) {
                                            backStack.removeLastOrNull()
                                            backStack.add(AppRoute.Lobby(route.requestId))
                                        }
                                    }
                                    if (request == null) Text("This session is no longer available.")
                                    else RequestDetailsScreen(
                                        request = request,
                                        currentUserId = account.userId
                                    ) {
                                        if (request.hostId == account.userId) {
                                            HostRequestsSection(
                                                sessionId = request.id,
                                                isFull = request.isFull,
                                                state = joinState,
                                                onLoad = joinModel::loadSessionRequests,
                                                onAccept = { requestId ->
                                                    joinModel.accept(
                                                        requestId = requestId,
                                                        onAccepted = {
                                                            requestProvider.refresh()
                                                        }
                                                    )
                                                },
                                                onDecline = joinModel::decline,
                                                onOpenProfile = { id, name -> backStack.add(AppRoute.UserProfile(id, name)) }
                                            )
                                        } else JoinRequestSection(
                                            sessionId = request.id,
                                            signedIn = account.userId != null,
                                            isFull = request.isFull,
                                            state = joinState,
                                            onLoad = joinModel::refresh,
                                            onRequest = joinModel::requestToJoin,
                                            onCancel = joinModel::cancel
                                        )
                                    }
                                }
                                entry<AppRoute.Login> {
                                    LoginScreen(onRegister = { openAccount(true) }, onBack = ::goBack, state = account,
                                        onSubmit = { email, password, confirmation ->
                                            accountModel.authenticate(false, email, password, confirmation)
                                        })
                                }
                                entry<AppRoute.Register> {
                                    RegistrationScreen(onLogin = { openAccount() }, onBack = ::goBack, state = account,
                                        onSubmit = { email, password, confirmation ->
                                            accountModel.authenticate(true, email, password, confirmation)
                                        })
                                }
                                entry<AppRoute.UserCenterScreen> { route ->
                                    when {
                                        account.initializing || account.loadingProfile -> CircularProgressIndicator()
                                        account.userId == null -> Box(Modifier.padding(16.dp)) {
                                                DuoPanel {
                                                    Brand()
                                                    Text("Find your next teammate", style = MaterialTheme.typography.headlineSmall)
                                                    Text("Log in to create sessions, add friends and chat with your groups.")
                                                    Button(onClick = { openAccount() }, modifier = Modifier.fillMaxWidth()) { Text("Log in") }
                                                    OutlinedButton(onClick = { openAccount(true) }, modifier = Modifier.fillMaxWidth()) {
                                                        Text("Create account")
                                                    }
                                                }
                                            }
                                            account.profileError != null -> Column(Modifier.padding(16.dp)) {
                                            Text(account.profileError!!)
                                            Button(onClick = accountModel::retryProfile) { Text("Retry") }
                                        }
                                        else -> key(account.userId) {
                                            UserCenter(
                                                currentProfile = account.profile,
                                                initialTab = route.initialTab,
                                                saving = account.busy,
                                                onProfileUpdated = accountModel::saveProfile,
                                                onRemoveFriend = accountModel::removeFriend,
                                                onBlockFriend = accountModel::blockFriend,
                                                onAddFriend = { backStack.add(AppRoute.FindOthers) },
                                                friendsError = account.friendsError,
                                                onRetryFriends = accountModel::retryFriends,
                                                onOpenProfile = { user, tab ->
                                                    user.id?.let {
                                                        backStack[backStack.lastIndex] = AppRoute.UserCenterScreen(tab)
                                                        backStack.add(AppRoute.UserProfile(it, user.userName))
                                                    }
                                                },
                                                onOpenGroup = { group ->
                                                    // Return to the Groups tab when coming back from the chat.
                                                    backStack[backStack.lastIndex] = AppRoute.UserCenterScreen(2)
                                                    backStack.add(AppRoute.GroupChat(group.id, group.name))
                                                }
                                            )
                                        }
                                    }
                                }
                                entry<AppRoute.GroupChat> { route ->
                                    GroupChatScreen(
                                        route.groupId, route.groupName, account.userId,
                                        onOpenProfile = { id, name -> backStack.add(AppRoute.UserProfile(id, name)) },
                                        onCreateSession = { backStack.add(AppRoute.CreateSession) }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
