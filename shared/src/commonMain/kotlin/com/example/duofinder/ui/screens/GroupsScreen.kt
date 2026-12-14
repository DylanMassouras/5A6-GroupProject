package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.*
import com.example.duofinder.viewmodels.GroupsViewModel

internal fun List<SavedGroup>.matchingGroups(query: String, owner: String?): List<SavedGroup> {
    val term = query.trim()
    return filter { group ->
        (owner == null || group.ownerId == owner) &&
            (group.name.contains(term, true) || group.description.contains(term, true))
    }
}

@Composable
fun GroupsScreen(currentUserId: String?, friends: List<User>, modifier: Modifier = Modifier,
                 onOpenGroup: (SavedGroup) -> Unit = {}) {
    val model = viewModel(key = "groups-$currentUserId") {
        GroupsViewModel(AppModule.groupRepository, AppModule.profileRepository, currentUserId)
    }
    val state by model.state.collectAsState()
    var creating by rememberSaveable { mutableStateOf(false) }
    var availability by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var mine by rememberSaveable { mutableStateOf(false) }
    val groups = state.groups.matchingGroups(query, if (mine) currentUserId else null)
    val grid = rememberLazyGridState()
    LaunchedEffect(query, mine, state.groups.firstOrNull()?.id) { grid.scrollToItem(0) }
    LaunchedEffect(model) {
        while (true) {
            kotlinx.coroutines.delay(10_000)
            model.refresh()
        }
    }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(340.dp), state = grid,
            modifier = Modifier.widthIn(max = 1160.dp).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { creating = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                            DuoIcon("Create session")
                            Spacer(Modifier.width(8.dp))
                            Text("New group")
                        }
                        TextButton(onClick = { availability = true }, enabled = currentUserId != null) {
                            Text("My availability")
                        }
                    }
                    if (state.groups.isNotEmpty() || query.isNotEmpty()) {
                        OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true,
                            shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search groups") }, leadingIcon = { DuoIcon("Search") },
                            trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { query = "" }) { Text("Clear") } })
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = !mine, onClick = { mine = false }, label = { Text("All groups (${state.groups.size})") })
                            FilterChip(selected = mine, onClick = { mine = true }, label = { Text("I manage") })
                        }
                    }
                    state.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = model::refresh) { Text("Retry") }
                    }
                    if (state.loading && state.groups.isEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
                    else if (groups.isEmpty() && state.error == null) {
                        if (state.groups.isEmpty()) EmptyPanel("Groups", "Plan your next game", "Create a group or save a team from a lobby to keep playing together.")
                        else {
                            Text("No matching groups", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { query = ""; mine = false }) { Text("Show all groups") }
                        }
                    }
                }
            }
            items(groups, key = { it.id }) { group ->
                GroupCard(group, state, friends, model) { onOpenGroup(group) }
            }
        }
    }
    if (availability && currentUserId != null) AvailabilityEditorDialog(
        currentUserId, AppModule.availabilityRepository, onDismiss = { availability = false })
    if (creating) AlertDialog(
        onDismissRequest = { if (!state.busy) creating = false },
        title = { Text("New group") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(name, { if (it.length <= 100) name = it }, label = { Text("Group name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4)
                state.actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank() && !state.busy, onClick = {
                model.create(name.trim(), description.trim()) {
                    name = ""; description = ""; query = ""; mine = false; creating = false
                }
            }) { Text(if (state.busy) "Creating..." else "Create group") }
        },
        dismissButton = { TextButton(enabled = !state.busy, onClick = { creating = false }) { Text("Cancel") } }
    )
}
