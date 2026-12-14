package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.notifications.FriendOnlineNotifications
import com.example.duofinder.ui.components.NotificationCard
import com.example.duofinder.ui.components.SectionTitle
import com.example.duofinder.viewmodels.NotificationsViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Combines request, roster and friend activity while keeping actionable items available until
 * answered.
 */
@Composable
fun NotificationsScreen(
    currentUserId: String?,
    onFriendsChanged: () -> Unit = {},
    onOpenSession: (sessionId: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (currentUserId == null) {
        Text("Log in to see your notifications.", modifier.padding(16.dp))
        return
    }
    val model = viewModel(key = "notifications-$currentUserId") {
        NotificationsViewModel(
            AppModule.joinRequestRepository, AppModule.friendshipRepository, AppModule.groupRepository,
            AppModule.sessionRepository, AppModule.profileRepository, AppModule.sessionEventRepository,
            currentUserId, onFriendsChanged
        )
    }
    val state by model.state.collectAsState()
    val busy = state.busyId != null
    val onlineFriends by FriendOnlineNotifications.items.collectAsState()
    val totalCount = state.count + onlineFriends.size
    val dismissibleCount = totalCount - state.joinRequests.size - state.friendRequests.size

    LaunchedEffect(model, currentUserId) {
        while (isActive) {
            try {
                AppModule.sessionRealtime.listenForNotifications(currentUserId) { model.refresh() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                delay(5_000)
            }
        }
    }

    LaunchedEffect(model) {
        if (!model.state.value.loading) model.refresh()

        while (isActive) {
            delay(5_000)

            val currentState = model.state.value

            if (!currentState.loading && currentState.busyId == null) {
                model.refresh()
            }
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Updates ($totalCount)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row {
                TextButton(onClick = model::dismissAll, enabled = dismissibleCount > 0) { Text("Dismiss all") }
                TextButton(onClick = model::refresh, enabled = !state.loading) { Text("Refresh") }
            }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.loading && totalCount == 0) CircularProgressIndicator()
        if (!state.loading && totalCount == 0 && state.error == null) {
            com.example.duofinder.ui.components.EmptyPanel("Notifications", "You’re all caught up", "New requests and group updates will appear here.")
        }

        if (onlineFriends.isNotEmpty()) SectionTitle("Friends online")
        onlineFriends.forEach { item ->
            NotificationCard(
                if (item.activity.isNullOrBlank() || item.activity == "Online") "${item.name} is online"
                else "${item.name} is online - ${item.activity}"
            ) {
                TextButton(onClick = { FriendOnlineNotifications.dismiss(item.userId) }) { Text("Dismiss") }
            }
        }

        if (state.joinResults.isNotEmpty()) SectionTitle("Your join requests")
        state.joinResults.forEach { item ->
            NotificationCard(
                if (item.accepted) "You were approved to join ${item.sessionTitle}"
                else "Your request to join ${item.sessionTitle} was declined"
            ) {
                TextButton(onClick = { model.dismissJoinResult(item.request.id) }) { Text("Dismiss") }
            }
        }

        if (state.rosterEvents.isNotEmpty()) SectionTitle("Session rosters")
        state.rosterEvents.forEach { item ->
            NotificationCard(
                if (item.invite) "${item.playerName} invited you to ${item.sessionTitle}"
                else if (item.unfilled) "${item.sessionTitle} is about to expire without a full lobby. Open your lobby to go ahead anyway."
                else if (item.closed) "The host closed the ${item.sessionTitle} lobby"
                else if (item.expired) "${item.sessionTitle} expired before it filled up"
                else if (item.started) "${item.sessionTitle} is starting without a full lobby"
                else if (item.kicked) "You were removed from ${item.sessionTitle}"
                else if (item.joined) "${item.playerName} joined ${item.sessionTitle}"
                else "${item.playerName} left ${item.sessionTitle}"
            ) {
                if (item.invite && item.event.sessionId != null) {
                    Button(onClick = {
                        model.dismissRosterEvent(item.event.id)
                        onOpenSession(item.event.sessionId)
                    }) { Text("View session") }
                }
                TextButton(onClick = { model.dismissRosterEvent(item.event.id) }) { Text("Dismiss") }
            }
        }

        if (state.joinRequests.isNotEmpty()) SectionTitle("Session join requests")
        state.joinRequests.forEach { item ->
            NotificationCard("${item.requesterName} wants to join ${item.sessionTitle}") {
                Button(onClick = { model.answerJoin(item.request.id, true) }, enabled = !busy) { Text("Accept") }
                TextButton(onClick = { model.answerJoin(item.request.id, false) }, enabled = !busy) { Text("Decline") }
            }
        }

        if (state.friendRequests.isNotEmpty()) SectionTitle("Friend requests")
        state.friendRequests.forEach { item ->
            NotificationCard("${item.requesterName} sent you a friend request") {
                Button(onClick = { model.answerFriend(item.friendship.id, true) }, enabled = !busy) { Text("Accept") }
                TextButton(onClick = { model.answerFriend(item.friendship.id, false) }, enabled = !busy) { Text("Decline") }
            }
        }

        if (state.acceptedFriends.isNotEmpty()) SectionTitle("New friends")
        state.acceptedFriends.forEach { item ->
            NotificationCard("${item.friendName} is now your friend") {
                TextButton(onClick = { model.dismissFriendAccepted(item.friendship.id) }) { Text("Dismiss") }
            }
        }

        if (state.groupAdds.isNotEmpty()) SectionTitle("Groups")
        state.groupAdds.forEach { item ->
            NotificationCard("${item.ownerName} has added you to a group: ${item.groupName}") {
                TextButton(onClick = { model.dismissGroup(item.groupId) }) { Text("Dismiss") }
            }
        }
    }
}
