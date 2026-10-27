package com.example.emptyactivity.userProfile

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.R

/**
 * Renders the circular user profile picture with an accent border.
 */
@Composable
fun ProfileImage(modifier: Modifier = Modifier) {
    // found out how to do this through Reddit ...
    Image(
        painter = painterResource(R.drawable.userpfp_duofindr_foreground),
        contentDescription = stringResource(id = R.string.app_name),
        modifier =
            modifier
                .size(100.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
    )
}
