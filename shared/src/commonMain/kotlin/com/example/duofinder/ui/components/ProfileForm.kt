package com.example.duofinder.ui.components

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
import androidx.compose.ui.Alignment
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

// Pictures are stored inline in the profile's avatar_url, so keep them small.
private const val MaxAvatarBytes = 300 * 1024

private fun imageMimeType(extension: String) = when (extension.lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "gif" -> "image/gif"
    "webp" -> "image/webp"
    else -> "image/png"
}

/** Adapted from Assignment 3: a draft stays editable after rejected submission. */
@OptIn(ExperimentalEncodingApi::class)
@Composable
internal fun ProfileForm(
    initialProfile: UserProfileData,
    title: String,
    submitLabel: String,
    onSubmit: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false,
    offerPersonalityQuiz: Boolean = false
) {
    var username by rememberSaveable { mutableStateOf(initialProfile.username) }
    var introduction by rememberSaveable { mutableStateOf(initialProfile.introduction.orEmpty()) }
    var mbti by rememberSaveable { mutableStateOf(initialProfile.mbti) }
    var interests by rememberSaveable(
        stateSaver = listSaver<List<String>, String>(save = { it }, restore = { it })
    ) { mutableStateOf(initialProfile.interests.map { it.name }) }
    var platform by rememberSaveable { mutableStateOf(initialProfile.platform) }
    var skillLevel by rememberSaveable { mutableStateOf(initialProfile.skillLevel) }
    var playStyle by rememberSaveable { mutableStateOf(initialProfile.playStyle) }
    var hasMicrophone by rememberSaveable { mutableStateOf(initialProfile.hasMicrophone) }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }
    var showingPersonalityQuiz by rememberSaveable { mutableStateOf(offerPersonalityQuiz) }
    var avatarUrl by remember { mutableStateOf(initialProfile.avatarUrl) }
    var avatarError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val picker = rememberFilePickerLauncher(type = FileKitType.Image) { file ->
        if (file != null) scope.launch {
            val bytes = runCatching { file.readBytes() }.getOrNull()
            when {
                bytes == null -> avatarError = "Couldn't read that image"
                bytes.size > MaxAvatarBytes -> avatarError = "Image must be under ${MaxAvatarBytes / 1024} KB"
                else -> {
                    avatarError = null
                    avatarUrl = "data:${imageMimeType(file.extension)};base64,${Base64.encode(bytes)}"
                }
            }
        }
    }

    // Copy the existing profile so fields owned by other features (friends) survive edits.
    val draft = initialProfile.copy(
        introduction = introduction.takeIf { it.isNotBlank() || initialProfile.introduction != null },
        username = username, mbti = mbti, avatarUrl = avatarUrl,
        interests = interests.mapIndexed { index, name ->
            (initialProfile.interests + createSampleGames()).find { it.name == name }
                ?: Game(-index - 1, name)
        },
        platform = platform, skillLevel = skillLevel, playStyle = playStyle, hasMicrophone = hasMicrophone
    )
    val errors = validateProfile(draft)

    if (showingPersonalityQuiz) {
        PersonalityQuiz(
            onComplete = { mbti = it; showingPersonalityQuiz = false },
            onChooseManually = { showingPersonalityQuiz = false },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileImageRender(userName = username, size = 88.dp, avatarUrl = avatarUrl)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { picker.launch() }) {
                    Text(if (avatarUrl.isNullOrBlank()) "Choose picture" else "Change picture")
                }
                if (!avatarUrl.isNullOrBlank()) {
                    TextButton(onClick = { avatarUrl = null }) { Text("Remove") }
                }
                avatarError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            isError = attemptedSubmit && errors.username != null,
            supportingText = {
                Text(if (attemptedSubmit && errors.username != null) errors.username else "3â€“30 letters, numbers, or underscores")
            },
            modifier = Modifier.fillMaxWidth()
        )

        ProfileChoice("MBTI type", mbti, ProfileMbtiTypes, { mbti = it },
            if (attemptedSubmit) errors.mbti else null)
        if (offerPersonalityQuiz) {
            TextButton(onClick = { showingPersonalityQuiz = true }, enabled = !saving) {
                Text("Take the personality quiz")
            }
        }

        Text("Favourite games", style = MaterialTheme.typography.titleMedium)
        GamePicker(
            pickerKey = "profile-game-picker",
            selectedNames = interests,
            onSelect = { game ->
                if (game.name in interests) {
                    interests = interests - game.name
                } else {
                    interests = interests + game.name
                }
            }
        )
        Text("Selected favourite games", style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (game in interests) {
                InputChip(
                    selected = true,
                    onClick = { interests = interests - game },
                    label = { Text("$game ×") }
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

        ProfileChoice("Play style", playStyle, ProfilePlayStyles, { playStyle = it },
            if (attemptedSubmit) errors.playStyle else null)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("I have a microphone", modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(checked = hasMicrophone, onCheckedChange = { hasMicrophone = it })
        }
        IntroductionEditor(draft, introduction, onChange = { introduction = it }, enabled = !saving)
        Button(
            enabled = !saving,
            onClick = {
                attemptedSubmit = true
                validatedProfile(draft)?.let(onSubmit)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (saving) "Savingâ€¦" else submitLabel) }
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
