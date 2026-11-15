package com.example.duofinder.userScreens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.example.duofinder.navigation.UserProfileData

@Composable
fun EditProfileScreen(
    currentProfile: UserProfileData,
    onSaveProfile: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier
) {
    key(currentProfile) {
        ProfileForm(
            initialProfile = currentProfile,
            title = "Edit User Profile",
            submitLabel = "Save Changes",
            onSubmit = onSaveProfile,
            modifier = modifier
        )
    }
}
