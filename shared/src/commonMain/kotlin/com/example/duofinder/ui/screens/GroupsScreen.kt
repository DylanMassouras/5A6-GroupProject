package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.GroupCard
import com.example.duofinder.viewmodels.GroupsState
import com.example.duofinder.viewmodels.GroupsViewModel

private const val GroupNameLimit = 100

/** Manages saved groups for the current account and opens a selected group in chat. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupsScreen(
    currentUserId: String?,
    friends: List<User>,
    modifier: Modifier = Modifier,
    onOpenGroup: (SavedGroup) -> Unit = {}
) {
    val model = viewModel(key = "groups-$currentUserId") {
        GroupsViewModel(AppModule.groupRepository, AppModule.profileRepository, currentUserId)
    }
    val state by model.state.collectAsState()
    var creating by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    // Pick up groups that other users add this user to.
    LaunchedEffect(model) {
        while (true) {
            kotlinx.coroutines.delay(10_000)
            model.refresh()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Groups (${state.groups.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            FilledTonalIconButton(onClick = { creating = !creating }, modifier = Modifier.size(36.dp)) {
                Text(if (creating) "-" else "+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        if (creating) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= GroupNameLimit) name = it },
                        label = { Text("Group name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        enabled = name.isNotBlank() && !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            model.create(name, description) {
                                name = ""
                                description = ""
                                creating = false
                            }
                        }
                    ) { Text(if (state.busy) "Saving..." else "Create group") }
                }
            }
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
        }
        if (state.loading && state.groups.isEmpty()) CircularProgressIndicator()
        if (!state.loading && state.groups.isEmpty() && state.error == null) {
            com.example.duofinder.ui.components.EmptyPanel("Groups", "Keep your squad together", "Tap + to create a group and invite your friends.")
        }

        state.groups.forEach { group ->
            GroupCard(group, state, friends, model, onOpen = { onOpenGroup(group) })
        }
    }
}
