package com.example.duofinder.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.ui.components.ProfileForm

/**
 * Initializes the editor from the current profile and submits changes through the shared save
 * callback.
 */
@Composable
fun EditProfileScreen(
    currentProfile: UserProfileData,
    onSaveProfile: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false
) {
    key(currentProfile.userId, currentProfile.introduction, currentProfile.username, currentProfile.mbti, currentProfile.interests,
        currentProfile.platform, currentProfile.skillLevel, currentProfile.playStyle) {
        ProfileForm(
            initialProfile = currentProfile,
            title = "Edit User Profile",
            submitLabel = "Save Changes",
            onSubmit = onSaveProfile,
            modifier = modifier,
            saving = saving
        )
    }
}
