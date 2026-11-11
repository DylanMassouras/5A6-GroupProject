package com.example.duofinder.userScreens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.data.loadMBTI
import com.example.duofinder.data.provideGamesRandom
import com.example.duofinder.models.Game
import com.example.duofinder.models.User
import kotlin.collections.contains

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    currentProfile: UserProfileData,
    onSaveProfile: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier
) {
    var editableName by remember { mutableStateOf(currentProfile.username) }
    var editableMbti by remember { mutableStateOf(currentProfile.mbti) }
    var mbtiMenuExpanded by remember { mutableStateOf(false) }

    val allGames = createSampleGames()
    val currentInterests = remember(currentProfile.interests) {
        mutableStateListOf<Game>().apply { addAll(currentProfile.interests) }
    }

    val mbtiList = loadMBTI()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Edit User Profile", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = editableName,
            onValueChange = { editableName = it },
            label = { Text("Edit Display Name") },
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = mbtiMenuExpanded,
            onExpandedChange = { mbtiMenuExpanded = !mbtiMenuExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = editableMbti,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select MBTI") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mbtiMenuExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = mbtiMenuExpanded,
                onDismissRequest = { mbtiMenuExpanded = false }
            ) {
                mbtiList.forEach { mbti ->
                    DropdownMenuItem(
                        text = { Text(mbti) },
                        onClick = {
                            editableMbti = mbti
                            mbtiMenuExpanded = false
                        }
                    )
                }
            }
        }

        Text("Edit Game Tags", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allGames.forEach { game ->
                val selected = currentInterests.contains(game)
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (selected) currentInterests.remove(game)
                        else currentInterests.add(game)
                    },
                    label = { Text(game.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val updated = currentProfile.copy(
                    username = editableName,
                    mbti = editableMbti,
                    interests = currentInterests.toList()
                )
                onSaveProfile(updated)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Changes")
        }
    }
}