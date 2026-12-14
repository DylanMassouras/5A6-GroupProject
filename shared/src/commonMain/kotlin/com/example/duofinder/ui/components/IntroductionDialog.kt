package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.BuildKonfig
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.profile.*
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.*
import kotlinx.coroutines.launch

/**
 * Previews a local suggestion or an optional remote rewrite. Only a reviewed choice is returned
 * to the editor.
 */
@Composable
internal fun IntroductionDialog(profile: UserProfileData, onDismiss: () -> Unit, onUse: (String) -> Unit) {
    var goal by rememberSaveable { mutableStateOf<DuoGoal?>(null) }
    var chat by rememberSaveable { mutableStateOf<TeamChat?>(null) }
    var suggestion by rememberSaveable { mutableStateOf<String?>(null) }
    var tone by rememberSaveable { mutableStateOf(IntroTone.Friendly) }
    var useGemini by rememberSaveable { mutableStateOf(false) }
    var source by rememberSaveable { mutableStateOf(IntroSource.Local) }
    var generating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val review = suggestion
    val hasGame = profile.interests.any { it.name.isNotBlank() }
    val selectedGoal = goal
    val selectedChat = chat
    val available = BuildKonfig.PROFILE_GEMINI_ENABLED.toBoolean()

    val generated = if (selectedGoal != null && selectedChat != null) {
        suggestIntroduction(profile, selectedGoal, selectedChat)
    } else {
        null
    }
    val request = if (available && selectedGoal != null && selectedChat != null) {
        introductionRequest(profile, selectedGoal, selectedChat, tone)
    } else {
        null
    }

    fun preview() {
        val local = generated ?: return
        if (generating) return
        generating = true
        scope.launch {
            try {
                val result = generateIntroduction(local, request, available && useGemini) {
                    AppModule.supabase.requestIntroduction(it)
                }
                source = result.source
                suggestion = result.text
            } finally {
                generating = false
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (review == null) "Profile assistant" else "Review your intro") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    generating -> {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("Waiting for Gemini…")
                    }
                    review != null -> {
                        when (source) {
                            IntroSource.Gemini -> Text("Gemini draft · Check that the details are accurate.")
                            IntroSource.Fallback -> Text("Gemini couldn't draft an intro. Here's a local suggestion.")
                            IntroSource.Local -> Unit
                        }
                        Text("Edit the suggestion here. It only goes live when you save your profile.")
                        IntroductionField(review, { suggestion = it }, "Suggested introduction")
                        if (source != IntroSource.Local && available) {
                            TextButton(onClick = { suggestion = null }) { Text("Discard preview and try again") }
                        }
                        if (!profile.introduction.isNullOrBlank()) {
                            Text("Using this will replace the introduction in your draft.")
                        }
                    }
                    !hasGame -> Text("Select a favourite game first, or write your own introduction in the profile form.")
                    else -> {
                        Text("Your games, profile preferences and these answers shape the draft.")
                        Text("What are you looking for?", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DuoGoal.entries.forEach {
                                FilterChip(selected = goal == it, onClick = { goal = it }, label = { Text(it.label) })
                            }
                        }
                        Text("How do you like to communicate?", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TeamChat.entries.forEach {
                                FilterChip(selected = chat == it, onClick = { chat = it }, label = { Text(it.label) })
                            }
                        }
                        if (goal != null && chat != null && generated == null) {
                            Text("Try a shorter game name or write your own introduction.", color = MaterialTheme.colorScheme.error)
                        }
                        if (request != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = useGemini, onCheckedChange = { useGemini = it })
                                Text("Use Gemini")
                            }
                            Text("Optional. Sends preset games, platform, skill, style, answers and tone to Google. Google may use them for product improvement.",
                                style = MaterialTheme.typography.bodySmall)
                            if (useGemini) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IntroTone.entries.forEach {
                                        FilterChip(selected = tone == it, onClick = { tone = it }, label = { Text(it.name) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            if (generating) return@AlertDialog
            if (review == null) {
                if (hasGame) Button(enabled = generated != null, onClick = { preview() }) {
                    Text(if (request != null && useGemini) "Generate with Gemini" else "Preview")
                }
            } else {
                Button(
                    enabled = review.isNotBlank() && introductionError(review) == null,
                    onClick = { onUse(review.trim()) }
                ) { Text("Use introduction") }
            }
        }
    )
}
