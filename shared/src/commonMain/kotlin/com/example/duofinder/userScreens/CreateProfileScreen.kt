package com.example.duofinder.userScreens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.duofinder.navigation.UserProfileData

@Composable
fun CreateProfileScreen(
    onProfileCreated: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier
) {
    ProfileForm(
        initialProfile = UserProfileData(username = "", interests = emptyList()),
        title = "Create Your Duo Profile",
        submitLabel = "Create Profile",
        onSubmit = onProfileCreated,
        modifier = modifier
    )
}
