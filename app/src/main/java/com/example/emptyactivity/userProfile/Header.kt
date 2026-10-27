package com.example.emptyactivity.userProfile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Top bar header displaying the app title and current user display name.
 *
 * @param userName The dynamic display name hoisted from the screen parent.
 * @param modifier Applied to the outer Row container.
 */
@Composable
fun HeaderRender(
    userName: String,
    modifier: Modifier = Modifier,
) {
    // Row container aligns DuoFinder on the left and User Profile on the right
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "DuoFinder",
            textAlign = TextAlign.Left,
        )

        Text(
            text = "User Profile: $userName",
            textAlign = TextAlign.Right,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
