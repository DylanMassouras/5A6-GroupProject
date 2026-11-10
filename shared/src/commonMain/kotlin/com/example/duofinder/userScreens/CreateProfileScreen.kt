package com.example.duofinder.userScreens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.data.loadMBTI
import com.example.duofinder.models.Game
import com.example.duofinder.navigation.UserProfileData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProfileScreen(
    onProfileCreated: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var selectedMbti by remember { mutableStateOf("INFP") }
    var mbtiExpanded by remember { mutableStateOf(false) }

    val availableGames = createSampleGames()
    val selectedGames = remember { mutableStateListOf<Game>() }

    val mbtiOptions = loadMBTI()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Create Your Duo Profile", style = MaterialTheme.typography.headlineSmall)

        // Profile Picture Preview / Link Field
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (name.isNotEmpty()) name.take(2).uppercase() else "PFP",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Name input
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Display Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // MBTI Dropdown selector
        // MBTI Dropdown selector
        ExposedDropdownMenuBox(
            expanded = mbtiExpanded,
            onExpandedChange = { mbtiExpanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedMbti,
                onValueChange = {},
                readOnly = true,
                label = { Text("MBTI Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mbtiExpanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = mbtiExpanded,
                onDismissRequest = { mbtiExpanded = false }
            ) {
                mbtiOptions.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            selectedMbti = type
                            mbtiExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Game Interests
        Text("Select Game Interests", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableGames.forEach { game ->
                val isSelected = selectedGames.contains(game)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedGames.remove(game) else selectedGames.add(game)
                    },
                    label = { Text(game.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val newProfile = UserProfileData(
                    username = name.ifBlank { "Anonymous Player" },
                    mbti = selectedMbti,
                    interests = selectedGames.toList()
                )
                onProfileCreated(newProfile)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Profile")
        }
    }
}