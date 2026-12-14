package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.duofinder.AppViewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.sessionDestination
import com.example.duofinder.ui.components.HostRequestsSection
import com.example.duofinder.ui.components.JoinRequestSection
import com.example.duofinder.ui.screens.*
import com.example.duofinder.viewmodels.AccountState
import com.example.duofinder.viewmodels.AccountViewModel
import com.example.duofinder.viewmodels.JoinRequestViewModel

/** Connects screens to navigation. Membership determines whether a session opens in the lobby. */
@Composable
internal fun DuoNavHost(
    appModel: AppViewModel,
    account: AccountState,
    accountModel: AccountViewModel,
    gameFilter: String?,
    onGameFilterChange: (String?) -> Unit,
    openAccount: (Boolean) -> Unit,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = appModel.backStack
    val requestProvider = appModel.requestProvider
    val joinModel = viewModel(key = "join-requests-${account.userId}") {
        JoinRequestViewModel(AppModule.joinRequestRepository, AppModule.profileRepository)
    }
    val joinState by joinModel.state.collectAsState()

    fun openSession(request: GroupRequest) {
        backStack.add(request.sessionDestination(account.userId))
    }
    fun createLobby() {
        if (account.userId == null) openAccount(false)
        else if (backStack.lastOrNull() != AppRoute.CreateSession) backStack.add(AppRoute.CreateSession)
    }

    NavDisplay(
        modifier = modifier, backStack = backStack, onBack = goBack,
        entryProvider = entryProvider {
            entry<AppRoute.DiscordGame> { route ->
                LauncherGameScreen(sendResult = route.sendResult, steam = false)
            }
            entry<AppRoute.SteamGame> { route ->
                LauncherGameScreen(sendResult = route.sendResult, steam = true, game = route.game)
            }
            entry<AppRoute.TournamentGame> { route -> TournamentGameScreen(route.sendResult) }
            entry<AppRoute.GameBrowserScreen> {
                GameBrowserScreen(
                    onCreate = ::createLobby,
                    viewerId = account.userId,
                    onLogin = { openAccount(false) },
                    onFind = { game ->
                        onGameFilterChange(game)
                        backStack.add(AppRoute.PlayerSearchScreen)
                    },
                    onOpenRequest = ::openSession
                )
            }
            entry<AppRoute.PlayerSearchScreen> {
                FindPlayersScreen(
                    onCreate = ::createLobby,
                    currentUserId = account.userId,
                    initialGame = gameFilter,
                    onLogin = { openAccount(false) },
                    onOpenRequest = ::openSession
                )
            }
            entry<AppRoute.ChatsScreen> {
                val chatUserId = account.userId
                if (chatUserId == null) Text("Log in to see your chats.", Modifier.padding(16.dp))
                else ChatsScreen(chatUserId, friends = account.profile?.friends.orEmpty()) { group ->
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
                if (account.userId == null) Button(onClick = { openAccount(false) }) { Text("Log in to create a lobby") }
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
                    onReviewRequests = { backStack.add(AppRoute.RequestDetails(request.id)) },
                    friends = account.profile?.friends.orEmpty()
                )
            }
            entry<AppRoute.RequestDetails> { route ->
                val request = requestProvider.findRequest(route.requestId)
                val viewer = account.userId
                val isMember = request != null && viewer != null &&
                    viewer != request.hostId && viewer in request.memberIds
                // Recheck the roster if the realtime membership event was missed.
                val accepted = joinState.requests.any {
                    it.sessionId == route.requestId && it.requesterId == viewer && it.status == "accepted"
                }
                LaunchedEffect(route.requestId, viewer, accepted, isMember) {
                    if (accepted && !isMember && viewer != null && request?.hostId != viewer) {
                        requestProvider.refresh()
                    }
                }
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
                LoginScreen(onRegister = { openAccount(true) }, onBack = goBack, state = account,
                    onSubmit = { email, password, confirmation ->
                        accountModel.authenticate(false, email, password, confirmation)
                    })
            }
            entry<AppRoute.Register> {
                RegistrationScreen(onChangeEmail = accountModel::changeRegistrationEmail, onLogin = { openAccount(false) }, onBack = goBack, state = account,
                    onSubmit = { email, password, confirmation ->
                        accountModel.authenticate(true, email, password, confirmation)
                    })
            }
            entry<AppRoute.UserCenterScreen> { route ->
                AccountDestination(route, appModel, account, accountModel, openAccount)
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
