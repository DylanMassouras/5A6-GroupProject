package com.example.duofinder.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.ui.components.ProfileForm

/** Collects a first profile and delegates persistence to the account flow. */
@Composable
fun CreateProfileScreen(
    onProfileCreated: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false
) {
    ProfileForm(
        initialProfile = UserProfileData(username = "", interests = emptyList(), mbti = ""),
        title = "Create Your Duo Profile",
        submitLabel = "Create Profile",
        onSubmit = onProfileCreated,
        modifier = modifier,
        saving = saving,
        offerPersonalityQuiz = true
    )
}
