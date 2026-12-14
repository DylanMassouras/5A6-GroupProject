package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.AppViewModel
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.ui.components.Brand
import com.example.duofinder.ui.components.DuoPanel
import com.example.duofinder.ui.screens.*
import com.example.duofinder.viewmodels.AccountState
import com.example.duofinder.viewmodels.AccountViewModel

/** Restores the selected account tab when returning from another player or group chat. */
@Composable
internal fun AccountDestination(
    route: AppRoute.UserCenterScreen,
    appModel: AppViewModel,
    account: AccountState,
    accountModel: AccountViewModel,
    openAccount: (Boolean) -> Unit
) {
    val backStack = appModel.backStack
    val profileError = account.profileError
    when {
        account.initializing || account.loadingProfile -> CircularProgressIndicator()
        account.userId == null -> Box(Modifier.padding(16.dp)) {
            DuoPanel {
                Brand()
                Text("Find your next teammate", style = MaterialTheme.typography.headlineSmall)
                Text("Log in to create sessions, add friends and chat with your groups.")
                Button(onClick = { openAccount(false) }, modifier = Modifier.fillMaxWidth()) { Text("Log in") }
                OutlinedButton(onClick = { openAccount(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Create account")
                }
            }
        }
        profileError != null -> Column(Modifier.padding(16.dp)) {
            Text(profileError)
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
