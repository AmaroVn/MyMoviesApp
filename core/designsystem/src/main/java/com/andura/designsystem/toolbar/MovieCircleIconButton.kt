package com.andura.designsystem.toolbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andura.designsystem.theme.MovieAppTheme

private val CircleButtonSize = 40.dp
private val CircleButtonIconSize = 20.dp

/**
 * Icon button drawn inside a filled circle, the app's standard button style
 * for toolbars and floating actions. Colors come from [MovieAppTheme].
 */
@Composable
fun MovieCircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(CircleButtonSize)
            .background(MovieAppTheme.colors.background, CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MovieAppTheme.colors.text,
            modifier = Modifier.size(CircleButtonIconSize)
        )
    }
}

@Preview
@Composable
private fun MovieCircleIconButtonPreview() {
    MovieAppTheme {
        MovieCircleIconButton(Icons.Default.Share, "Share", {})
    }
}

@Preview
@Composable
private fun MovieCircleIconButtonDarkPreview() {
    MovieAppTheme(darkTheme = true) {
        MovieCircleIconButton(Icons.Default.Share, "Share", {})
    }
}
