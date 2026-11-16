package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.*
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.ui.components.ProfileImageRender

/** Adapted from Assignment 3: a draft stays editable after rejected submission. */
@Composable
internal fun ProfileForm(
    initialProfile: UserProfileData,
    title: String,
    submitLabel: String,
    onSubmit: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false
) {
    var username by rememberSaveable { mutableStateOf(initialProfile.username) }
    var mbti by rememberSaveable { mutableStateOf(initialProfile.mbti) }
    var interests by rememberSaveable(
        stateSaver = listSaver<List<String>, String>(save = { it }, restore = { it })
    ) { mutableStateOf(initialProfile.interests.map { it.name }) }
    var platform by rememberSaveable { mutableStateOf(initialProfile.platform) }
    var skillLevel by rememberSaveable { mutableStateOf(initialProfile.skillLevel) }
    var playStyle by rememberSaveable { mutableStateOf(initialProfile.playStyle) }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    // Copy the existing profile so fields owned by other features (friends) survive edits.
    val draft = initialProfile.copy(
        username = username, mbti = mbti,
        interests = interests.mapIndexed { index, name ->
            (initialProfile.interests + createSampleGames()).find { it.name == name }
                ?: Game(-index - 1, name)
        },
        platform = platform, skillLevel = skillLevel, playStyle = playStyle
    )
    val errors = validateProfile(draft)

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        ProfileImageRender(userName = username)
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            isError = attemptedSubmit && errors.username != null,
            supportingText = {
                Text(if (attemptedSubmit && errors.username != null) errors.username else "3–30 letters, numbers, or underscores")
            },
            modifier = Modifier.fillMaxWidth()
        )

        ProfileChoice("MBTI type", mbti, ProfileMbtiTypes, { mbti = it },
            if (attemptedSubmit) errors.mbti else null)

        Text("Favourite games", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Keep existing custom games visible and editable instead of silently discarding them.
            (createSampleGames().map { it.name } + ProfileGames + interests).distinct().forEach { game ->
                FilterChip(
                    selected = game in interests,
                    onClick = {
                        interests = if (game in interests) interests - game else interests + game
                    },
                    label = { Text(game) }
                )
            }
        }
        if (attemptedSubmit) {
            errors.interests?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        ProfileChoice("Platform", platform, ProfilePlatforms, { platform = it },
            if (attemptedSubmit) errors.platform else null)
        ProfileChoice("Skill level", skillLevel, ProfileSkillLevels, { skillLevel = it },
            if (attemptedSubmit) errors.skillLevel else null)

        OutlinedTextField(
            value = playStyle,
            onValueChange = { playStyle = it },
            label = { Text("Play preferences") },
            placeholder = { Text("For example: casual co-op, voice chat, evenings") },
            minLines = 2,
            maxLines = 4,
            isError = attemptedSubmit && errors.playStyle != null,
            supportingText = {
                Text(if (attemptedSubmit && errors.playStyle != null) errors.playStyle else "Up to $PlayStyleLimit characters")
            },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = !saving,
            onClick = {
                attemptedSubmit = true
                validatedProfile(draft)?.let(onSubmit)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (saving) "Saving…" else submitLabel) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileChoice(
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit,
    error: String?
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            isError = error != null,
            supportingText = error?.let { message -> { Text(message) } },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onChange(option); expanded = false }
                )
            }
        }
    }
}
